package com.ekyc.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AddressVerifyRequest {

    @JsonProperty("customer_id")
    private String customerId;

    private String address;

    @JsonProperty("proof_type")
    private String proofType;

    @JsonProperty("proof_date")
    private String proofDate;

    @JsonProperty("proof_url")
    private String proofUrl;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }
}
