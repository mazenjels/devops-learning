
package com.devopslab.customer_management.repository;

import com.devopslab.customer_management.entity.BankAccountStatus;
import com.devopslab.customer_management.entity.CustomerBankAccount;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerBankAccountRepository
        extends JpaRepository<CustomerBankAccount, UUID> {

    Optional<CustomerBankAccount> findByCustomerId(UUID customerId);

    Optional<CustomerBankAccount> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCustomerId(UUID customerId);
    
    @Query("""
    	    SELECT ba FROM CustomerBankAccount ba
    	    JOIN ba.customer c
    	    WHERE
    	        (
    	            :keyword = ''
    	            OR LOWER(ba.accountNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
    	            OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
    	            OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
    	            OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
    	            OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
    	        )
    	        AND (:accountStatus IS NULL OR ba.accountStatus = :accountStatus)
    	    """)
    	Page<CustomerBankAccount> searchBankAccounts(
    	        @Param("keyword") String keyword,
    	        @Param("accountStatus") BankAccountStatus accountStatus,
    	        Pageable pageable
    	);
}
