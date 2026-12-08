
package com.discover.authorization.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.discover.authorization.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByAccountNumberAndAccountIdNot(
            String accountNumber, Long accountId);

    List<Account> findByCustomer_CustomerId(Long customerId);

    @Query(
        value = "SELECT * FROM accounts WHERE account_id = :accountId FOR UPDATE",
        nativeQuery = true
    )
    Optional<Account> findByIdForUpdate(
            @Param("accountId") Long accountId);
}
