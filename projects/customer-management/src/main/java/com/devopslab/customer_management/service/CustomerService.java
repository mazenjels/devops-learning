package com.devopslab.customer_management.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.devopslab.customer_management.dto.CustomerRequest;
import com.devopslab.customer_management.dto.CustomerResponse;
import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerStatus;
import com.devopslab.customer_management.exception.ResourceNotFoundException;
import com.devopslab.customer_management.repository.CustomerRepository;



import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Retrieve all customers
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Retrieve one customer by UUID
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(UUID id) {

        Customer customer = findCustomerEntityById(id);

        return toResponse(customer);
    }

    // Create a new customer
    public CustomerResponse createCustomer(CustomerRequest request) {

        Customer customer = toEntity(request);

        Customer savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    // Update an existing customer
    public CustomerResponse updateCustomer(UUID id, CustomerRequest request) {

        Customer existingCustomer = findCustomerEntityById(id);

        existingCustomer.setCustomerCode(request.getCustomerCode());
        existingCustomer.setFirstName(request.getFirstName());
        existingCustomer.setLastName(request.getLastName());
        existingCustomer.setEmail(request.getEmail());
        existingCustomer.setPhoneNumber(request.getPhoneNumber());
        existingCustomer.setCompanyName(request.getCompanyName());
        existingCustomer.setAddress(request.getAddress());
        existingCustomer.setCity(request.getCity());
        existingCustomer.setCountry(request.getCountry());
        existingCustomer.setCustomerType(request.getCustomerType());

        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return toResponse(updatedCustomer);
    }

    // Deactivate a customer
    public CustomerResponse deactivateCustomer(UUID id) {

        Customer customer = findCustomerEntityById(id);

        customer.setStatus(CustomerStatus.INACTIVE);

        Customer updatedCustomer = customerRepository.save(customer);

        return toResponse(updatedCustomer);
    }

    // Reactivate a customer
    public CustomerResponse activateCustomer(UUID id) {

        Customer customer = findCustomerEntityById(id);

        customer.setStatus(CustomerStatus.ACTIVE);

        Customer updatedCustomer = customerRepository.save(customer);

        return toResponse(updatedCustomer);
    }

    // Internal method to retrieve the JPA entity
    private Customer findCustomerEntityById(UUID id) {

        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + id
                ));
    }

    // Convert CustomerRequest into Customer entity
    private Customer toEntity(CustomerRequest request) {

        Customer customer = new Customer();

        customer.setCustomerCode(request.getCustomerCode());
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setCompanyName(request.getCompanyName());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setCountry(request.getCountry());
        customer.setCustomerType(request.getCustomerType());

        return customer;
    }

    // Convert Customer entity into CustomerResponse
    private CustomerResponse toResponse(Customer customer) {

        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setCustomerCode(customer.getCustomerCode());
        response.setFirstName(customer.getFirstName());
        response.setLastName(customer.getLastName());
        response.setEmail(customer.getEmail());
        response.setPhoneNumber(customer.getPhoneNumber());
        response.setCompanyName(customer.getCompanyName());
        response.setAddress(customer.getAddress());
        response.setCity(customer.getCity());
        response.setCountry(customer.getCountry());
        response.setCustomerType(customer.getCustomerType());
        response.setStatus(customer.getStatus());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());

        return response;
    }
}
