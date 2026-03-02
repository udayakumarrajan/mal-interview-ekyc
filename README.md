# eKYC Verification Service

A Spring Boot application that orchestrates identity verification across four external microservices: document verification, biometric (face match), address verification, and sanctions screening. Built with TDD, retry with exponential backoff, and parallel service calls.

## Prerequisites

- **Java 17+**
- **Maven 3.6+**

## Build & Run

```bash
# Build
mvn clean install

# Run tests
mvn test

# Run the application
mvn spring-boot:run
```

The API is available at `http://localhost:8080` (default).

## API

### POST /api/v1/ekyc/verify

Submits a verification request and returns the KYC decision.

**Request body** (extended `VerificationRequest` with nested `Customer` and service-specific fields):

```json
{
  "request_id": "REQ-12345",
  "customer_id": "CUST-001",
  "verification_types": ["ID_DOCUMENT", "FACE_MATCH", "ADDRESS", "SANCTIONS"],
  "customer": {
    "customer_id": "CUST-001",
    "full_name": "Jane Doe",
    "date_of_birth": "1990-05-15",
    "email": "jane.doe@example.com",
    "phone": "+1-555-0123",
    "address": "123 Main St, Springfield, IL 62701"
  },
  "document_image_url": "https://example.com/doc.png",
  "document_number": "P12345678",
  "expiry_date": "2027-12-31",
  "document_type": "PASSPORT",
  "selfie_url": "https://example.com/selfie.png",
  "id_photo_url": "https://example.com/id.png",
  "proof_url": "https://example.com/proof.png",
  "proof_type": "UTILITY_BILL",
  "proof_date": "2025-12-15",
  "nationality": "US"
}
```

**Response** (`KYCDecision`):

```json
{
  "decision": "APPROVED",
  "verification_results": [
    {
      "verification_type": "ID_DOCUMENT",
      "status": "PASS",
      "confidence": 95,
      "reasons": [],
      "timestamp": "2026-01-08T10:30:05Z"
    }
  ],
  "timestamp": "2026-01-08T10:30:10Z"
}
```

**Decision values:** `APPROVED` | `REJECTED` | `MANUAL_REVIEW`

## External Services

The orchestrator calls these endpoints (base URLs configurable via `application.yml` or environment variables):

| Service              | Path                     | Timeout |
|----------------------|--------------------------|---------|
| Document Verification| `/api/v1/verify-document` | 5s      |
| Biometric (Face Match)| `/api/v1/face-match`    | 8s      |
| Address Verification | `/api/v1/verify-address` | 5s      |
| Sanctions Screening  | `/api/v1/check-sanctions`| 3s      |

## Configuration

Override in `application.yml` or via environment variables:

- `DOCUMENT_VERIFICATION_URL` – document service base URL  
- `BIOMETRIC_SERVICE_URL` – biometric service base URL  
- `ADDRESS_VERIFICATION_URL` – address service base URL  
- `SANCTIONS_SERVICE_URL` – sanctions service base URL  

Retry: max 3 attempts, exponential backoff (1s, 2s, 4s) on 5xx and timeouts; no retry on 4xx.

## Project Structure

```
src/main/java/com/ekyc/
  api/           VerificationController
  client/        Document, Biometric, Address, Sanctions clients + DTOs
  config/        RestClient, EkycServiceProperties, Executor
  engine/        DecisionEngine, DecisionEngineImpl
  exception/     ServiceException, RateLimitException, ValidationException, GlobalExceptionHandler
  model/         Customer, VerificationRequest, VerificationResult, KYCDecision, enums
  orchestrator/  VerificationOrchestrator (parallel execution)
src/test/java/   Unit and integration tests (JUnit 5, Mockito, WireMock)
```

## License

MIT
