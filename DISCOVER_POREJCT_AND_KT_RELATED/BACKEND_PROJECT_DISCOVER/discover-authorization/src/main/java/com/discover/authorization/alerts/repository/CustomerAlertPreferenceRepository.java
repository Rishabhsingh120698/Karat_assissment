package com.discover.authorization.alerts.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.alerts.entity.CustomerAlertPreference;
public interface CustomerAlertPreferenceRepository extends JpaRepository<CustomerAlertPreference,Long>{
 List<CustomerAlertPreference> findByUsernameOrderByEventTypeAsc(String username);
 Optional<CustomerAlertPreference> findByUsernameAndEventType(String username,String eventType);
}
