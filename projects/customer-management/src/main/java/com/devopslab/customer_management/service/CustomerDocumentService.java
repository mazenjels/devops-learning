
package com.devopslab.customer_management.service;

import com.devopslab.customer_management.dto.CustomerDocumentRequest;
import com.devopslab.customer_management.dto.CustomerDocumentResponse;
import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerDocument;
import com.devopslab.customer_management.entity.DocumentStatus;
import com.devopslab.customer_management.repository.CustomerDocumentRepository;
import com.devopslab.customer_management.repository.CustomerRepository;
import com.devopslab.customer_management.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CustomerDocumentService {

    private final CustomerDocumentRepository documentRepository;
    private final CustomerRepository customerRepository;

    public CustomerDocumentService(
            CustomerDocumentRepository documentRepository,
            CustomerRepository customerRepository) {
        this.documentRepository = documentRepository;
        this.customerRepository = customerRepository;
    }

    // Register a new customer document
    public CustomerDocumentResponse createDocument(
            UUID customerId,
            CustomerDocumentRequest request) {

        Customer customer = findCustomer(customerId);

        checkDuplicateDocumentNumber(
                customerId,
                request.getDocumentNumber(),
                null
        );

        CustomerDocument document = new CustomerDocument();

        document.setCustomer(customer);
        applyRequest(document, request);

        document.setStatus(DocumentStatus.PENDING);

        CustomerDocument savedDocument =
                documentRepository.save(document);

        return mapToResponse(savedDocument);
    }

    // Retrieve all documents belonging to a customer
    @Transactional(readOnly = true)
    public List<CustomerDocumentResponse> getDocuments(UUID customerId) {

        findCustomer(customerId);

        return documentRepository.findAllByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve one document
    @Transactional(readOnly = true)
    public CustomerDocumentResponse getDocument(
            UUID customerId,
            UUID documentId) {

        CustomerDocument document =
                findDocument(customerId, documentId);

        return mapToResponse(document);
    }

    // Filter documents by type
    @Transactional(readOnly = true)
    public List<CustomerDocumentResponse> getDocumentsByType(
            UUID customerId,
            com.devopslab.customer_management.entity.DocumentType documentType) {

        findCustomer(customerId);

        return documentRepository
                .findAllByCustomerIdAndDocumentType(
                        customerId, documentType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Filter documents by status
    @Transactional(readOnly = true)
    public List<CustomerDocumentResponse> getDocumentsByStatus(
            UUID customerId,
            DocumentStatus status) {

        findCustomer(customerId);

        return documentRepository
                .findAllByCustomerIdAndStatus(customerId, status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update document information
    public CustomerDocumentResponse updateDocument(
            UUID customerId,
            UUID documentId,
            CustomerDocumentRequest request) {

        CustomerDocument document =
                findDocument(customerId, documentId);

        checkDuplicateDocumentNumber(
                customerId,
                request.getDocumentNumber(),
                documentId
        );

        applyRequest(document, request);

        CustomerDocument updatedDocument =
                documentRepository.save(document);

        return mapToResponse(updatedDocument);
    }

    // Update document verification status
    public CustomerDocumentResponse updateDocumentStatus(
            UUID customerId,
            UUID documentId,
            DocumentStatus status) {

        CustomerDocument document =
                findDocument(customerId, documentId);

        if (status == null) {
            throw new IllegalArgumentException(
                    "Document status is required.");
        }

        document.setStatus(status);

        CustomerDocument updatedDocument =
                documentRepository.save(document);

        return mapToResponse(updatedDocument);
    }

    // Delete a document
    public void deleteDocument(UUID customerId, UUID documentId) {

        CustomerDocument document =
                findDocument(customerId, documentId);

        documentRepository.delete(document);
    }

    // Check for duplicate document numbers
    private void checkDuplicateDocumentNumber(
            UUID customerId,
            String documentNumber,
            UUID documentId) {

        if (documentNumber == null || documentNumber.isBlank()) {
            return;
        }

        boolean duplicate;

        if (documentId == null) {
            duplicate = documentRepository
                    .existsByCustomerIdAndDocumentNumber(
                            customerId, documentNumber);
        } else {
            duplicate = documentRepository
                    .existsByCustomerIdAndDocumentNumberAndIdNot(
                            customerId, documentNumber, documentId);
        }

        if (duplicate) {
            throw new IllegalStateException(
                    "This document number already exists for this customer.");
        }
    }

    // Find customer
    private Customer findCustomer(UUID customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + customerId));
    }

    // Find document and verify customer ownership
    private CustomerDocument findDocument(
            UUID customerId,
            UUID documentId) {

        return documentRepository.findByIdAndCustomerId(
                documentId, customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document not found with ID: " + documentId));
    }

    // Apply request fields to entity
    private void applyRequest(
            CustomerDocument document,
            CustomerDocumentRequest request) {

        document.setDocumentType(request.getDocumentType());
        document.setDocumentNumber(request.getDocumentNumber());
        document.setIssuingAuthority(request.getIssuingAuthority());
        document.setIssueDate(request.getIssueDate());
        document.setExpiryDate(request.getExpiryDate());
        document.setNotes(request.getNotes());
    }

    // Convert entity to response DTO
    private CustomerDocumentResponse mapToResponse(
            CustomerDocument document) {

        CustomerDocumentResponse response =
                new CustomerDocumentResponse();

        response.setId(document.getId());
        response.setCustomerId(document.getCustomer().getId());
        response.setDocumentType(document.getDocumentType());
        response.setDocumentNumber(document.getDocumentNumber());
        response.setIssuingAuthority(document.getIssuingAuthority());
        response.setIssueDate(document.getIssueDate());
        response.setExpiryDate(document.getExpiryDate());
        response.setFileName(document.getFileName());
        response.setStatus(document.getStatus());
        response.setNotes(document.getNotes());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());

        return response;
    }
}
