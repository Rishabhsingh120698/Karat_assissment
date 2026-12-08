package com.discover.authorization.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.discover.authorization.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long>{

}
