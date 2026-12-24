
package com.devopslab.customer_management.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

public class CustomerProfileRequest {

    private LocalDate dateOfBirth;

    @Size(max = 100)
    private String nationality;

    @Size(max = 150)
    private String occupation;

    @Size(max = 150)
    private String industry;

    @Size(max = 255)
    private String website;

    @Size(max = 100)
    private String registrationNumber;

    private String notes;

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
