package com.ekyc.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FaceMatchRequest {

    @JsonProperty("customer_id")
    private String customerId;

    @JsonProperty("selfie_url")
    private String selfieUrl;

    @JsonProperty("id_photo_url")
    private String idPhotoUrl;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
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
}
