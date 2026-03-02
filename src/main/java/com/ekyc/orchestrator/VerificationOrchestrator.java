package com.ekyc.orchestrator;

import com.ekyc.client.AddressVerificationClient;
import com.ekyc.client.BiometricVerificationClient;
import com.ekyc.client.DocumentVerificationClient;
import com.ekyc.client.SanctionsScreeningClient;
import com.ekyc.engine.DecisionEngine;
import com.ekyc.exception.ServiceException;
import com.ekyc.model.KYCDecision;
import com.ekyc.model.VerificationResult;
import com.ekyc.model.VerificationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Component
public class VerificationOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(VerificationOrchestrator.class);

    private final DocumentVerificationClient documentClient;
    private final BiometricVerificationClient biometricClient;
    private final AddressVerificationClient addressClient;
    private final SanctionsScreeningClient sanctionsClient;
    private final DecisionEngine decisionEngine;
    private final Executor executor;

    public VerificationOrchestrator(DocumentVerificationClient documentClient,
                                   BiometricVerificationClient biometricClient,
                                   AddressVerificationClient addressClient,
                                   SanctionsScreeningClient sanctionsClient,
                                   DecisionEngine decisionEngine,
                                   Executor executor) {
        this.documentClient = documentClient;
        this.biometricClient = biometricClient;
        this.addressClient = addressClient;
        this.sanctionsClient = sanctionsClient;
        this.decisionEngine = decisionEngine;
        this.executor = executor;
    }

    public KYCDecision verify(com.ekyc.model.VerificationRequest request) {
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        log.info("Starting eKYC verification for customer {}", maskCustomerId(request.getCustomerId()));

        List<VerificationResult> results = runVerificationsInParallel(request);

        KYCDecision decision = decisionEngine.decide(results);
        log.info("eKYC verification completed with decision {} for request {}", decision.getDecision(), requestId);
        MDC.remove("requestId");
        return decision;
    }

    /**
     * Runs all requested verification types in parallel. Total time is roughly the max of individual call latencies.
     */
    List<VerificationResult> runVerificationsInParallel(com.ekyc.model.VerificationRequest request) {
        List<CompletableFuture<VerificationResult>> futures = new ArrayList<>();
        for (VerificationType type : request.getVerificationTypes()) {
            CompletableFuture<VerificationResult> future = CompletableFuture
                    .supplyAsync(() -> callClient(type, request), executor)
                    .exceptionally(ex -> {
                        log.warn("Verification failed for type {}: {}", type, ex.getMessage());
                        return toFailureResult(type, ex);
                    });
            futures.add(future);
        }
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        List<VerificationResult> results = new ArrayList<>();
        for (CompletableFuture<VerificationResult> f : futures) {
            results.add(f.join());
        }
        return results;
    }

    private VerificationResult callClient(VerificationType type, com.ekyc.model.VerificationRequest request) {
        return switch (type) {
            case ID_DOCUMENT -> documentClient.verify(request);
            case FACE_MATCH -> biometricClient.verify(request);
            case ADDRESS -> addressClient.verify(request);
            case SANCTIONS -> sanctionsClient.verify(request);
        };
    }

    private VerificationResult toFailureResult(VerificationType type, Throwable e) {
        String reason = e instanceof ServiceException ? e.getMessage() : "Service unavailable";
        return new VerificationResult(
                type,
                type == VerificationType.SANCTIONS ? com.ekyc.model.VerificationStatus.FAIL : com.ekyc.model.VerificationStatus.MANUAL_REVIEW,
                0,
                List.of(reason),
                Instant.now()
        );
    }

    private static String maskCustomerId(String customerId) {
        if (customerId == null || customerId.length() < 4) return "***";
        return customerId.substring(0, 3) + "***";
    }
}
