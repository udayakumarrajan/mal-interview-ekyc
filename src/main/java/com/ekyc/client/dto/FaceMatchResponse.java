package com.ekyc.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FaceMatchResponse {

    private String status;
    private int confidence;

    @JsonProperty("similarity_score")
    private double similarityScore;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getConfidence() {
        return confidence;
    }

    public void setConfidence(int confidence) {
        this.confidence = confidence;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }

    public void setSimilarityScore(double similarityScore) {
        this.similarityScore = similarityScore;
    }
}
