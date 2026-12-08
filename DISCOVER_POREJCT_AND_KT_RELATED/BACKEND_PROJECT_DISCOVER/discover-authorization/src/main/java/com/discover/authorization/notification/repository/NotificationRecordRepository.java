package com.discover.authorization.notification.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.notification.entity.NotificationRecord;
import com.discover.authorization.notification.entity.NotificationStatus;
public interface NotificationRecordRepository extends JpaRepository<NotificationRecord,Long>{
 Page<NotificationRecord> findByRecipientUsernameOrderByCreatedAtDesc(String username,Pageable pageable);
 Page<NotificationRecord> findByRecipientUsernameAndStatusOrderByCreatedAtDesc(String username,NotificationStatus status,Pageable pageable);
 long countByRecipientUsernameAndStatus(String username,NotificationStatus status);
}
