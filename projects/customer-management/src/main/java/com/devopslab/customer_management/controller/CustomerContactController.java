
package com.devopslab.customer_management.controller;



import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devopslab.customer_management.dto.CustomerContactRequest;
import com.devopslab.customer_management.dto.CustomerContactResponse;
import com.devopslab.customer_management.service.CustomerContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers/{customerId}/contacts")
public class CustomerContactController {

    private final CustomerContactService contactService;

    public CustomerContactController(
            CustomerContactService contactService) {
        this.contactService = contactService;
    }

    // Create a contact
    @PostMapping
    public ResponseEntity<CustomerContactResponse> createContact(
            @PathVariable UUID customerId,
            @Valid @RequestBody CustomerContactRequest request) {

        CustomerContactResponse response =
                contactService.createContact(customerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all contacts for a customer
    @GetMapping
    public Page<CustomerContactResponse> getContacts(
            @PathVariable UUID customerId,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return contactService.getContacts(customerId, pageable);
    }

    // Get one contact
    @GetMapping("/{contactId}")
    public ResponseEntity<CustomerContactResponse> getContact(
            @PathVariable UUID customerId,
            @PathVariable UUID contactId) {

        return ResponseEntity.ok(
                contactService.getContact(customerId, contactId));
    }

    // Update a contact
    @PutMapping("/{contactId}")
    public ResponseEntity<CustomerContactResponse> updateContact(
            @PathVariable UUID customerId,
            @PathVariable UUID contactId,
            @Valid @RequestBody CustomerContactRequest request) {

        return ResponseEntity.ok(
                contactService.updateContact(
                        customerId, contactId, request));
    }

    // Delete a contact
    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> deleteContact(
            @PathVariable UUID customerId,
            @PathVariable UUID contactId) {

        contactService.deleteContact(customerId, contactId);

        return ResponseEntity.noContent().build();
    }
}
