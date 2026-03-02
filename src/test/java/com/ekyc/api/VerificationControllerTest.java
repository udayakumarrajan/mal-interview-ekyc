package com.ekyc.api;

import com.ekyc.model.Customer;
import com.ekyc.model.KYCDecisionType;
import com.ekyc.model.VerificationRequest;
import com.ekyc.model.VerificationType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VerificationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean com.ekyc.orchestrator.VerificationOrchestrator orchestrator;

    @Test
    void verify_returnsKycDecision() throws Exception {
        VerificationRequest request = new VerificationRequest();
        request.setRequestId("REQ-12345");
        request.setCustomerId("CUST-001");
        request.setCustomer(new Customer("CUST-001", "Jane Doe", "1990-05-15", "jane@example.com", "+1-555-0123", "123 Main St"));
        request.setVerificationTypes(List.of(VerificationType.ID_DOCUMENT, VerificationType.FACE_MATCH, VerificationType.ADDRESS, VerificationType.SANCTIONS));

        com.ekyc.model.KYCDecision decision = new com.ekyc.model.KYCDecision(
                KYCDecisionType.APPROVED,
                List.of(),
                java.time.Instant.now()
        );
        when(orchestrator.verify(any())).thenReturn(decision);

        mockMvc.perform(post("/api/v1/ekyc/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("APPROVED"))
                .andExpect(jsonPath("$.verification_results").isArray());
    }

    @Test
    void verify_returns400_whenValidationFails() throws Exception {
        VerificationRequest request = new VerificationRequest();
        request.setCustomerId("CUST-001");
        request.setCustomer(new Customer("CUST-001", "Jane Doe", "1990-05-15", "jane@example.com", "+1-555-0123", "123 Main St"));
        request.setVerificationTypes(List.of()); // empty - invalid

        mockMvc.perform(post("/api/v1/ekyc/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
