package com.ekyc.client;

import com.ekyc.client.dto.DocumentVerifyRequest;
import com.ekyc.client.dto.DocumentVerifyResponse;
import com.ekyc.config.EkycServiceProperties;
import com.ekyc.config.RestClientConfig;
import com.ekyc.exception.ClientErrorException;
import com.ekyc.exception.RateLimitException;
import com.ekyc.exception.ServiceException;
import com.ekyc.model.VerificationRequest;
import com.ekyc.model.VerificationResult;
import com.ekyc.model.VerificationStatus;
import com.ekyc.model.VerificationType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Component
public class DocumentVerificationClient {

    private final RestClient restClient;
    private final String path;

    public DocumentVerificationClient(
            @Qualifier(RestClientConfig.DOCUMENT_REST_CLIENT) RestClient restClient,
            EkycServiceProperties properties) {
        this.restClient = restClient;
        this.path = properties.getServices().getDocument().getPath();
    }

    @Retryable(retryFor = ServiceException.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 4000))
    public VerificationResult verify(VerificationRequest request) {
        DocumentVerifyRequest body = new DocumentVerifyRequest();
        body.setCustomerId(request.getCustomerId());
        body.setDocumentType(request.getDocumentType() != null ? request.getDocumentType() : "PASSPORT");
        body.setDocumentNumber(request.getDocumentNumber());
        body.setExpiryDate(request.getExpiryDate());
        body.setDocumentImageUrl(request.getDocumentImageUrl());

        try {
            DocumentVerifyResponse response = restClient.post()
                    .uri(path)
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            throw new RateLimitException("Document verification rate limit exceeded");
                        }
                        throw new ClientErrorException("Document verification failed: " + res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ServiceException("Document verification service error: " + res.getStatusCode());
                    })
                    .body(DocumentVerifyResponse.class);

            VerificationStatus status = mapStatus(response.getStatus());
            return new VerificationResult(
                    VerificationType.ID_DOCUMENT,
                    status,
                    response.getConfidence(),
                    response.getReasons() != null ? response.getReasons() : List.of(),
                    Instant.now()
            );
        } catch (RateLimitException | ClientErrorException e) {
            throw e;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Document verification failed", e);
        }
    }

    private static VerificationStatus mapStatus(String status) {
        if (status == null) return VerificationStatus.MANUAL_REVIEW;
        return switch (status.toUpperCase()) {
            case "PASS" -> VerificationStatus.PASS;
            case "FAIL" -> VerificationStatus.FAIL;
            default -> VerificationStatus.MANUAL_REVIEW;
        };
    }
}
