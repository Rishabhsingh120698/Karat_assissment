package com.discover.authorization.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.entity.PostCaptureReversal;

public interface PostCaptureReversalRepository extends JpaRepository<PostCaptureReversal, Long> {
    boolean existsByReversalReference(String reversalReference);
    boolean existsByAuthorizationTransactionId(Long authorizationTransactionId);
    List<PostCaptureReversal> findByAuthorizationTransactionIdOrderByCreatedAtDesc(Long authorizationTransactionId);
    Optional<PostCaptureReversal> findByPostCaptureReversalId(Long postCaptureReversalId);
}
