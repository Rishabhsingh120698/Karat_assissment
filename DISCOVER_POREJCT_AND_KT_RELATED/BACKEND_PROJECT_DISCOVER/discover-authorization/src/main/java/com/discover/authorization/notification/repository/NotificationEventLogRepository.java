package com.discover.authorization.notification.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.notification.entity.NotificationEventLog;
public interface NotificationEventLogRepository extends JpaRepository<NotificationEventLog,Long>{
 Page<NotificationEventLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
