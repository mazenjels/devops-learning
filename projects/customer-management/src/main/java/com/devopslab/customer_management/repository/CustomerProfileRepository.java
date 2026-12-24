package com.devopslab.customer_management.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devopslab.customer_management.entity.CustomerProfile;

public interface CustomerProfileRepository
        extends JpaRepository<CustomerProfile, UUID> {

    Optional<CustomerProfile> findByCustomerId(UUID customerId);

    boolean existsByCustomerId(UUID customerId);
}