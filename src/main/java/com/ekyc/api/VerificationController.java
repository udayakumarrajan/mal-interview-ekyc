package com.ekyc.api;

import com.ekyc.model.KYCDecision;
import com.ekyc.model.VerificationRequest;
import com.ekyc.orchestrator.VerificationOrchestrator;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ekyc")
public class VerificationController {

    private final VerificationOrchestrator orchestrator;

    public VerificationController(VerificationOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/verify")
    public ResponseEntity<KYCDecision> verify(@Valid @RequestBody VerificationRequest request) {
        KYCDecision decision = orchestrator.verify(request);
        return ResponseEntity.ok(decision);
    }
}
