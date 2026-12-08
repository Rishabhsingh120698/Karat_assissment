package com.discover.authorization.pos.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.dto.PaymentRefundRequest;
import com.discover.authorization.dto.PaymentRefundResponse;
import com.discover.authorization.entity.PaymentRefund;
import com.discover.authorization.merchant.entity.Merchant;
import com.discover.authorization.merchant.repository.MerchantRepository;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.pos.dto.PosRefundEligibilityResponse;
import com.discover.authorization.pos.entity.PosPayment;
import com.discover.authorization.pos.repository.PosPaymentRepository;
import com.discover.authorization.repository.PaymentRefundRepository;
import com.discover.authorization.service.PaymentRefundService;

@Service
public class PosRefundService {
    private final MerchantUserMappingRepository mappings;
    private final MerchantRepository merchants;
    private final PosPaymentRepository posPayments;
    private final PaymentRefundRepository refunds;
    private final PaymentRefundService paymentRefundService;

    public PosRefundService(MerchantUserMappingRepository mappings, MerchantRepository merchants,
            PosPaymentRepository posPayments, PaymentRefundRepository refunds,
            PaymentRefundService paymentRefundService) {
        this.mappings = mappings;
        this.merchants = merchants;
        this.posPayments = posPayments;
        this.refunds = refunds;
        this.paymentRefundService = paymentRefundService;
    }

    @Transactional(readOnly = true)
    public PosRefundEligibilityResponse checkEligibility(String username, Long posPaymentId) {
        PosPayment payment = ownedPayment(username, posPaymentId);
        BigDecimal alreadyRefunded = totalRefunded(payment);
        BigDecimal remaining = payment.getAmount().subtract(alreadyRefunded);
        boolean eligible = payment.getAuthorizationTransactionId() != null
                && ("CAPTURED".equals(payment.getStatus()) || "PARTIALLY_REFUNDED".equals(payment.getStatus()))
                && remaining.signum() > 0;
        String message = eligible ? "Payment is eligible for a refund"
                : "Only captured payments with a remaining refundable amount are eligible";
        return new PosRefundEligibilityResponse(payment.getPosPaymentId(),
                payment.getAuthorizationTransactionId(), payment.getTransactionReference(),
                payment.getStatus(), payment.getAmount(), alreadyRefunded, remaining, eligible, message);
    }

    @Transactional
    public PaymentRefundResponse createRefund(String username, Long posPaymentId,
            PaymentRefundRequest request) {
        PosPayment payment = ownedPayment(username, posPaymentId);
        PosRefundEligibilityResponse eligibility = checkEligibility(username, posPaymentId);
        if (!eligibility.isEligible()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, eligibility.getMessage());
        }
        if (request == null || request.getRefundAmount() == null
                || request.getRefundAmount().compareTo(eligibility.getRemainingRefundableAmount()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Refund amount exceeds remaining refundable amount: " + eligibility.getRemainingRefundableAmount());
        }

        PaymentRefundResponse response = paymentRefundService.createRefund(
                payment.getAuthorizationTransactionId(), request);
        BigDecimal totalRefunded = totalRefunded(payment);
        if (totalRefunded.compareTo(payment.getAmount()) >= 0) {
            payment.setStatus("REFUNDED");
            payment.setMessage("Payment fully refunded");
        } else {
            payment.setStatus("PARTIALLY_REFUNDED");
            payment.setMessage("Partial refund processed successfully");
        }
        posPayments.save(payment);
        return response;
    }

    @Transactional(readOnly = true)
    public List<PaymentRefundResponse> getRefunds(String username, Long posPaymentId) {
        PosPayment payment = ownedPayment(username, posPaymentId);
        return paymentRefundService.getRefundsForAuthorization(payment.getAuthorizationTransactionId());
    }

    private PosPayment ownedPayment(String username, Long posPaymentId) {
        String merchantCode = merchantCode(username);
        return posPayments.findByPosPaymentIdAndMerchantCode(posPaymentId, merchantCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "POS payment not found"));
    }

    private String merchantCode(String username) {
        MerchantUserMapping mapping = mappings.findByUsernameAndStatus(username, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No active merchant mapping"));
        Merchant merchant = merchants.findById(mapping.getMerchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Merchant not found"));
        return merchant.getMerchantCode();
    }

    private BigDecimal totalRefunded(PosPayment payment) {
        if (payment.getAuthorizationTransactionId() == null) return BigDecimal.ZERO;
        return refunds.findByAuthorizationTransactionIdOrderByCreatedAtDesc(
                payment.getAuthorizationTransactionId()).stream()
                .filter(r -> "COMPLETED".equals(r.getRefundStatus()))
                .map(PaymentRefund::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
