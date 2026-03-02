package com.ekyc.client;

import com.ekyc.model.Customer;
import com.ekyc.model.VerificationRequest;
import com.ekyc.model.VerificationResult;
import com.ekyc.model.VerificationStatus;
import com.ekyc.model.VerificationType;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * M2: Retry behavior tests - retry on 5xx/timeout, no retry on 4xx.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RetryBehaviorTest {

    static final int WIREMOCK_PORT = 18090;
    static final WireMockServer wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().port(WIREMOCK_PORT));

    @BeforeAll
    static void startWireMock() {
        wireMockServer.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("ekyc.services.document.base-url", () -> "http://localhost:" + WIREMOCK_PORT);
    }

    @Autowired
    DocumentVerificationClient client;

    VerificationRequest request;

    @BeforeEach
    void setUp() {
        wireMockServer.resetAll();
        request = new VerificationRequest();
        request.setCustomerId("CUST-001");
        request.setCustomer(new Customer("CUST-001", "Jane Doe", "1990-05-15", "jane@example.com", "+1-555-0123", "123 Main St"));
        request.setDocumentType("PASSPORT");
        request.setDocumentNumber("P12345678");
        request.setExpiryDate("2027-12-31");
        request.setDocumentImageUrl("https://example.com/doc.png");
    }

    @Test
    void no_retry_on_4xx_fails_immediately() {
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .willReturn(aResponse().withStatus(400)));

        assertThatThrownBy(() -> client.verify(request))
                .isInstanceOf(com.ekyc.exception.ClientErrorException.class);

        wireMockServer.verify(1, postRequestedFor(urlPathEqualTo("/api/v1/verify-document")));
    }

    @Test
    void retry_on_5xx_then_succeed() {
        // Stub for second attempt (success) - register first so it is checked when state is "second"
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .inScenario("retry")
                .whenScenarioStateIs("second")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"PASS\",\"confidence\":95,\"reasons\":[]}")));
        // Stub for first attempt (503) then transition to "second"
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .inScenario("retry")
                .whenScenarioStateIs(com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED)
                .willSetStateTo("second")
                .willReturn(aResponse().withStatus(503)));

        VerificationResult result = client.verify(request);

        assertThat(result.getStatus()).isEqualTo(VerificationStatus.PASS);
        wireMockServer.verify(2, postRequestedFor(urlPathEqualTo("/api/v1/verify-document")));
    }
}
