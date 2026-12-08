package com.discover.authorization.alerts.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.alerts.entity.AlertTemplate;
import com.discover.authorization.alerts.entity.AlertChannel;
public interface AlertTemplateRepository extends JpaRepository<AlertTemplate,Long>{
 Optional<AlertTemplate> findByEventTypeAndChannelAndActiveTrue(String eventType,AlertChannel channel);
}
