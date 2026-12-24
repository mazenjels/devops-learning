
package com.devopslab.customer_management.service;

import com.devopslab.customer_management.dto.CustomerContactRequest;
import com.devopslab.customer_management.dto.CustomerContactResponse;
import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerContact;
import com.devopslab.customer_management.exception.ResourceNotFoundException;
import com.devopslab.customer_management.repository.CustomerContactRepository;
import com.devopslab.customer_management.repository.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Transactional
@Service
public class CustomerContactService {

    private final CustomerContactRepository contactRepository;
    private final CustomerRepository customerRepository;

    public CustomerContactService(
            CustomerContactRepository contactRepository,
            CustomerRepository customerRepository) {

        this.contactRepository = contactRepository;
        this.customerRepository = customerRepository;
    }

    // Create a new contact
    public CustomerContactResponse createContact(
            UUID customerId,
            CustomerContactRequest request) {

        Customer customer = findCustomer(customerId);

        CustomerContact contact = new CustomerContact();
        contact.setCustomer(customer);

        applyRequest(contact, request);

        if (request.isPrimary()) {
            resetPrimaryContact(customerId, request.getContactType());
        }

        CustomerContact savedContact = contactRepository.save(contact);

        return mapToResponse(savedContact);
    }

    // Retrieve paginated contacts for a customer
    @Transactional(readOnly = true)
    public Page<CustomerContactResponse> getContacts(
            UUID customerId,
            Pageable pageable) {

        findCustomer(customerId);

        return contactRepository
                .findAllByCustomerId(customerId, pageable)
                .map(this::mapToResponse);
    }

    // Retrieve one contact belonging to a customer
    @Transactional(readOnly = true)
    public CustomerContactResponse getContact(
            UUID customerId,
            UUID contactId) {

        CustomerContact contact = findContact(customerId, contactId);

        return mapToResponse(contact);
    }

    // Update an existing contact
    public CustomerContactResponse updateContact(
            UUID customerId,
            UUID contactId,
            CustomerContactRequest request) {

        CustomerContact contact = findContact(customerId, contactId);

        if (request.isPrimary()) {
            resetPrimaryContact(customerId, request.getContactType());
        }

        applyRequest(contact, request);

        CustomerContact updatedContact = contactRepository.save(contact);

        return mapToResponse(updatedContact);
    }

    // Delete a contact
    public void deleteContact(UUID customerId, UUID contactId) {

        CustomerContact contact = findContact(customerId, contactId);

        contactRepository.delete(contact);
    }

    // Reset any existing primary contact of the same type
    private void resetPrimaryContact(
            UUID customerId,
            com.devopslab.customer_management.entity.ContactType contactType) {

        List<CustomerContact> contacts =
                contactRepository.findAllByCustomerId(customerId);

        contacts.stream()
                .filter(contact ->
                        contact.getContactType() == contactType
                        && contact.isPrimary())
                .forEach(contact -> contact.setPrimary(false));
    }

    // Find customer or throw an exception
    private Customer findCustomer(UUID customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: " + customerId));
    }

    // Find contact and ensure it belongs to the specified customer
    private CustomerContact findContact(
            UUID customerId,
            UUID contactId) {

        return contactRepository.findByIdAndCustomerId(
                contactId,
                customerId
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Contact not found with ID: " + contactId));
    }

    // Apply request fields to the entity
    private void applyRequest(
            CustomerContact contact,
            CustomerContactRequest request) {

        contact.setContactType(request.getContactType());
        contact.setLabel(request.getLabel());
        contact.setContactValue(request.getContactValue());
        contact.setPrimary(request.isPrimary());
        contact.setVerified(request.isVerified());
    }

    // Convert entity to response DTO
    private CustomerContactResponse mapToResponse(
            CustomerContact contact) {

        CustomerContactResponse response =
                new CustomerContactResponse();

        response.setId(contact.getId());
        response.setCustomerId(contact.getCustomer().getId());
        response.setContactType(contact.getContactType());
        response.setLabel(contact.getLabel());
        response.setContactValue(contact.getContactValue());
        response.setPrimary(contact.isPrimary());
        response.setVerified(contact.isVerified());
        response.setCreatedAt(contact.getCreatedAt());
        response.setUpdatedAt(contact.getUpdatedAt());

        return response;
    }
}
