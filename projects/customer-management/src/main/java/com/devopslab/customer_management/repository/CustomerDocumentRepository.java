
package com.devopslab.customer_management.repository;

import com.devopslab.customer_management.entity.CustomerDocument;
import com.devopslab.customer_management.entity.DocumentStatus;
import com.devopslab.customer_management.entity.DocumentType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerDocumentRepository
        extends JpaRepository<CustomerDocument, UUID> {

    // Retrieve all documents belonging to a customer
    List<CustomerDocument> findAllByCustomerId(UUID customerId);

    // Retrieve a specific document belonging to a customer
    Optional<CustomerDocument> findByIdAndCustomerId(
            UUID id,
            UUID customerId
    );

    // Find documents by their type
    List<CustomerDocument> findAllByCustomerIdAndDocumentType(
            UUID customerId,
            DocumentType documentType
    );

    // Find documents by verification status
    List<CustomerDocument> findAllByCustomerIdAndStatus(
            UUID customerId,
            DocumentStatus status
    );

    // Check whether a document number already exists for a customer
    boolean existsByCustomerIdAndDocumentNumber(
            UUID customerId,
            String documentNumber
    );
    
    boolean existsByCustomerIdAndDocumentNumberAndIdNot(
            UUID customerId,
            String documentNumber,
            UUID documentId
    );
}
