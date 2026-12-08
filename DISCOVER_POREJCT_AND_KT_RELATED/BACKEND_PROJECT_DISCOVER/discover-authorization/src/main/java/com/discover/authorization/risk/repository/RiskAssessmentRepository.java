package com.discover.authorization.risk.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.risk.entity.RiskAssessment;
import com.discover.authorization.risk.entity.RiskDecision;
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment,Long>{
 Page<RiskAssessment> findAllByOrderByAssessedAtDesc(Pageable pageable);
 Page<RiskAssessment> findByCardIdOrderByAssessedAtDesc(Long cardId,Pageable pageable);
 Page<RiskAssessment> findByRiskDecisionOrderByAssessedAtDesc(RiskDecision riskDecision,Pageable pageable);
}
