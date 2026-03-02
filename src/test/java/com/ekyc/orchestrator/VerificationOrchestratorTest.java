package com.ekyc.orchestrator;

import com.ekyc.client.AddressVerificationClient;
import com.ekyc.client.BiometricVerificationClient;
import com.ekyc.client.DocumentVerificationClient;
import com.ekyc.client.SanctionsScreeningClient;
import com.ekyc.engine.DecisionEngine;
import com.ekyc.exception.ServiceException;
import com.ekyc.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationOrchestratorTest {

    @Mock DocumentVerificationClient documentClient;
    @Mock BiometricVerificationClient biometricClient;
    @Mock AddressVerificationClient addressClient;
    @Mock SanctionsScreeningClient sanctionsClient;
    @Mock DecisionEngine decisionEngine;

    VerificationOrchestrator orchestrator;
    VerificationRequest request;

    @BeforeEach
    void setUp() {
        orchestrator = new VerificationOrchestrator(documentClient, biometricClient, addressClient, sanctionsClient, decisionEngine, Executors.newFixedThreadPool(4));
        request = new VerificationRequest();
        request.setRequestId("REQ-12345");
        request.setCustomerId("CUST-001");
        request.setCustomer(new Customer("CUST-001", "Jane Doe", "1990-05-15", "jane@example.com", "+1-555-0123", "123 Main St"));
        request.setVerificationTypes(List.of(VerificationType.ID_DOCUMENT, VerificationType.FACE_MATCH, VerificationType.ADDRESS, VerificationType.SANCTIONS));
    }

    @Test
    void verify_callsAllClientsAndReturnsDecision_whenAllPass() {
        when(documentClient.verify(any())).thenReturn(result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95));
        when(biometricClient.verify(any())).thenReturn(result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92));
        when(addressClient.verify(any())).thenReturn(result(VerificationType.ADDRESS, VerificationStatus.PASS, 88));
        when(sanctionsClient.verify(any())).thenReturn(result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100));

        List<VerificationResult> expectedResults = List.of(
                result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95),
                result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92),
                result(VerificationType.ADDRESS, VerificationStatus.PASS, 88),
                result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100)
        );
        KYCDecision expectedDecision = new KYCDecision(KYCDecisionType.APPROVED, expectedResults, java.time.Instant.now());
        when(decisionEngine.decide(any())).thenReturn(expectedDecision);

        KYCDecision decision = orchestrator.verify(request);

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.APPROVED);
        verify(documentClient).verify(request);
        verify(biometricClient).verify(request);
        verify(addressClient).verify(request);
        verify(sanctionsClient).verify(request);
        verify(decisionEngine).decide(any());
    }

    @Test
    void verify_handlesClientException_andReturnsDecisionWithFailureResult() {
        when(documentClient.verify(any())).thenThrow(new ServiceException("Document service unavailable"));
        when(biometricClient.verify(any())).thenReturn(result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92));
        when(addressClient.verify(any())).thenReturn(result(VerificationType.ADDRESS, VerificationStatus.PASS, 88));
        when(sanctionsClient.verify(any())).thenReturn(result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100));

        when(decisionEngine.decide(any())).thenAnswer(inv -> {
            List<VerificationResult> results = inv.getArgument(0);
            return new KYCDecision(KYCDecisionType.MANUAL_REVIEW, results, java.time.Instant.now());
        });

        KYCDecision decision = orchestrator.verify(request);

        assertThat(decision.getVerificationResults()).hasSize(4);
        assertThat(decision.getVerificationResults().stream()
                .filter(r -> r.getVerificationType() == VerificationType.ID_DOCUMENT)
                .findFirst()).get().satisfies(r -> {
            assertThat(r.getStatus()).isEqualTo(VerificationStatus.MANUAL_REVIEW);
            assertThat(r.getReasons()).isNotEmpty();
        });
    }

    @Test
    void verify_runsClientsInParallel_totalTimeIsRoughlyMaxNotSum() throws Exception {
        Executor executor = Executors.newFixedThreadPool(4);
        orchestrator = new VerificationOrchestrator(documentClient, biometricClient, addressClient, sanctionsClient, decisionEngine, executor);

        long delayMs = 150;
        when(documentClient.verify(any())).thenAnswer(inv -> {
            Thread.sleep(delayMs);
            return result(VerificationType.ID_DOCUMENT, VerificationStatus.PASS, 95);
        });
        when(biometricClient.verify(any())).thenAnswer(inv -> {
            Thread.sleep(delayMs);
            return result(VerificationType.FACE_MATCH, VerificationStatus.PASS, 92);
        });
        when(addressClient.verify(any())).thenAnswer(inv -> {
            Thread.sleep(delayMs);
            return result(VerificationType.ADDRESS, VerificationStatus.PASS, 88);
        });
        when(sanctionsClient.verify(any())).thenAnswer(inv -> {
            Thread.sleep(delayMs);
            return result(VerificationType.SANCTIONS, VerificationStatus.PASS, 100);
        });
        when(decisionEngine.decide(any())).thenAnswer(inv -> {
            List<VerificationResult> results = inv.getArgument(0);
            return new KYCDecision(KYCDecisionType.APPROVED, results, java.time.Instant.now());
        });

        long start = System.currentTimeMillis();
        KYCDecision decision = orchestrator.verify(request);
        long elapsed = System.currentTimeMillis() - start;

        assertThat(decision.getDecision()).isEqualTo(KYCDecisionType.APPROVED);
        // If sequential: 4 * 150ms = 600ms. Parallel: ~150ms + small overhead. Assert under 400ms.
        assertThat(elapsed).isLessThan(400);
    }

    private static VerificationResult result(VerificationType type, VerificationStatus status, int confidence) {
        return new VerificationResult(type, status, confidence, List.of(), java.time.Instant.now());
    }
}
