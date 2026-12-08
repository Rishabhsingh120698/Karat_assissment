package com.discover.authorization.routing.repository;
import com.discover.authorization.routing.entity.PaymentNetwork;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentNetworkRepository extends JpaRepository<PaymentNetwork,Long>{boolean existsByNetworkCode(String code);}
