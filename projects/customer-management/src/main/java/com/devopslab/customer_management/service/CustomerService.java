package com.devopslab.customer_management.service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.devopslab.customer_management.dto.BankAccountCustomerResponse;
import com.devopslab.customer_management.dto.CustomerBankAccountResponse;
import com.devopslab.customer_management.dto.CustomerRequest;
import com.devopslab.customer_management.dto.CustomerResponse;
import com.devopslab.customer_management.dto.CustomerValidationResponse;
import com.devopslab.customer_management.entity.BankAccountStatus;
import com.devopslab.customer_management.entity.Customer;
import com.devopslab.customer_management.entity.CustomerBankAccount;
import com.devopslab.customer_management.entity.CustomerStatus;
import com.devopslab.customer_management.entity.CustomerType;
import com.devopslab.customer_management.exception.ResourceNotFoundException;
import com.devopslab.customer_management.repository.CustomerBankAccountRepository;
import com.devopslab.customer_management.repository.CustomerRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final CustomerBankAccountRepository bankAccountRepository;
	private static final SecureRandom RANDOM = new SecureRandom();

	public CustomerService(CustomerRepository customerRepository, CustomerBankAccountRepository bankAccountRepository) {

		this.customerRepository = customerRepository;
		this.bankAccountRepository = bankAccountRepository;
	}

	// Retrieve all customers
	@Transactional(readOnly = true)
	public List<CustomerResponse> getAllCustomers() {

		return customerRepository.findAll().stream().map(this::toResponse).toList();
	}

	// Retrieve one customer by UUID
	@Transactional(readOnly = true)
	public CustomerResponse getCustomerById(UUID id) {

		Customer customer = findCustomerEntityById(id);

		return toResponse(customer);
	}

	// Create a new customer
	public CustomerResponse createCustomer(CustomerRequest request) {

		validateDuplicateCustomer(request);

		Customer customer = toEntity(request);
		customer.setCustomerCode(generateCustomerCode());

		Customer savedCustomer = customerRepository.save(customer);

		return toResponse(savedCustomer);
	}

	// Update an existing customer
	public CustomerResponse updateCustomer(UUID id, CustomerRequest request) {

		Customer existingCustomer = findCustomerEntityById(id);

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
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
	}

	// Convert CustomerRequest into Customer entity
	private Customer toEntity(CustomerRequest request) {

		Customer customer = new Customer();

		customer.setFirstName(request.getFirstName());
		customer.setLastName(request.getLastName());
		customer.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));

		customer.setPhoneNumber(request.getPhoneNumber() == null ? null : request.getPhoneNumber().trim());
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

	private String generateCustomerCode() {
		String customerCode;

		do {
			String digits = String.format("%016d", new java.security.SecureRandom().nextLong(1_000_000_000_000_000L));

			customerCode = digits.substring(0, 4) + " " + digits.substring(4, 8) + " " + digits.substring(8, 12) + "-"
					+ digits.substring(12, 14) + "-" + digits.substring(14, 16);

		} while (customerRepository.existsByCustomerCode(customerCode));

		return customerCode;
	}

	private void validateDuplicateCustomer(CustomerRequest request) {

		if (customerRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {

			throw new IllegalStateException("A customer with this email already exists.");
		}

		if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()
				&& customerRepository.existsByPhoneNumber(request.getPhoneNumber().trim())) {

			throw new IllegalStateException("A customer with this phone number already exists.");
		}
	}

	@Transactional
	public CustomerValidationResponse validateCustomer(UUID id) {

		Customer customer = findCustomerEntityById(id);

		// Check whether this customer already has a bank account
		CustomerBankAccount bankAccount = bankAccountRepository.findByCustomerId(id).orElse(null);

		// Generate an account only if one does not already exist
		if (bankAccount == null) {

			bankAccount = new CustomerBankAccount();

			bankAccount.setAccountNumber(generateBankAccountNumber());
			bankAccount.setAccountStatus(BankAccountStatus.ACTIVE);

//            customer.setBankAccount(bankAccount);
			bankAccount.setCustomer(customer);
			bankAccountRepository.save(bankAccount);
		}

		// Update customer status
		customer.setStatus(CustomerStatus.VALIDATED);

		Customer savedCustomer = customerRepository.save(customer);

		return toValidationResponse(savedCustomer, bankAccount);
	}

	private String generateBankAccountNumber() {

		String accountNumber;

		do {
			// Generate a 10-digit account serial
			StringBuilder serial = new StringBuilder();

			for (int i = 0; i < 10; i++) {
				serial.append(RANDOM.nextInt(10));
			}

			// Simulated DRC bank and branch codes
			String bankCode = "001";
			String branchCode = "00001";

			// Generate check digit
			String accountData = bankCode + branchCode + serial;

			int checkDigit = calculateLuhnCheckDigit(accountData);

			// Assemble the account number
			accountNumber = "DRC-" + bankCode + "-" + branchCode + "-" + serial + "-" + checkDigit;

		} while (bankAccountRepository.existsByAccountNumber(accountNumber));

		return accountNumber;
	}

	private CustomerValidationResponse toValidationResponse(Customer customer, CustomerBankAccount bankAccount) {

		// Map bank account information
		CustomerBankAccountResponse accountResponse = new CustomerBankAccountResponse();

		accountResponse.setId(bankAccount.getId());
		accountResponse.setAccountNumber(bankAccount.getAccountNumber());
		accountResponse.setAccountStatus(bankAccount.getAccountStatus());
		accountResponse.setCreatedAt(bankAccount.getCreatedAt());
		accountResponse.setUpdatedAt(bankAccount.getUpdatedAt());

		// Map associated customer information
		BankAccountCustomerResponse customerResponse = new BankAccountCustomerResponse();

		customerResponse.setId(customer.getId());
		customerResponse.setCustomerCode(customer.getCustomerCode());
		customerResponse.setFirstName(customer.getFirstName());
		customerResponse.setLastName(customer.getLastName());
		customerResponse.setEmail(customer.getEmail());
		customerResponse.setPhoneNumber(customer.getPhoneNumber());
		customerResponse.setCompanyName(customer.getCompanyName());
		customerResponse.setCustomerType(customer.getCustomerType());

		accountResponse.setCustomer(customerResponse);

		// Map validation response
		CustomerValidationResponse response = new CustomerValidationResponse();

		response.setCustomerCode(customer.getCustomerCode());
		response.setStatus(customer.getStatus());
		response.setBankAccount(accountResponse);

		return response;
	}

	private int calculateLuhnCheckDigit(String number) {

		int sum = 0;
		boolean doubleDigit = true;

		for (int i = number.length() - 1; i >= 0; i--) {

			int digit = Character.getNumericValue(number.charAt(i));

			if (doubleDigit) {
				digit *= 2;

				if (digit > 9) {
					digit -= 9;
				}
			}

			sum += digit;
			doubleDigit = !doubleDigit;
		}

		return (10 - (sum % 10)) % 10;
	}

	@Transactional(readOnly = true)
	public Page<CustomerResponse> getAllCustomers(Pageable pageable) {

		return customerRepository.searchCustomers("", null, null, pageable).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public Page<CustomerResponse> searchCustomers(String keyword, CustomerStatus status, CustomerType customerType,
			Pageable pageable) {

		String normalizedKeyword = (keyword == null || keyword.isBlank()) ? "" : keyword.trim();

		return customerRepository.searchCustomers(normalizedKeyword, status, customerType, pageable)
				.map(this::toResponse);
	}
}
