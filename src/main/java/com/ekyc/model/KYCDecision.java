package com.ekyc.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class KYCDecision {

    private KYCDecisionType decision;

    @JsonProperty("verification_results")
    private List<VerificationResult> verificationResults;

    @JsonProperty("timestamp")
    private Instant timestamp;

    public KYCDecision() {
    }

    public KYCDecision(KYCDecisionType decision, List<VerificationResult> verificationResults, Instant timestamp) {
        this.decision = decision;
        this.verificationResults = verificationResults != null ? verificationResults : List.of();
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }

    public KYCDecisionType getDecision() {
        return decision;
    }

    public void setDecision(KYCDecisionType decision) {
        this.decision = decision;
    }

    public List<VerificationResult> getVerificationResults() {
        return verificationResults;
    }

    public void setVerificationResults(List<VerificationResult> verificationResults) {
        this.verificationResults = verificationResults;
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
        KYCDecision that = (KYCDecision) o;
        return decision == that.decision &&
                Objects.equals(verificationResults, that.verificationResults);
    }

    @Override
    public int hashCode() {
        return Objects.hash(decision, verificationResults);
    }
}
