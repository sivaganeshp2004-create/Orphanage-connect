package com.orphanageconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class OrphanageSubmissionDto {

    @NotBlank(message = "Orphanage name is required")
    @Size(max = 150, message = "Orphanage name cannot exceed 150 characters")
    private String orphanageName;

    @NotBlank(message = "District selection is required")
    private String district;

    @NotBlank(message = "Complete physical address is required")
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @NotBlank(message = "Contact phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s()]{7,25}$", message = "Please enter a valid phone number")
    private String contact;

    private String email;

    @NotBlank(message = "Brief description is required")
    private String description;

    @PositiveOrZero(message = "Number of children must be 0 or more")
    private Integer childrenCount;

    @NotBlank(message = "Bank name is required")
    @Size(max = 100)
    private String bankName;

    @NotBlank(message = "Account number is required")
    @Size(max = 50)
    private String accountNumber;

    @NotBlank(message = "IFSC code is required")
    @Size(max = 25)
    private String ifscCode;

    @NotBlank(message = "Official UPI ID is required")
    @Size(max = 80)
    private String upiId;

    private MultipartFile qrCodeImage;

    private MultipartFile supportingDocument;

    public OrphanageSubmissionDto() {
    }

    public String getOrphanageName() {
        return orphanageName;
    }

    public void setOrphanageName(String orphanageName) {
        this.orphanageName = orphanageName;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getChildrenCount() {
        return childrenCount;
    }

    public void setChildrenCount(Integer childrenCount) {
        this.childrenCount = childrenCount;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getIfscCode() {
        return ifscCode;
    }

    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    public String getUpiId() {
        return upiId;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }

    public MultipartFile getQrCodeImage() {
        return qrCodeImage;
    }

    public void setQrCodeImage(MultipartFile qrCodeImage) {
        this.qrCodeImage = qrCodeImage;
    }

    public MultipartFile getSupportingDocument() {
        return supportingDocument;
    }

    public void setSupportingDocument(MultipartFile supportingDocument) {
        this.supportingDocument = supportingDocument;
    }
}
