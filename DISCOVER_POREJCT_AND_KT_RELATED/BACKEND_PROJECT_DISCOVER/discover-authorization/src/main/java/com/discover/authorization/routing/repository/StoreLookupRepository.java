package com.discover.authorization.routing.repository;
import com.discover.authorization.merchant.entity.MerchantStore;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StoreLookupRepository extends JpaRepository<MerchantStore,Long>{}
