
package com.devopslab.customer_management.controller;

import com.devopslab.customer_management.dto.CustomerDocumentRequest;
import com.devopslab.customer_management.dto.CustomerDocumentResponse;
import com.devopslab.customer_management.entity.DocumentStatus;
import com.devopslab.customer_management.entity.DocumentType;
import com.devopslab.customer_management.service.CustomerDocumentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers/{customerId}/documents")
public class CustomerDocumentController {

    private final CustomerDocumentService documentService;

    public CustomerDocumentController(
            CustomerDocumentService documentService) {
        this.documentService = documentService;
    }

    // Register a new document
    @PostMapping
    public ResponseEntity<CustomerDocumentResponse> createDocument(
            @PathVariable UUID customerId,
            @Valid @RequestBody CustomerDocumentRequest request) {

        CustomerDocumentResponse response =
                documentService.createDocument(customerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Retrieve all documents
    @GetMapping
    public ResponseEntity<List<CustomerDocumentResponse>> getDocuments(
            @PathVariable UUID customerId) {

        return ResponseEntity.ok(
                documentService.getDocuments(customerId));
    }

    // Retrieve one document
    @GetMapping("/{documentId}")
    public ResponseEntity<CustomerDocumentResponse> getDocument(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId) {

        return ResponseEntity.ok(
                documentService.getDocument(customerId, documentId));
    }

    // Filter documents by type
    @GetMapping("/type/{documentType}")
    public ResponseEntity<List<CustomerDocumentResponse>> getDocumentsByType(
            @PathVariable UUID customerId,
            @PathVariable DocumentType documentType) {

        return ResponseEntity.ok(
                documentService.getDocumentsByType(
                        customerId, documentType));
    }

    // Filter documents by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<CustomerDocumentResponse>> getDocumentsByStatus(
            @PathVariable UUID customerId,
            @PathVariable DocumentStatus status) {

        return ResponseEntity.ok(
                documentService.getDocumentsByStatus(
                        customerId, status));
    }

    // Update document information
    @PutMapping("/{documentId}")
    public ResponseEntity<CustomerDocumentResponse> updateDocument(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId,
            @Valid @RequestBody CustomerDocumentRequest request) {

        return ResponseEntity.ok(
                documentService.updateDocument(
                        customerId, documentId, request));
    }

    // Update document verification status
    @PatchMapping("/{documentId}/status")
    public ResponseEntity<CustomerDocumentResponse> updateDocumentStatus(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId,
            @RequestParam DocumentStatus status) {

        return ResponseEntity.ok(
                documentService.updateDocumentStatus(
                        customerId, documentId, status));
    }

    // Delete document
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId) {

        documentService.deleteDocument(customerId, documentId);

        return ResponseEntity.noContent().build();
    }
}
