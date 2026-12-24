package com.devopslab.customer_management.dto;

import java.util.UUID;

import com.devopslab.customer_management.entity.CustomerStatus;

public class CustomerValidationResponse {

    private UUID customerId;
    private String customerCode;
    private CustomerStatus status;
    private CustomerBankAccountResponse bankAccount;

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public void setStatus(CustomerStatus status) {
        this.status = status;
    }

    public CustomerBankAccountResponse getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(CustomerBankAccountResponse bankAccount) {
        this.bankAccount = bankAccount;
    }
}