package com.discover.authorization.review.repository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.review.entity.ReviewCase;
import com.discover.authorization.review.entity.ReviewCaseStatus;
public interface ReviewCaseRepository extends JpaRepository<ReviewCase,Long>{
 Optional<ReviewCase> findByRiskAssessmentId(Long riskAssessmentId);
 Page<ReviewCase> findByStatusOrderByCreatedAtAsc(ReviewCaseStatus status,Pageable pageable);
 Page<ReviewCase> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
