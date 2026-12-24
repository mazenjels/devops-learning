
package com.devopslab.customer_management.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devopslab.customer_management.dto.CustomerProfileRequest;
import com.devopslab.customer_management.dto.CustomerProfileResponse;
import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerProfile;
import com.devopslab.customer_management.exception.ResourceNotFoundException;
import com.devopslab.customer_management.repository.CustomerProfileRepository;
import com.devopslab.customer_management.repository.CustomerRepository;

@Service
@Transactional
public class CustomerProfileService {

    private final CustomerProfileRepository profileRepository;
    private final CustomerRepository customerRepository;

    public CustomerProfileService(
            CustomerProfileRepository profileRepository,
            CustomerRepository customerRepository) {

        this.profileRepository = profileRepository;
        this.customerRepository = customerRepository;
    }

    public CustomerProfileResponse createProfile(
            UUID customerId,
            CustomerProfileRequest request) {

        Customer customer = findCustomer(customerId);

        if (profileRepository.existsByCustomerId(customerId)) {
            throw new IllegalStateException(
                "A profile already exists for this customer."
            );
        }

        CustomerProfile profile = new CustomerProfile();

        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setNationality(request.getNationality());
        profile.setOccupation(request.getOccupation());
        profile.setIndustry(request.getIndustry());
        profile.setWebsite(request.getWebsite());
        profile.setRegistrationNumber(request.getRegistrationNumber());
        profile.setNotes(request.getNotes());

        customer.setProfile(profile);

        CustomerProfile savedProfile =
                profileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse getProfile(UUID customerId) {

        findCustomer(customerId);

        CustomerProfile profile = profileRepository
                .findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Profile not found for customer ID: " + customerId
                ));

        return mapToResponse(profile);
    }

    public CustomerProfileResponse updateProfile(
            UUID customerId,
            CustomerProfileRequest request) {

        CustomerProfile profile = profileRepository
                .findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Profile not found for customer ID: " + customerId
                ));

        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setNationality(request.getNationality());
        profile.setOccupation(request.getOccupation());
        profile.setIndustry(request.getIndustry());
        profile.setWebsite(request.getWebsite());
        profile.setRegistrationNumber(request.getRegistrationNumber());
        profile.setNotes(request.getNotes());

        return mapToResponse(profileRepository.save(profile));
    }

    public void deleteProfile(UUID customerId) {

        CustomerProfile profile = profileRepository
                .findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Profile not found for customer ID: " + customerId
                ));

        profileRepository.delete(profile);
    }

    private Customer findCustomer(UUID customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Customer not found with ID: " + customerId
                ));
    }

    private CustomerProfileResponse mapToResponse(
            CustomerProfile profile) {

        CustomerProfileResponse response =
                new CustomerProfileResponse();

        response.setId(profile.getId());
        response.setCustomerId(profile.getCustomer().getId());
        response.setDateOfBirth(profile.getDateOfBirth());
        response.setNationality(profile.getNationality());
        response.setOccupation(profile.getOccupation());
        response.setIndustry(profile.getIndustry());
        response.setWebsite(profile.getWebsite());
        response.setRegistrationNumber(profile.getRegistrationNumber());
        response.setNotes(profile.getNotes());
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());

        return response;
    }
}
