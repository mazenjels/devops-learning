package com.devopslab.customer_management.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devopslab.customer_management.dto.CustomerBankAccountResponse;
import com.devopslab.customer_management.entity.BankAccountStatus;
import com.devopslab.customer_management.service.CustomerBankAccountService;

@RestController
@RequestMapping("/api/bank-accounts")
public class CustomerBankAccountController {

    private final CustomerBankAccountService bankAccountService;

    public CustomerBankAccountController(
            CustomerBankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @GetMapping("/search")
    public Page<CustomerBankAccountResponse> searchBankAccounts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BankAccountStatus accountStatus,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return bankAccountService.searchBankAccounts(
                keyword,
                accountStatus,
                pageable
        );
    }
}