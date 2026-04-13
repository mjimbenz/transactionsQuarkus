# 📘 Transactions Microservice – Architecture & Deployment Guide

This microservice manages financial transactions (FX and Transfers).  
It integrates with:

- ✅ PostgreSQL
- ✅ Apache Kafka
- ✅ Confluent Schema Registry (Avro)
- ✅ Zookeeper
- ✅ AKHQ (Kafka UI)
- ✅ External Exchange‑Rate REST API
- ✅ Hexagonal Architecture (Ports & Adapters)
- ✅ Virtual Threads (Project Loom) for high‑concurrency Kafka consumers

---

# 🧩 Hexagonal Architecture Overview

The service follows **Hexagonal Architecture (Ports & Adapters)**, ensuring:

- Isolation of domain logic
- Replaceable infrastructure components
- Independent domain, application, and infrastructure layers
- Maintainability and testability

---

# 🚀 1. Requirements

| Component | Version |
|----------|---------|
| Docker | 20+ |
| Docker Compose | 3.9+ |
| Java | 17+ |
| Maven | 3.8+ |

**Ports used:**

| Service | Port |
|---------|-------|
| Microservice | `8086` |
| PostgreSQL | `5432` |
| Kafka Broker | `9092` |
| Schema Registry | `8081` |
| AKHQ | `8089` |

---

# 🏗️ 2. Infrastructure (docker-compose)

Start infrastructure:

```bash
docker-compose up -d
```

Check running services:

```bash
docker ps
```

### ✅ Provided Services

| Service | Port | Description |
|---------|------|-------------|
| PostgreSQL | 5432 | Transaction database |
| Zookeeper | 2181 | Kafka coordination |
| Kafka Broker | 9092 / 29092 | Event streaming |
| Schema Registry | 8081 | Avro schema store |
| AKHQ | 8089 | Kafka UI |

---

# ⚙️ 3. Microservice Configuration (`application.yml`)

### ✅ HTTP Server

```
quarkus.http.port = 8086
```

### ✅ PostgreSQL

```
jdbc:postgresql://localhost:5432/transactions_db
```

### ✅ Kafka – Outgoing (Producers)

Topics:

- `transactions-created`
- `transactions-canceled`

Config:

```
value.serializer=io.confluent.kafka.serializers.KafkaAvroSerializer
schema.registry.url=http://localhost:8081
```

### ✅ Kafka – Incoming (Consumer)

```
value.deserializer=io.confluent.kafka.serializers.KafkaAvroDeserializer
enable.auto.commit=false
```

### ✅ Exchange‑Rate REST Client

```
rest-client.exchange-rate-api.url = https://free.e-api.net.pe
```

---

# ▶️ 4. Running the Microservice

### ✅ Development Mode

```bash
mvn clean compile quarkus:dev "-Dquarkus.profile=local"
```

Available at:

```
http://localhost:8086
```

### ✅ Production Build

```bash
./mvnw clean package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

---

# 📡 5. API Endpoints (OpenAPI)

Swagger UI:

```
http://localhost:8086/q/swagger-ui
```

---

## ✅ Create FX Transaction
**POST /transactions/fx**

```json
{
  "sourceAccountId": "12345",
  "operation": "BUY",
  "sourceCurrency": "USD",
  "targetCurrency": "PEN",
  "sourceAmount": 100
}
```

---

## ✅ Create Transfer Transaction
**POST /transactions/transfers**

```json
{
  "sourceAccountId": "A001",
  "destinationAccountId": "A002",
  "amount": 500,
  "currency": "USD"
}
```

---

## ✅ List Transactions
**GET /transactions**

```
/transactions?sourceAccountId=A001&type=FX_SELL&currency=PEN&createdAt=2026-04-04
```

---

## ✅ Get Transaction by ID
**GET /transactions/{id}**

Returns full transaction details.

---

# 🔄 6. Kafka Event Flow

### ✅ Outgoing Events
| Event | Topic | Description |
|-------|--------|-------------|
| `TransactionCreatedEvent` | `transactions-created` | Emitted when a transaction is created |
| `TransactionCanceledEvent` | `transactions-canceled` | Emitted when cancellation is requested |

### ✅ Incoming Events (Consumer)
| Event | Topic | Description |
|-------|--------|-------------|
| `TransactionCanceledEvent` | `transactions-canceled` | Consumer processes cancellations |

---

# ☠️ 7. Dead Letter Queue (DLQ)

Failed cancellations are redirected to:

```
transactions-canceled-dlq
```

Contains:

- Original message
- Diagnostic headers
- Partition & offset
- Error timestamp

---

# 🔎 8. AKHQ – Kafka UI

Open:

```
http://localhost:8089
```

You can monitor:

- Topics
- Avro messages
- Schema Registry
- Consumer groups
- DLQ events

---

# 🛠️ 9. Troubleshooting

### ❌ Kafka does not start
```bash
docker logs kafka
```

### ❌ PostgreSQL rejects connection
```bash
docker-compose down -v
docker-compose up -d
```

### ❌ Avro errors
Check Schema Registry:

```
http://localhost:8081/subjects
```

Ensure schemas exist for:
- `transactions-created-value`
- `transactions-canceled-value`
- `transactions-canceled-dlq-value`

---

# 💤 10. Shutdown

Stop all containers:

```bash
docker-compose down
```

Remove volumes:

```bash
docker-compose down -v
```

---

# ✅ Summary

This microservice delivers a robust transactional workflow with:

- Kafka events
- Avro schemas
- DLQ strategy
- Project Loom virtual threads
- Clean hexagonal architecture

Designed for high performance, reliability, and maintainability.
