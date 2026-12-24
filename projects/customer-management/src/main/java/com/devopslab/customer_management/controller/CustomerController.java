
package com.devopslab.customer_management.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devopslab.customer_management.dto.CustomerRequest;
import com.devopslab.customer_management.dto.CustomerResponse;
import com.devopslab.customer_management.dto.CustomerValidationResponse;
import com.devopslab.customer_management.entity.CustomerStatus;
import com.devopslab.customer_management.entity.CustomerType;
import com.devopslab.customer_management.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public Page<CustomerResponse> getAllCustomers(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return customerService.getAllCustomers(pageable);
    }

    // GET: Retrieve customer by UUID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // POST: Create customer
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse response = customerService.createCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update customer
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable UUID id,
            @Valid @RequestBody CustomerRequest request) {

        return ResponseEntity.ok(
                customerService.updateCustomer(id, request)
        );
    }

    // PATCH: Deactivate customer
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CustomerResponse> deactivateCustomer(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                customerService.deactivateCustomer(id)
        );
    }

    // PATCH: Reactivate customer
    @PatchMapping("/{id}/activate")
    public ResponseEntity<CustomerResponse> activateCustomer(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                customerService.activateCustomer(id)
        );
    }
    
    @PatchMapping("/{id}/validate")
    public CustomerValidationResponse validateCustomer(
            @PathVariable UUID id) {

        return customerService.validateCustomer(id);
    }
    
    @GetMapping("/search")
    public Page<CustomerResponse> searchCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) CustomerType customerType,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return customerService.searchCustomers(
                keyword,
                status,
                customerType,
                pageable
        );
    }
}
