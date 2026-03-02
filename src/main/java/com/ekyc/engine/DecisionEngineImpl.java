package com.ekyc.engine;

import com.ekyc.model.KYCDecision;
import com.ekyc.model.KYCDecisionType;
import com.ekyc.model.VerificationResult;
import com.ekyc.model.VerificationStatus;
import com.ekyc.model.VerificationType;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class DecisionEngineImpl implements DecisionEngine {

    private static final int DOCUMENT_MIN_CONFIDENCE = 85;
    private static final int FACE_MIN_CONFIDENCE = 85;
    private static final int ADDRESS_MIN_CONFIDENCE = 80;

    @Override
    public KYCDecision decide(List<VerificationResult> results) {
        if (results == null || results.isEmpty()) {
            return new KYCDecision(KYCDecisionType.MANUAL_REVIEW, List.of(), Instant.now());
        }

        // Sanctions is critical: must be present and PASS for APPROVED
        Optional<VerificationResult> sanctionsResult = findByType(results, VerificationType.SANCTIONS);
        if (sanctionsResult.isEmpty()) {
            return new KYCDecision(KYCDecisionType.MANUAL_REVIEW, results, Instant.now());
        }
        if (sanctionsResult.get().getStatus() == VerificationStatus.FAIL) {
            return new KYCDecision(KYCDecisionType.REJECTED, results, Instant.now());
        }

        // Rejected: expired document or any FAIL
        for (VerificationResult r : results) {
            if (r.getStatus() == VerificationStatus.FAIL) {
                return new KYCDecision(KYCDecisionType.REJECTED, results, Instant.now());
            }
            if (r.getVerificationType() == VerificationType.ID_DOCUMENT && hasExpiredReason(r)) {
                return new KYCDecision(KYCDecisionType.REJECTED, results, Instant.now());
            }
        }

        // Manual review: any MANUAL_REVIEW status or low confidence
        for (VerificationResult r : results) {
            if (r.getStatus() == VerificationStatus.MANUAL_REVIEW) {
                return new KYCDecision(KYCDecisionType.MANUAL_REVIEW, results, Instant.now());
            }
            if (!meetsConfidenceThreshold(r)) {
                return new KYCDecision(KYCDecisionType.MANUAL_REVIEW, results, Instant.now());
            }
        }

        return new KYCDecision(KYCDecisionType.APPROVED, results, Instant.now());
    }

    private Optional<VerificationResult> findByType(List<VerificationResult> results, VerificationType type) {
        return results.stream()
                .filter(r -> r.getVerificationType() == type)
                .findFirst();
    }

    private boolean hasExpiredReason(VerificationResult r) {
        if (r.getReasons() == null) return false;
        String reasonsLower = r.getReasons().stream()
                .map(String::toLowerCase)
                .collect(Collectors.joining(" "));
        return reasonsLower.contains("expired");
    }

    private boolean meetsConfidenceThreshold(VerificationResult r) {
        int min;
        switch (r.getVerificationType()) {
            case ID_DOCUMENT:
                min = DOCUMENT_MIN_CONFIDENCE;
                break;
            case FACE_MATCH:
                min = FACE_MIN_CONFIDENCE;
                break;
            case ADDRESS:
                min = ADDRESS_MIN_CONFIDENCE;
                break;
            case SANCTIONS:
                return true; // Status already PASS
            default:
                return true;
        }
        return r.getConfidence() > min;
    }
}
