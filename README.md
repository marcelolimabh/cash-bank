# Kafka ATM Demo (Java 21 + Spring Boot)

This repository is a didactic project to demonstrate how to build an event-driven architecture using Kafka with Java 21 and Spring Boot.

## Goals
- Show a practical Kafka + Spring Boot setup with clear message contracts and an event-driven flow
- Demonstrate a lightweight CQRS approach (write path via commands, read path via projections)
- Be easy to explain in an article (Medium/LinkedIn) and easy to run locally

## Architecture Overview

### Modules (apps)
- `atm-api` (port `8081`)
  - Exposes REST endpoints to publish commands (create account / deposit / withdraw)
  - Exposes REST endpoints to query the read model (balance / statement)
- `transaction-processor`
  - Consumes commands from Kafka
  - Applies business rules (e.g., insufficient funds)
  - Emits domain events into Kafka
  - Stores the write-side account state in PostgreSQL (table `accounts`)
- `projection-service`
  - Consumes events from Kafka
  - Updates read-side projections in PostgreSQL (`balance_projection`, `statement_projection`)
- `common`
  - Shared message contracts and utilities (Java 21 records, sealed interfaces, envelope metadata)

### Kafka Topics
- Commands: `atm.commands.v1`
- Events: `atm.events.v1`
- Dead Letter Topics (DLT):
  - `atm.commands.v1.dlt`
  - `atm.events.v1.dlt`

### Ordering Strategy

All commands/events use `key = accountId`. This ensures:
- Kafka keeps message order per account (within the same partition)
- The processor and projector can safely update account-related state sequentially

## Message Contracts

### Envelope + metadata

All commands and events are wrapped in a `MessageEnvelope` that contains `MessageMetadata`.

Metadata fields:
- `messageId`: unique id for the message (also used for idempotency)
- `correlationId`: traces a full business flow across services (REST → Kafka → Kafka → DB)
- `causationId`: points to the message that caused the current message (command → event)
- `occurredAt`: timestamp
- `schemaVersion`: version of the message contract

Example (simplified):

```json
{
  "metadata": {
    "messageId": "b1f2c4a4-3a6d-4f90-a6d8-2e2b5d35fefb",
    "correlationId": "11111111-1111-1111-1111-111111111111",
    "causationId": null,
    "occurredAt": "2026-05-03T00:00:00Z",
    "schemaVersion": 1
  },
  "payload": {
    "type": "DEPOSIT",
    "accountId": "7e0cb7b0-7b0f-4a7a-a2d7-f6a7bcb2f2a3",
    "money": {
      "amount": 50.00,
      "currency": "BRL"
    }
  }
}
```

### Commands vs Events
- Commands are instructions ("do something"): published by `atm-api`, consumed by `transaction-processor`
- Events are immutable facts ("something happened"): published by `transaction-processor`, consumed by `projection-service`

## Quick Start (Infrastructure)

### Prerequisites
- Java 21
- Maven 3.9+
- Docker + Docker Compose

### Start Kafka and PostgreSQL

```bash
docker compose up -d
```

### Useful local ports
- Kafka: `localhost:9092`
- Kafka UI: `http://localhost:8080`
- PostgreSQL: `localhost:5432` (database: `atm`, user: `atm`, password: `atm`)

## Running the Applications

The project is split into multiple Spring Boot applications:
- `atm-api`: REST API that publishes commands and exposes query endpoints
- `transaction-processor`: Kafka consumer that applies business rules and emits domain events
- `projection-service`: Kafka consumer that updates read-model projections (balance/statement)

Recommended startup order:
1) `docker compose up -d`
2) `transaction-processor`
3) `projection-service`
4) `atm-api`

Run each app from the repository root:

```bash
mvn -pl transaction-processor spring-boot:run
mvn -pl projection-service spring-boot:run
mvn -pl atm-api spring-boot:run
```

## Tests

### Unit tests (default)

```bash
mvn test
```

### Integration tests (Docker required)

Integration tests use Testcontainers (Kafka + PostgreSQL) and are disabled by default.

```bash
mvn test -DrunITs=true
```

## End-to-End Example

### 1) Create an account (async command)

```bash
curl -X POST "http://localhost:8081/api/v1/accounts" \
  -H "Content-Type: application/json" \
  -H "X-Correlation-Id: 11111111-1111-1111-1111-111111111111" \
  -d '{"initialDeposit":{"amount":100.00,"currency":"BRL"}}'
```

### 2) Deposit

```bash
curl -X POST "http://localhost:8081/api/v1/accounts/<accountId>/deposit" \
  -H "Content-Type: application/json" \
  -d '{"amount":50.00,"currency":"BRL"}'
```

### 3) Withdraw

```bash
curl -X POST "http://localhost:8081/api/v1/accounts/<accountId>/withdraw" \
  -H "Content-Type: application/json" \
  -d '{"amount":20.00,"currency":"BRL"}'
```

### 4) Query balance and statement (read model)

```bash
curl "http://localhost:8081/api/v1/accounts/<accountId>/balance"
curl "http://localhost:8081/api/v1/accounts/<accountId>/statement"
```

## Reliability Notes (At-least-once + Idempotency)

Kafka consumers are configured to retry a few times on errors, and then route the message to a Dead Letter Topic.

Because Kafka delivery is at-least-once, messages can be re-delivered. This demo makes consumers idempotent:
- `processed_messages` stores `(service, message_id)` so the same message is not applied twice
- `statement_projection` also has a `unique(message_id)` constraint to protect the read model

## Database Tables (PostgreSQL)

Created by Flyway migration in the shared `common` module:
- `accounts`: write-side state owned by `transaction-processor`
- `balance_projection`: read-side state owned by `projection-service`
- `statement_projection`: read-side transaction list owned by `projection-service`
- `processed_messages`: idempotency table (shared, partitioned by `service` column)

## Postman

Import this collection in Postman:
- `postman/kafka-atm-demo.postman_collection.json`

The collection uses variables:
- `baseUrl` (default `http://localhost:8081`)
- `accountId` (automatically set after “Create Account”)

## Java 21 Highlights in this Demo
- Java 21 records for DTOs and message contracts (`Money`, `MessageEnvelope`, commands, events)
- Pattern matching `switch` for clean command/event handling
- Asynchronous Kafka publication using `CompletableFuture` (Spring Kafka)
- Virtual threads enabled for the `atm-api` web layer (Spring Boot property)
