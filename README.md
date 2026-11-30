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
`mvn verify` runs status boundary and H2-backed API integration tests. See GitHub Actions for actual results. MySQL and Docker runtime are not verified. This local demo has no authentication, authorization, pagination, migration scripts or production deployment; do not expose it publicly as a running service. AWS, AI and microservices are possible future extensions, not implemented features.
