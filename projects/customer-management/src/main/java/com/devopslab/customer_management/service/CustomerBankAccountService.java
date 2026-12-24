package com.devopslab.customer_management.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devopslab.customer_management.dto.BankAccountCustomerResponse;
import com.devopslab.customer_management.dto.CustomerBankAccountResponse;
import com.devopslab.customer_management.entity.BankAccountStatus;
import com.devopslab.customer_management.entity.CustomerBankAccount;
import com.devopslab.customer_management.repository.CustomerBankAccountRepository;

@Service
public class CustomerBankAccountService {

    private final CustomerBankAccountRepository bankAccountRepository;

    public CustomerBankAccountService(
            CustomerBankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @Transactional(readOnly = true)
    public Page<CustomerBankAccountResponse> searchBankAccounts(
            String keyword,
            BankAccountStatus accountStatus,
            Pageable pageable) {

        String normalizedKeyword =
                (keyword == null || keyword.isBlank())
                        ? ""
                        : keyword.trim();

        return bankAccountRepository.searchBankAccounts(
                normalizedKeyword,
                accountStatus,
                pageable
        ).map(this::toResponse);
    }

    private CustomerBankAccountResponse toResponse(
            CustomerBankAccount account) {

        CustomerBankAccountResponse response =
                new CustomerBankAccountResponse();

        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountStatus(account.getAccountStatus());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());

        BankAccountCustomerResponse customerResponse =
                new BankAccountCustomerResponse();

        customerResponse.setId(account.getCustomer().getId());
        customerResponse.setCustomerCode(account.getCustomer().getCustomerCode());
        customerResponse.setFirstName(account.getCustomer().getFirstName());
        customerResponse.setLastName(account.getCustomer().getLastName());
        customerResponse.setEmail(account.getCustomer().getEmail());
        customerResponse.setPhoneNumber(account.getCustomer().getPhoneNumber());
        customerResponse.setCompanyName(account.getCustomer().getCompanyName());
        customerResponse.setCustomerType(account.getCustomer().getCustomerType());

        response.setCustomer(customerResponse);

        return response;
    }
}