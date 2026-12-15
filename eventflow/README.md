# EventFlow — Event Sourcing & Order Management System

A Spring Boot backend demonstrating event sourcing with immutable domain events, event replay, an order aggregate, a query-side read model, snapshots, PostgreSQL persistence, REST APIs and automated domain tests.

## Technology
- Java 21 or newer (Java 23 is also suitable)
- Spring Boot 3.4.5
- Maven
- PostgreSQL 16
- Spring Data JPA, Flyway, Bean Validation
- JUnit 5

## Architecture
1. The REST controller receives a command.
2. `OrderApplicationService` loads the aggregate's event history.
3. `OrderAggregate` validates the requested transition and applies a new immutable event.
4. `EventStoreService` appends the event to `event_store`.
5. The same database transaction updates `order_read_model`.
6. Queries can rebuild state by replaying the event stream.
7. Snapshots can be saved as checkpoints (the current replay path still replays the full stream; snapshot-assisted replay is a follow-up improvement).

The event store is append-only through the application API. Do not edit or delete historical event rows manually.

## Run locally

Requirements: JDK 21+, Maven 3.9+, Docker Desktop.

1. Start PostgreSQL:
   ```bash
   docker compose up -d postgres
   ```
2. Build and test:
   ```bash
   mvn clean test
   ```
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Health:
   `http://localhost:8080/actuator/health`

Default local database settings are in `src/main/resources/application.yml`. Override them with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables when needed.

## API examples

Create an order:
```http
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "customerId": "CUS101",
  "productName": "Laptop",
  "quantity": 1,
  "totalAmount": 55000.00
}
```

Use the returned `orderId` in the following requests.

Complete payment:
```http
POST /api/orders/{orderId}/pay
Content-Type: application/json

{ "transactionId": "TXN-1001", "amount": 55000.00 }
```

Ship:
```http
POST /api/orders/{orderId}/ship
Content-Type: application/json

{ "trackingNumber": "TRACK-9001" }
```

Cancel (only before shipment):
```http
POST /api/orders/{orderId}/cancel
Content-Type: application/json

{ "reason": "Customer requested cancellation" }
```

Read current order:
`GET /api/orders/{orderId}`

Read immutable event history:
`GET /api/orders/{orderId}/events`

Rebuild state by replaying events:
`GET /api/orders/{orderId}/replay`

Create snapshot:
`POST /api/orders/{orderId}/snapshots`

Get latest snapshot:
`GET /api/orders/{orderId}/snapshots/latest`

Order counts by status:
`GET /api/analytics/orders/by-status`

## Important design notes and limitations

This is a complete runnable learning project for the core event-sourcing workflow, not a claim of production readiness.

- Event append and read-model update happen in one PostgreSQL transaction.
- Event rows have unique event IDs and unique `(aggregate_id, aggregate_version)` constraints.
- The aggregate validates legal order transitions and sequence numbers.
- The current `replay` endpoint rebuilds from the full event stream. Snapshot-assisted replay is a worthwhile next enhancement.
- The current API does not yet implement distributed Kafka publishing, an outbox, authentication/authorization, payment-provider integration, or robust cross-instance command concurrency. Add an outbox and concurrency strategy before using this design in a distributed production system.
- `EventStoreService.append` treats a repeated event ID as a no-op; command-level idempotency keys should be added for safe client retries.
- The event schema version is stored separately from aggregate version to support future event upcasting.

## Suggested next enhancements
1. Snapshot-assisted replay and snapshot scheduling.
2. Pessimistic aggregate locking or another concurrency strategy.
3. Command idempotency keys.
4. Transactional outbox + Kafka consumers and dead-letter handling.
5. Event schema upcasters and integration tests using Testcontainers.
6. Spring Security, Docker Compose app profile, CI workflow and API documentation.
