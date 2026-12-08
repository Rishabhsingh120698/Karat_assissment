package com.discover.authorization.risk.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.entity.Card;
import com.discover.authorization.repository.CardRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.risk.dto.RiskAssessmentRequest;
import com.discover.authorization.risk.dto.RiskAssessmentResponse;
import com.discover.authorization.risk.entity.RiskAssessment;
import com.discover.authorization.risk.entity.RiskDecision;
import com.discover.authorization.risk.entity.RiskLevel;
import com.discover.authorization.risk.repository.RiskAssessmentRepository;

@Service
public class RiskAssessmentService {

    private final RiskAssessmentRepository riskRepository;
    private final CardRepository cardRepository;
    private final AuthorizationRepository authorizationRepository;

    @Value("${app.risk.high-amount:100000}")
    private double highAmountThreshold;

    @Value("${app.risk.medium-amount:25000}")
    private double mediumAmountThreshold;

    @Value("${app.risk.velocity-window-minutes:10}")
    private long velocityWindowMinutes;

    @Value("${app.risk.velocity-medium-count:3}")
    private long velocityMediumCount;

    @Value("${app.risk.velocity-high-count:5}")
    private long velocityHighCount;

    @Value("${app.risk.recent-decline-window-minutes:30}")
    private long declineWindowMinutes;

    @Value("${app.risk.recent-decline-count:3}")
    private long recentDeclineCount;

    @Value("${app.risk.elevated-mcc:7995,6051,4829,6211}")
    private List<String> elevatedMccs;

    public RiskAssessmentService(RiskAssessmentRepository riskRepository,
                                 CardRepository cardRepository,
                                 AuthorizationRepository authorizationRepository) {
        this.riskRepository = riskRepository;
        this.cardRepository = cardRepository;
        this.authorizationRepository = authorizationRepository;
    }

    @Transactional
    public RiskAssessmentResponse assess(RiskAssessmentRequest request) {
        Card card = cardRepository.findByCardToken(request.getCardToken()).orElse(null);
        Long cardId = card == null ? null : card.getCardId();

        int score = 0;
        List<String> factors = new ArrayList<>();

        if (card == null) {
            score += 35;
            factors.add("CARD_TOKEN_NOT_RECOGNIZED");
        } else if (!"ACTIVE".equalsIgnoreCase(card.getCardStatus())) {
            score += 50;
            factors.add("CARD_NOT_ACTIVE");
        }

        double amount = request.getTransactionAmount().doubleValue();
        if (amount >= highAmountThreshold) {
            score += 45;
            factors.add("HIGH_TRANSACTION_AMOUNT");
        } else if (amount >= mediumAmountThreshold) {
            score += 20;
            factors.add("ELEVATED_TRANSACTION_AMOUNT");
        }

        if (cardId != null) {
            LocalDateTime velocityStart = LocalDateTime.now().minusMinutes(velocityWindowMinutes);
            long recentTransactions = authorizationRepository
                    .countByCardIdAndProcessedAtAfter(cardId, velocityStart);

            if (recentTransactions >= velocityHighCount) {
                score += 35;
                factors.add("HIGH_TRANSACTION_VELOCITY");
            } else if (recentTransactions >= velocityMediumCount) {
                score += 20;
                factors.add("ELEVATED_TRANSACTION_VELOCITY");
            }

            LocalDateTime declineStart = LocalDateTime.now().minusMinutes(declineWindowMinutes);
            long recentDeclines = authorizationRepository
                    .countByCardIdAndAuthorizationStatusAndProcessedAtAfter(
                            cardId, "DECLINED", declineStart);

            if (recentDeclines >= recentDeclineCount) {
                score += 20;
                factors.add("MULTIPLE_RECENT_DECLINES");
            }
        }

        if (elevatedMccs != null && elevatedMccs.contains(request.getMerchantCategoryCode())) {
            score += 15;
            factors.add("CONFIGURED_ELEVATED_MCC");
        }

        score = Math.min(score, 100);
        RiskLevel level;
        RiskDecision decision;

        if (score >= 60) {
            level = RiskLevel.HIGH;
            decision = RiskDecision.DECLINE;
        } else if (score >= 30) {
            level = RiskLevel.MEDIUM;
            decision = RiskDecision.REVIEW;
        } else {
            level = RiskLevel.LOW;
            decision = RiskDecision.APPROVE;
        }

        if (factors.isEmpty()) {
            factors.add("NO_CONFIGURED_RISK_RULES_TRIGGERED");
        }

        RiskAssessment entity = new RiskAssessment();
        entity.setTransactionReference(request.getTransactionReference());
        entity.setCardId(cardId);
        entity.setMerchantId(request.getMerchantId());
        entity.setMerchantCategoryCode(request.getMerchantCategoryCode());
        entity.setTransactionAmount(request.getTransactionAmount());
        entity.setCurrencyCode(request.getCurrencyCode());
        entity.setRiskScore(score);
        entity.setRiskLevel(level);
        entity.setRiskDecision(decision);
        entity.setRiskFactors(String.join("|", factors));

        return new RiskAssessmentResponse(riskRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public RiskAssessmentResponse getById(Long id) {
        RiskAssessment assessment = riskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Risk assessment not found"));
        return new RiskAssessmentResponse(assessment);
    }

    @Transactional(readOnly = true)
    public Page<RiskAssessmentResponse> getAssessments(Long cardId, Pageable pageable) {
        Page<RiskAssessment> page = cardId == null
                ? riskRepository.findAllByOrderByAssessedAtDesc(pageable)
                : riskRepository.findByCardIdOrderByAssessedAtDesc(cardId, pageable);
        return page.map(RiskAssessmentResponse::new);
    }
}
