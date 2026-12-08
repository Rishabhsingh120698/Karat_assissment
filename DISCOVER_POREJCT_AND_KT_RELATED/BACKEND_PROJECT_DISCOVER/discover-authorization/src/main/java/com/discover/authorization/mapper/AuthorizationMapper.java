
package com.discover.authorization.mapper;

import org.springframework.stereotype.Component;

import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.entity.AuthorizationTransaction;

@Component
public class AuthorizationMapper {

    public AuthorizationResponse toResponse(
            AuthorizationTransaction transaction) {

        return new AuthorizationResponse(
                transaction.getAuthorizationTransactionId(),
                transaction.getTransactionReference(),
                transaction.getAuthorizationStatus(),
                transaction.getResponseCode(),
                transaction.getResponseMessage(),
                transaction.getTransactionAmount(),
                transaction.getCurrencyCode(),
                transaction.getAuthorizationId(),
                transaction.getProcessedAt()
        );
    }
}
