
package com.devopslab.customer_management.dto;

import com.devopslab.customer_management.entity.BankAccountStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class CustomerBankAccountResponse {

    private UUID id;
    private UUID customerId;
    private String accountNumber;
    private BankAccountStatus accountStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BankAccountCustomerResponse customer;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BankAccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(BankAccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    public BankAccountCustomerResponse getCustomer() {
        return customer;
    }

    public void setCustomer(BankAccountCustomerResponse customer) {
        this.customer = customer;
    }
}
