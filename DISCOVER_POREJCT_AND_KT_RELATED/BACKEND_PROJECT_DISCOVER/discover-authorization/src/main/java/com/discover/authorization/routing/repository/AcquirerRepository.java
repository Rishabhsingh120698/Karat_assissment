package com.discover.authorization.routing.repository;
import com.discover.authorization.routing.entity.Acquirer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AcquirerRepository extends JpaRepository<Acquirer,Long>{boolean existsByAcquirerCode(String code);}
