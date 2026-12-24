package com.devopslab.customer_management.repository;

import com.devopslab.customer_management.entity.CustomerContact;
import com.devopslab.customer_management.entity.ContactType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerContactRepository
        extends JpaRepository<CustomerContact, UUID> {

    // Retrieve all contacts belonging to a customer
    List<CustomerContact> findAllByCustomerId(UUID customerId);
    
    Page<CustomerContact> findAllByCustomerId(
	        UUID customerId,
	        Pageable pageable
	);

    // Retrieve a specific contact belonging to a customer
    Optional<CustomerContact> findByIdAndCustomerId(
            UUID id,
            UUID customerId
    );

    // Check whether a customer already has a primary contact of this type
    boolean existsByCustomerIdAndContactTypeAndPrimaryTrue(
            UUID customerId,
            ContactType contactType
    );
}
