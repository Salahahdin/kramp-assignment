# Product Information Aggregator

## Overview
App to aggregate product information from multiple upstream services (Catalog, Pricing, Availability, Customer) and provide a unified response for frontend display. The app handles required vs optional sources, simulates latency and failures, and returns appropriate responses based on aggregation rules.

- Input:
  - `productId`
  - `market` (e.g. `pl-PL`, `de-DE`)
  - optional `customerId`
- Output:
  - Aggregated product response for frontend display.

---

## Tech Stack

- Java 17
- Spring Boot
- Maven
- JUnit + MockMvc

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.9+

### Start application
```bash
mvn spring-boot:run
```

### Run tests
```bash
mvn test
```

---

## API

### Endpoint
`GET /api/v1/products/{productId}?market=pl-PL&customerId=C-77`

### Example request
```bash
curl "http://localhost:8080/api/v1/products/P-100?market=pl-PL&customerId=C-77"
```

### Example response (shape)
```json
{
  "productId": "P-100",
  "market": "pl-PL",
  "catalog": {
    "name": "...",
    "description": "...",
    "language": "pl-PL"
  },
  "price": {
    "available": true,
    "currency": "PLN",
    "finalPrice": "108.00"
  },
  "availability": {
    "known": true,
    "stockLevel": 32
  },
  "customer": {
    "customerId": "C-77",
    "personalized": true,
    "segment": "dealer"
  },
  "warnings": []
}
```

---

## Aggregation Rules

- `Catalog` is required. If it fails, the whole request fails.
- `Pricing` is optional. If it fails, return product with price unavailable.
- `Availability` is optional. If it fails, return product with unknown stock.
- `Customer` is optional. If missing/failing, return non-personalized response.

---

## Mocked Upstream Services
- Artificial latency per service, aligned with assignment requirements:
  - Catalog: `50ms`, reliability `99.9%`
  - Pricing: `80ms`, reliability `99.5%`
  - Availability: `100ms`, reliability `98%`
  - Customer: `60ms`, reliability `99%`
- Reliability-based occasional failures are simulated in `MockBehaviour`.
- Values are configurable in `application.yml` under `aggregator.mocks.*`.

---

## Design Decisions
- Why this class structure: to separate concerns (controller, service, client, model).
- Why required vs optional source handling: to provide a best-effort response while ensuring critical data is present.
- Why parallel calls / async approach: to minimize overall latency by not waiting for each call sequentially.
- Why warnings are included in response: to inform frontend of degraded data quality without failing the entire request.

---

## Error Handling

- Input validation strategy: validate `productId` and `market` format upfront, return `400 Bad Request` for invalid inputs.
- Partial failure handling strategy: if optional sources fail, include warnings in the response but still return `200 OK` with degraded data. If required source (`Catalog`) fails, return `503 Service Unavailable`.
- Required service failure strategy: if `Catalog` fails, return `503 Service Unavailable` with an error message indicating the critical failure.
- HTTP status codes and why: 
  - `200 OK` for successful aggregation (even with warnings).
  - `400 Bad Request` for invalid input parameters.
  - `503 Service Unavailable` for critical upstream failures (e.g. `Catalog`).

---

## Testing

Current coverage:
- Happy path with `customerId`
- Request without `customerId`
- Invalid `market` format

Planned additions:
- `Catalog` failure -> `503`
- Optional upstream failures + warning assertions
- Timeout scenarios

---

## Trade-offs and Limitations

What is intentionally simplified:
- Upstream simulation model
- Observability level
- Resilience patterns (retry/circuit breaker)

---

## What I would add with more time

1. More realistic failure/latency simulation.
2. Better observability (metrics, tracing, structured logs).
3. Broader integration tests for failure scenarios.

---

## Design Question

### Option A - Related Products (200ms latency, 90% reliability)
Q: The Assortment team wants to add a 'Related Products' service (200ms latency,
90% reliability). How would your design accommodate this? Should it be required or
optional?

A: I would add it as an optional upstream source (like Pricing/Availability). It would be called in parallel with the other sources, and if it fails, I would include a warning in the response but still return the aggregated product information. The rationale is that related products are a nice-to-have for frontend display, but not critical for the main product information. This way we can provide a best-effort response while still informing the frontend of degraded data quality. If latency and reliability improve over time, this source could be reconsidered as required.


---
