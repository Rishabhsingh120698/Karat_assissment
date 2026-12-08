
package com.discover.authorization.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.discover.authorization.entity.Card;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByCardToken(String cardToken);

    boolean existsByCardToken(String cardToken);

    boolean existsByCardTokenAndCardIdNot(
            String cardToken, Long cardId);

    List<Card> findByCustomer_CustomerId(Long customerId);

    List<Card> findByAccount_AccountId(Long accountId);
}
