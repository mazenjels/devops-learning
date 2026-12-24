
package com.devopslab.customer_management.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerStatus;
import com.devopslab.customer_management.entity.CustomerType;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

	boolean existsByCustomerCode(String customerCode);
	boolean existsByEmailIgnoreCase(String email);

	boolean existsByPhoneNumber(String phoneNumber);
	
	@Query("""
		    SELECT c FROM Customer c
		    WHERE
		        (
		            :keyword = ''
		            OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
		            OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
		            OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
		            OR LOWER(c.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
		            OR LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
		            OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))
		        )
		        AND (:status IS NULL OR c.status = :status)
		        AND (:customerType IS NULL OR c.customerType = :customerType)
		    """)
		Page<Customer> searchCustomers(
		        @Param("keyword") String keyword,
		        @Param("status") CustomerStatus status,
		        @Param("customerType") CustomerType customerType,
		        Pageable pageable
		);
}
