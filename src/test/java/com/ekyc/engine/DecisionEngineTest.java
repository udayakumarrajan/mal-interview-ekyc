package com.ekyc.engine;

import com.ekyc.model.KYCDecision;
import com.ekyc.model.KYCDecisionType;
import com.ekyc.model.VerificationResult;
import com.ekyc.model.VerificationStatus;
import com.ekyc.model.VerificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionEngineTest {

    private DecisionEngine decisionEngine;

    @BeforeEach
    void setUp() {
        decisionEngine = new DecisionEngineImpl();
    }

    @Test
    void test_all_verifications_pass_returns_approved() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.APPROVED);
        assertThat(decision.getVerificationResults()).hasSize(4);
    }

    @Test
    void test_sanctions_hit_returns_rejected() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.FAIL, 0, List.of("Match found"))
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.REJECTED);
    }

    @Test
    void test_low_confidence_face_match_returns_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 70, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
    }

    @Test
    void test_expired_document_returns_rejected() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.FAIL, 0, List.of("Document expired")),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.REJECTED);
    }

    @Test
    void test_expired_document_in_reasons_returns_rejected() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.MANUAL_REVIEW, 50, List.of("expired document")),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.REJECTED);
    }

    @Test
    void test_partial_failures_returns_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.MANUAL_REVIEW, 82, List.of("Low similarity")),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
    }

    @Test
    void test_any_fail_status_other_than_sanctions_can_lead_to_rejected_or_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.FAIL, 0, List.of("Invalid document")),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.REJECTED);
    }

    @Test
    void test_low_confidence_document_returns_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 80, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
    }

    @Test
    void test_low_confidence_address_returns_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 75, List.of()),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
    }

    @Test
    void test_empty_results_returns_manual_review() {
        KYCDecision decision = decisionEngine.decide(List.of());

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
        assertThat(decision.getVerificationResults()).isEmpty();
    }

    @Test
    void test_sanctions_missing_but_other_pass_returns_manual_review() {
        List<VerificationResult> results = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95, List.of()),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92, List.of()),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88, List.of())
        );

        KYCDecision decision = decisionEngine.decide(results);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.MANUAL_REVIEW);
    }

    private static VerificationResult result(VerificationType type, VerificationStatus status, int confidence, List<String> reasons) {
        return new VerificationResult(type, status, confidence, reasons, Instant.now());
    }
}
