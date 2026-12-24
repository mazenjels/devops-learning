
package com.devopslab.customer_management.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "tb_customers")
public class Customer {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@NotBlank(message = "Customer code is required")
	@Column(name = "customer_code", nullable = false, unique = true, length = 30)
	private String customerCode;

	@NotBlank(message = "First name is required")
	@Size(max = 100)
	@Column(name = "first_name", nullable = false, length = 100)
	private String firstName;

	@NotBlank(message = "Last name is required")
	@Size(max = 100)
	@Column(name = "last_name", nullable = false, length = 100)
	private String lastName;

	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email address")
	@Column(nullable = false, unique = true, length = 150)
	private String email;

	@Size(max = 30)
	@Column(name = "phone_number", length = 30)
	private String phoneNumber;

	@Size(max = 150)
	@Column(name = "company_name", length = 150)
	private String companyName;

	@Size(max = 255)
	private String address;

	@Size(max = 100)
	private String city;

	@Size(max = 100)
	private String country;

	@NotNull(message = "Customer type is required")
	@Enumerated(EnumType.STRING)
	@Column(name = "customer_type", nullable = false, length = 20)
	private CustomerType customerType;

	@NotNull(message = "Customer status is required")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CustomerStatus status = CustomerStatus.ACTIVE;

	@OneToOne(mappedBy = "customer", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private CustomerProfile profile;

	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CustomerContact> contacts = new ArrayList<>();

	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CustomerDocument> documents = new ArrayList<>();

	@OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private CustomerBankAccount bankAccount;

	public Customer() {
		super();
		// TODO Auto-generated constructor stub
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getCustomerCode() {
		return customerCode;
	}

	public void setCustomerCode(String customerCode) {
		this.customerCode = customerCode;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public CustomerType getCustomerType() {
		return customerType;
	}

	public void setCustomerType(CustomerType customerType) {
		this.customerType = customerType;
	}

	public CustomerStatus getStatus() {
		return status;
	}

	public void setStatus(CustomerStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		this.createdAt = now;
		this.updatedAt = now;

		if (this.status == null) {
			this.status = CustomerStatus.ACTIVE;
		}
	}

	@PreUpdate
	protected void onUpdate() {
		this.updatedAt = LocalDateTime.now();
	}

	public CustomerProfile getProfile() {
		return profile;
	}

	public void setProfile(CustomerProfile profile) {
		this.profile = profile;

		if (profile != null) {
			profile.setCustomer(this);
		}
	}

	public List<CustomerContact> getContacts() {
		return contacts;
	}

	public void setContacts(List<CustomerContact> contacts) {
		this.contacts = contacts;
	}

	public List<CustomerDocument> getDocuments() {
		return documents;
	}

	public void addDocument(CustomerDocument document) {
		documents.add(document);
		document.setCustomer(this);
	}

	public void removeDocument(CustomerDocument document) {
		documents.remove(document);
		document.setCustomer(null);
	}

	public CustomerBankAccount getBankAccount() {
		return bankAccount;
	}

	public void setBankAccount(CustomerBankAccount bankAccount) {
		this.bankAccount = bankAccount;

		if (bankAccount != null) {
			bankAccount.setCustomer(this);
		}
	}

}
