package com.discover.authorization.review.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.review.entity.ReviewEvidence;
public interface ReviewEvidenceRepository extends JpaRepository<ReviewEvidence,Long>{List<ReviewEvidence> findByReviewCaseIdOrderByCreatedAtAsc(Long reviewCaseId);}
