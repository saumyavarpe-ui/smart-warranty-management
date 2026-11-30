# Smart Warranty Management

Independent Java backend portfolio demo, generated with AI assistance for study and customization. No employer code or customer data.

[![Java CI](https://github.com/saumyavarpe-ui/smart-warranty-management/actions/workflows/ci.yml/badge.svg)](https://github.com/saumyavarpe-ui/smart-warranty-management/actions/workflows/ci.yml)

## Architecture
Controller → Service → Spring Data JPA → H2 or MySQL. A layered monolith, not distributed microservices.

## Run locally
Requires Java 17+ and Maven 3.9+. Run `mvn clean verify` then `mvn spring-boot:run`. H2 is in-memory; data resets on restart. Open http://localhost:8080/swagger-ui/index.html.

For persistent MySQL, copy `.env.example` to `.env`, replace both passwords, then run `docker compose up --build`. Stop with `docker compose down`.

## API
| Method | Path | Purpose |
|---|---|---|
| POST | /api/warranties | Register product |
| GET | /api/warranties | List warranties |
| GET | /api/warranties/{id} | View status |
| POST | /api/warranties/{id}/claims | Raise claim |
| GET | /api/claims | List claims |
| PATCH | /api/claims/{id} | Approve or reject open claim |
| GET | /api/dashboard | Status counts |

Example registration (replace date with a recent past date):
```bash
curl -X POST http://localhost:8080/api/warranties -H 'Content-Type: application/json' -d '{"productName":"Laptop","serialNumber":"DEMO-001","purchaseDate":"2026-01-01","warrantyMonths":24}'
```
Use returned ID in claim endpoint with `{"description":"Screen issue"}`. Resolve claim using its ID and `{"status":"APPROVED"}`.

Expiry is purchase date plus warranty months; expiry day is inclusive. The next 30 days are expiring soon. Expired warranties cannot receive new claims. Serial numbers are unique.

## Tests and limitations
`mvn verify` runs status boundary and H2-backed API integration tests. See GitHub Actions for actual results. MySQL and Docker runtime are not verified. This local demo has no authentication, authorization, pagination, migration scripts or production deployment; do not expose it publicly as a running service. AWS and microservices are possible future extensions, not implemented features.

## AI-powered warranty assistant (Spring AI + OpenAI)

The optional AI profile uses Spring AI 1.1.0 ChatClient with OpenAI. The default profile does not require credentials or make model calls. The AI features use a small fictional policy corpus and lexical top-3 retrieval (RAG); no embeddings or vector database are used.

### Enable locally
Java 17+, Maven and an OpenAI API key with API billing enabled are required. Do not commit the key.

```bash
read -rs OPENAI_API_KEY
export OPENAI_API_KEY
export SPRING_PROFILES_ACTIVE=ai
mvn spring-boot:run
```

Enter your key when the shell waits for input. Use `OPENAI_MODEL` to override the default `gpt-4o-mini`. For the normal non-AI application, unset the active profile. For MySQL plus AI, set `SPRING_PROFILES_ACTIVE=mysql,ai` and configure database environment variables.

### AI endpoints

| Method | Path | JSON request |
|---|---|---|
| POST | /api/ai/chat | `{"warrantyId":1,"question":"Is liquid damage covered?"}` |
| POST | /api/ai/analyze-claim | `{"warrantyId":1,"description":"Laptop has liquid damage"}` |
| POST | /api/ai/ask-policy | `{"question":"What documents are required for claims?"}` |

Register a sample product first for endpoints using warrantyId. Replace 1 with the returned ID. The response contains generated answer text, retrieved policy passages with IDs, and backend warranty status where applicable. Retrieved passages are context, not independently verified model citations.

```bash
curl -X POST http://localhost:8080/api/ai/ask-policy \
  -H 'Content-Type: application/json' \
  -d '{"question":"Is liquid damage covered?"}'
```

### AI architecture
```mermaid
flowchart TD
  A[Swagger or REST client] --> B[Warranty AI Controller]
  B --> C[Warranty AI Service]
  C --> D[Warranty Service and database]
  C --> E[Lexical policy retriever]
  C --> F[Spring AI ChatClient]
  F --> G[OpenAI API]
```

The application retrieves policy passages and calculates warranty status locally before calling the model. No serial number or customer record is sent automatically. User-supplied questions and issue descriptions are transmitted to OpenAI; use synthetic data only. The model has no access to claim approval tools. Prompt instructions are not a guarantee against hallucination or prompt injection. Claim decisions remain separate and must be reviewed by humans.

### Tests
Run `mvn clean verify` without the AI profile or API key. Mockito tests cover retrieval, grounding, no-match handling and provider failures; MockMvc tests cover input validation and disabled AI behavior. These do not establish live OpenAI connectivity. For a live smoke test, enable the AI profile and try the curl command above. API calls may incur charges.

This is a local portfolio demo: there is no authentication, authorization, request rate limiting or production privacy review. Do not deploy it to a public server as-is.
