package com.discover.authorization.routing.repository;
import com.discover.authorization.routing.entity.RoutingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RoutingRuleRepository extends JpaRepository<RoutingRule,Long>{
 boolean existsByRuleCode(String code);
 List<RoutingRule> findByMccAndCurrencyCodeAndStatusOrderByPriorityAsc(String mcc,String currencyCode,String status);
}
