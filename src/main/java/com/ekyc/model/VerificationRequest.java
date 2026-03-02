package com.ekyc.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class VerificationRequest {

    @JsonProperty("request_id")
    private String requestId;

    @JsonProperty("customer_id")
    @NotBlank(message = "customer_id must not be blank")
    private String customerId;

    @JsonProperty("verification_types")
    @NotEmpty(message = "verification_types must not be empty")
    private List<VerificationType> verificationTypes;

    @Valid
    @NotNull(message = "customer must not be null")
    private Customer customer;

    // Document verification fields
    @JsonProperty("document_image_url")
    private String documentImageUrl;

    @JsonProperty("document_number")
    private String documentNumber;

    @JsonProperty("expiry_date")
    private String expiryDate;

    @JsonProperty("document_type")
    private String documentType;

    // Biometric fields
    @JsonProperty("selfie_url")
    private String selfieUrl;

    @JsonProperty("id_photo_url")
    private String idPhotoUrl;

    // Address verification fields
    @JsonProperty("proof_url")
    private String proofUrl;

    @JsonProperty("proof_type")
    private String proofType;

    @JsonProperty("proof_date")
    private String proofDate;

    // Sanctions screening
    private String nationality;

    @JsonProperty("timestamp")
    private Instant timestamp;

    public VerificationRequest() {
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<VerificationType> getVerificationTypes() {
        return verificationTypes;
    }

    public void setVerificationTypes(List<VerificationType> verificationTypes) {
        this.verificationTypes = verificationTypes;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getDocumentImageUrl() {
        return documentImageUrl;
    }

    public void setDocumentImageUrl(String documentImageUrl) {
        this.documentImageUrl = documentImageUrl;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getSelfieUrl() {
        return selfieUrl;
    }

    public void setSelfieUrl(String selfieUrl) {
        this.selfieUrl = selfieUrl;
    }

    public String getIdPhotoUrl() {
        return idPhotoUrl;
    }

    public void setIdPhotoUrl(String idPhotoUrl) {
        this.idPhotoUrl = idPhotoUrl;
    }

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public String getProofType() {
        return proofType;
    }

    public void setProofType(String proofType) {
        this.proofType = proofType;
    }

    public String getProofDate() {
        return proofDate;
    }

    public void setProofDate(String proofDate) {
        this.proofDate = proofDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VerificationRequest that = (VerificationRequest) o;
        return Objects.equals(requestId, that.requestId) &&
                Objects.equals(customerId, that.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestId, customerId);
    }
}
