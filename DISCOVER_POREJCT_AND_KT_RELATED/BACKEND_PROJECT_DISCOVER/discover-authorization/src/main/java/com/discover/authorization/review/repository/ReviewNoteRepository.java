package com.discover.authorization.review.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.review.entity.ReviewNote;
public interface ReviewNoteRepository extends JpaRepository<ReviewNote,Long>{List<ReviewNote> findByReviewCaseIdOrderByCreatedAtAsc(Long reviewCaseId);}
