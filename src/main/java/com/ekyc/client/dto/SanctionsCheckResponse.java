package com.ekyc.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class SanctionsCheckResponse {

    private String status; // CLEAR or HIT

    @JsonProperty("match_count")
    private int matchCount;

    private List<Object> matches;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMatchCount() {
        return matchCount;
    }

    public void setMatchCount(int matchCount) {
        this.matchCount = matchCount;
    }

    public List<Object> getMatches() {
        return matches;
    }

    public void setMatches(List<Object> matches) {
        this.matches = matches;
    }
}
