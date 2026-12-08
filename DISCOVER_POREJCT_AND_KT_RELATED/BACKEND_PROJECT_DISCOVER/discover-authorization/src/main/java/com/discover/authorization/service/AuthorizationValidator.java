
package com.discover.authorization.service;

import java.time.YearMonth;

import org.springframework.stereotype.Component;

import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.Card;

@Component
public class AuthorizationValidator {

    public Decision validateCard(Card card) {

        if (!"ACTIVE".equals(card.getCardStatus())) {
            return new Decision("DECLINED", "05",
                    "Card is not active");
        }

        YearMonth expiry = YearMonth.of(
                card.getExpiryYear(),
                card.getExpiryMonth());

        if (expiry.isBefore(YearMonth.now())) {
            return new Decision("DECLINED", "54",
                    "Card has expired");
        }

        return new Decision("APPROVED", "00", "Approved");
    }

    public Decision validateAccount(Account account) {

        if (!"ACTIVE".equals(account.getAccountStatus())) {
            return new Decision("DECLINED", "57",
                    "Account is not active");
        }

        return new Decision("APPROVED", "00", "Approved");
    }

    public Decision validateBalance(
            Account account,
            java.math.BigDecimal amount) {

        if (account.getBalance().compareTo(amount) < 0) {
            return new Decision("DECLINED", "51",
                    "Insufficient funds");
        }

        return new Decision("APPROVED", "00", "Approved");
    }

    public Decision validateCurrency(
            Account account,
            String requestedCurrency) {

        if (!account.getCurrencyCode()
                .equalsIgnoreCase(requestedCurrency)) {

            return new Decision("DECLINED", "57",
                    "Transaction currency is not permitted");
        }

        return new Decision("APPROVED", "00", "Approved");
    }

    public static class Decision {

        private final String status;
        private final String responseCode;
        private final String message;

        public Decision(
                String status,
                String responseCode,
                String message) {

            this.status = status;
            this.responseCode = responseCode;
            this.message = message;
        }

        public String getStatus() {
            return status;
        }

        public String getResponseCode() {
            return responseCode;
        }

        public String getMessage() {
            return message;
        }
    }
}
