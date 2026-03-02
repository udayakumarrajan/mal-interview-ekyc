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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DocumentVerificationClientTest {

    static final int WIREMOCK_PORT = 18089;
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
        request = new VerificationRequest();
        request.setCustomerId("CUST-001");
        request.setCustomer(new Customer("CUST-001", "Jane Doe", "1990-05-15", "jane@example.com", "+1-555-0123", "123 Main St"));
        request.setDocumentType("PASSPORT");
        request.setDocumentNumber("P12345678");
        request.setExpiryDate("2027-12-31");
        request.setDocumentImageUrl("https://example.com/doc.png");
    }

    @Test
    void verify_returnsResult_whenServiceReturnsPass() {
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"PASS\",\"confidence\":95,\"reasons\":[]}")));

        VerificationResult result = client.verify(request);

        assertThat(result.getVerificationType()).isEqualTo(VerificationType.ID_DOCUMENT);
        assertThat(result.getStatus()).isEqualTo(VerificationStatus.PASS);
        assertThat(result.getConfidence()).isEqualTo(95);
        assertThat(result.getReasons()).isEmpty();
    }

    @Test
    void verify_returnsFail_whenServiceReturnsFail() {
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"FAIL\",\"confidence\":0,\"reasons\":[\"Document expired\"]}")));

        VerificationResult result = client.verify(request);

        assertThat(result.getStatus()).isEqualTo(VerificationStatus.FAIL);
        assertThat(result.getReasons()).contains("Document expired");
    }

    @Test
    void verify_throwsServiceException_whenServiceReturns500() {
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> client.verify(request))
                .isInstanceOf(com.ekyc.exception.ServiceException.class);
    }

    @Test
    void verify_throwsRateLimitException_whenServiceReturns429() {
        wireMockServer.stubFor(post(urlPathEqualTo("/api/v1/verify-document"))
                .willReturn(aResponse().withStatus(429)));

        assertThatThrownBy(() -> client.verify(request))
                .isInstanceOf(com.ekyc.exception.RateLimitException.class);
    }
}
