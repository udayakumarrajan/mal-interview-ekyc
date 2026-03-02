package com.ekyc.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class VerificationResult {

    @JsonProperty("verification_type")
    private VerificationType verificationType;

    private VerificationStatus status;
    private int confidence;
    private List<String> reasons;

    @JsonProperty("timestamp")
    private Instant timestamp;

    public VerificationResult() {
    }

    public VerificationResult(VerificationType verificationType, VerificationStatus status, int confidence,
                              List<String> reasons, Instant timestamp) {
        this.verificationType = verificationType;
        this.status = status;
        this.confidence = confidence;
        this.reasons = reasons != null ? reasons : List.of();
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }

    public VerificationType getVerificationType() {
        return verificationType;
    }

    public void setVerificationType(VerificationType verificationType) {
        this.verificationType = verificationType;
    }

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public int getConfidence() {
        return confidence;
    }

    public void setConfidence(int confidence) {
        this.confidence = confidence;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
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
        VerificationResult that = (VerificationResult) o;
        return confidence == that.confidence &&
                verificationType == that.verificationType &&
                status == that.status &&
                Objects.equals(reasons, that.reasons);
    }

    @Override
    public int hashCode() {
        return Objects.hash(verificationType, status, confidence, reasons);
    }
}
