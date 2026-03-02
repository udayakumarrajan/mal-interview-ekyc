package com.ekyc.engine;

import com.ekyc.model.KYCDecision;
import com.ekyc.model.VerificationResult;

import java.util.List;

public interface DecisionEngine {

    /**
     * Determines the final KYC decision based on verification results.
     * Business rules: APPROVED when all PASS; REJECTED on sanctions hit, expired document, or critical failures;
     * MANUAL_REVIEW on low confidence or partial failures.
     */
    KYCDecision decide(List<VerificationResult> results);
}
