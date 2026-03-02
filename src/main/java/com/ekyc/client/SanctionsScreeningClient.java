package com.ekyc.client;

import com.ekyc.client.dto.SanctionsCheckRequest;
import com.ekyc.client.dto.SanctionsCheckResponse;
import com.ekyc.config.EkycServiceProperties;
import com.ekyc.config.RestClientConfig;
import com.ekyc.exception.ClientErrorException;
import com.ekyc.exception.RateLimitException;
import com.ekyc.exception.ServiceException;
import com.ekyc.model.Customer;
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
public class SanctionsScreeningClient {

    private final RestClient restClient;
    private final String path;

    public SanctionsScreeningClient(
            @Qualifier(RestClientConfig.SANCTIONS_REST_CLIENT) RestClient restClient,
            EkycServiceProperties properties) {
        this.restClient = restClient;
        this.path = properties.getServices().getSanctions().getPath();
    }

    @Retryable(retryFor = ServiceException.class, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 4000))
    public VerificationResult verify(VerificationRequest request) {
        Customer c = request.getCustomer();
        SanctionsCheckRequest body = new SanctionsCheckRequest();
        body.setCustomerId(request.getCustomerId());
        body.setFullName(c != null ? c.getFullName() : null);
        body.setDateOfBirth(c != null ? c.getDateOfBirth() : null);
        body.setNationality(request.getNationality());

        try {
            SanctionsCheckResponse response = restClient.post()
                    .uri(path)
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        if (res.getStatusCode().value() == 429) {
                            throw new RateLimitException("Sanctions screening rate limit exceeded");
                        }
                        throw new ClientErrorException("Sanctions screening failed: " + res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ServiceException("Sanctions screening service error: " + res.getStatusCode());
                    })
                    .body(SanctionsCheckResponse.class);

            // CLEAR -> PASS, HIT -> FAIL
            VerificationStatus status = "HIT".equalsIgnoreCase(response.getStatus())
                    ? VerificationStatus.FAIL
                    : VerificationStatus.PASS;
            int confidence = status == VerificationStatus.PASS ? 100 : 0;
            List<String> reasons = status == VerificationStatus.FAIL && response.getMatchCount() > 0
                    ? List.of("Sanctions list match: " + response.getMatchCount() + " match(es)")
                    : List.of();

            return new VerificationResult(
                    VerificationType.SANCTIONS,
                    status,
                    confidence,
                    reasons,
                    Instant.now()
            );
        } catch (RateLimitException | ClientErrorException e) {
            throw e;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Sanctions screening failed", e);
        }
    }
}
