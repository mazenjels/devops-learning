
package com.devopslab.customer_management.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.devopslab.customer_management.dto.CustomerProfileRequest;
import com.devopslab.customer_management.dto.CustomerProfileResponse;
import com.devopslab.customer_management.service.CustomerProfileService;

@RestController
@RequestMapping("/api/customers/{customerId}/profile")
public class CustomerProfileController {

    private final CustomerProfileService profileService;

    public CustomerProfileController(
            CustomerProfileService profileService) {
        this.profileService = profileService;
    }

    // Create a customer profile
    @PostMapping
    public ResponseEntity<CustomerProfileResponse> createProfile(
            @PathVariable UUID customerId,
            @Valid @RequestBody CustomerProfileRequest request) {

        CustomerProfileResponse response =
                profileService.createProfile(customerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Retrieve a customer profile
    @GetMapping
    public ResponseEntity<CustomerProfileResponse> getProfile(
            @PathVariable UUID customerId) {

        return ResponseEntity.ok(
                profileService.getProfile(customerId));
    }

    // Update a customer profile
    @PutMapping
    public ResponseEntity<CustomerProfileResponse> updateProfile(
            @PathVariable UUID customerId,
            @Valid @RequestBody CustomerProfileRequest request) {

        return ResponseEntity.ok(
                profileService.updateProfile(customerId, request));
    }

    // Delete a customer profile
    @DeleteMapping
    public ResponseEntity<Void> deleteProfile(
            @PathVariable UUID customerId) {

        profileService.deleteProfile(customerId);

        return ResponseEntity.noContent().build();
    }
}
