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
curl -H "Authorization: Bearer $TOKEN" -X POST http://localhost:8080/api/warranties -H 'Content-Type: application/json' -d '{"productName":"Laptop","serialNumber":"DEMO-001","purchaseDate":"2026-01-01","warrantyMonths":24}'
```
Use returned ID in claim endpoint with `{"description":"Screen issue"}`. Resolve claim using its ID and `{"status":"APPROVED"}`.

Expiry is purchase date plus warranty months; expiry day is inclusive. The next 30 days are expiring soon. Expired warranties cannot receive new claims. Serial numbers are unique.

## Tests and limitations
`mvn verify` runs status boundary and H2-backed API integration tests. See GitHub Actions for actual results. MySQL and Docker runtime are not verified. This local demo lacks customer ownership checks, pagination, migration scripts and production deployment; do not expose it publicly as a running service. AWS Secrets Manager configuration is available; microservices are a future extension.

## AI-powered warranty assistant (Spring AI + OpenAI)

The optional AI profile uses Spring AI 1.1.0 ChatClient with OpenAI. The default profile does not require cloud credentials or make model calls. Login is disabled unless password hashes are supplied. The AI features use a small fictional policy corpus and lexical top-3 retrieval (RAG); no embeddings or vector database are used.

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

This is a local portfolio demo with role-based authentication and in-memory request limits, but no production privacy review. Do not deploy it to a public server as-is.


## Security and secrets

The API now requires a signed HS256 bearer JWT (15-minute lifetime). USER can register and view demo warranties, submit claims and ask AI questions. ADMIN can additionally list/resolve claims, view dashboard and analyze claims with AI. Swagger is public; API data is not. Login is disabled unless BCrypt hashes are configured. No default account password is shipped.

### Local setup

Set JWT_SECRET to a base64 encoding of at least 32 random bytes (for example, generate locally with openssl rand -base64 32). Generate distinct BCrypt password hashes locally using a trusted tool, for example htpasswd -nBC 12 user and htpasswd -nBC 12 admin, retaining only the hash after the username and colon. Supply USER_PASSWORD_HASH and ADMIN_PASSWORD_HASH through environment variables; never commit them. Use the security profile to require configuration. Without the security profile a random ephemeral signing key is generated if none is configured; restarting invalidates old tokens.

POST /api/auth/token accepts JSON username and password (user or admin). Use the returned accessToken in Authorization: Bearer TOKEN for all API calls. Use a REST client with private variables; do not paste passwords or tokens into shared logs. For AI, use profiles security,ai and also supply OPENAI_API_KEY. For MySQL use security,mysql,ai and database credentials. Docker compose must receive the same environment variables if authentication is needed; default compose does not inject them.

### AWS Secrets Manager

Create a secret in your AWS account with JSON keys JWT_SECRET, USER_PASSWORD_HASH, ADMIN_PASSWORD_HASH, OPENAI_API_KEY, DB_USER and DB_PASSWORD (only include keys required by your chosen profiles). Set AWS_SECRET_NAME to the secret name or ARN and AWS_REGION to its region. Activate aws,security,ai,mysql as needed; AWS profile imports the secret using Spring Cloud AWS Config Data. Set DB_URL separately. Use the AWS default credential chain, preferably an ECS task role or EC2 instance role, not hardcoded AWS keys. Restrict secretsmanager:GetSecretValue to the exact secret ARN and kms:Decrypt to the applicable customer-managed key if used. Rotation requires restarting the app to reload values; JWT rotation invalidates existing tokens. AWS resources are not provisioned by this repository.

### CI and scanning

Normal CI uses synthetic data and mocks; no cloud secrets are needed. A separate manually dispatched live-ai workflow reads repository secret OPENAI_API_KEY on main and sends a small synthetic direct API request. Configure it under Settings > Secrets and variables > Actions > New repository secret. This can incur charges; it checks provider connectivity, not the full application. The Gitleaks workflow scans git history with redacted output. GitHub native secret scanning and push protection are separate repository settings; enable them where available. Rotate any exposed credentials immediately. Never print secrets or enable verbose HTTP authorization logging.

### Rate limits and security boundaries

AI requests are limited by default to 10 per authenticated subject per 60 seconds and 30 globally per 60 seconds, returning HTTP 429 on exhaustion. Login attempts are limited per remote IP. These are bounded in-memory fixed-window counters, reset on restart and not shared across instances. For deployment use distributed limits and an authenticated edge gateway. The demo uses two configured accounts and a shared dataset; it does not enforce per-customer ownership, account lifecycle, token revocation or distributed quotas. Use HTTPS and a managed identity provider before production deployment.

Security tests exercise token issuance, invalid credentials, missing/invalid JWT, role denial and rate limits. Run mvn clean verify without cloud profiles. Actual build results are in GitHub Actions.
