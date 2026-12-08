
package com.discover.authorization.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.AccountRequest;
import com.discover.authorization.dto.AccountResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.Customer;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.CustomerRepository;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    // CREATE ACCOUNT
    public AccountResponse createAccount(AccountRequest request) {

        Customer customer = findCustomer(request.getCustomerId());

        if (accountRepository.existsByAccountNumber(
                request.getAccountNumber())) {

            throw new IllegalArgumentException(
                    "Account number already exists: "
                    + request.getAccountNumber());
        }

        Account account = new Account();

        account.setAccountNumber(request.getAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setAccountStatus(request.getAccountStatus());
        account.setCurrencyCode(request.getCurrencyCode());
        account.setBalance(request.getBalance());
        account.setCustomer(customer);

        Account savedAccount = accountRepository.save(account);

        return convertToResponse(savedAccount);
    }

    // GET ALL ACCOUNTS
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET ACCOUNT BY ID
    @Transactional(readOnly = true)
    public Optional<AccountResponse> getAccountById(Long accountId) {

        return accountRepository.findById(accountId)
                .map(this::convertToResponse);
    }

    // GET ACCOUNTS BY CUSTOMER ID
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomerId(
            Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found: " + customerId);
        }

        return accountRepository
                .findByCustomer_CustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // UPDATE ACCOUNT
    public Optional<AccountResponse> updateAccount(
            Long accountId,
            AccountRequest request) {

        Optional<Account> optionalAccount =
                accountRepository.findById(accountId);

        if (optionalAccount.isEmpty()) {
            return Optional.empty();
        }

        Account account = optionalAccount.get();

        Customer customer = findCustomer(request.getCustomerId());

        boolean duplicateAccountNumber =
                accountRepository
                .existsByAccountNumberAndAccountIdNot(
                        request.getAccountNumber(), accountId);

        if (duplicateAccountNumber) {
            throw new IllegalArgumentException(
                    "Account number already belongs to another account");
        }

        account.setAccountNumber(request.getAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setAccountStatus(request.getAccountStatus());
        account.setCurrencyCode(request.getCurrencyCode());
        account.setBalance(request.getBalance());
        account.setCustomer(customer);

        Account updatedAccount = accountRepository.save(account);

        return Optional.of(convertToResponse(updatedAccount));
    }

    // DELETE ACCOUNT
    public boolean deleteAccount(Long accountId) {

        if (!accountRepository.existsById(accountId)) {
            return false;
        }

        accountRepository.deleteById(accountId);

        return true;
    }

    // FIND CUSTOMER
    private Customer findCustomer(Long customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Customer not found: " + customerId));
    }

    // ENTITY TO RESPONSE DTO
    private AccountResponse convertToResponse(Account account) {

        return new AccountResponse(
                account.getAccountId(),
                account.getCustomer().getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getAccountStatus(),
                account.getCurrencyCode(),
                account.getBalance()
        );
    }
}
