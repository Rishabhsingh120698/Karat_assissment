package com.discover.authorization.review.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.review.entity.ReviewAudit;
public interface ReviewAuditRepository extends JpaRepository<ReviewAudit,Long>{List<ReviewAudit> findByReviewCaseIdOrderByCreatedAtAsc(Long reviewCaseId);}
