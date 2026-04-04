
# 📘 Transactions Microservice – Deployment & Architecture Guide

Microservicio encargado de gestionar transacciones financieras (FX y Transferencias), integrado con:

- ✅ PostgreSQL
- ✅ Kafka + Schema Registry (Avro)
- ✅ Zookeeper
- ✅ AKHQ (UI para Kafka)
- ✅ API externa de tipo de cambio
- ✅ Arquitectura Hexagonal (Domain / Application / Infrastructure)

---

# 🧩 Arquitectura Hexagonal

El diseño sigue el patrón **Hexagonal (Ports & Adapters)**, lo que permite:

- Aislar la lógica del dominio
- Intercambiar infraestructura sin afectar el dominio
- Separar Application Services, API, Domain y Adapters
----
# 🚀 1. Requisitos

- Docker 20+
- Docker Compose 3.9+
- Java 17+
- Maven 3.8+
- Puertos:
    - 8086 → Microservicio
    - 5432 → PostgreSQL
    - 9092 → Kafka
    - 8081 → Schema Registry
    - 8089 → AKHQ

---

# 🏗️ 2. Infraestructura (docker-compose)

Ejecutar:

```bash
docker-compose up -d
```

Ver contenedores:

```bash
docker ps
```

Servicios incluidos:

| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| Postgres | 5432 | Base de datos |
| Zookeeper | 2181 | Coordina Kafka |
| Kafka | 9092 / 29092 | Broker de eventos |
| Schema Registry | 8081 | Maneja schemas Avro |
| AKHQ | 8089 | UI para Kafka |

---

# ⚙️ 3. Configuración del Microservicio (`application.yml`)

### ✅ HTTP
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

```
value.serializer: io.confluent.kafka.serializers.KafkaAvroSerializer
schema.registry.url: http://localhost:8081
```

### ✅ Kafka – Incoming (Consumer)

```
transactions-in:
  value.deserializer: io.confluent.kafka.serializers.KafkaAvroDeserializer
```

### ✅ Exchange Rate REST Client

```
rest-client.exchange-rate-api.url = https://free.e-api.net.pe
```

---

# ▶️ 4. Ejecutar el Microservicio

### ✅ Modo desarrollo
```bash
./mvnw quarkus:dev
```

Disponible en:
```
http://localhost:8086
```

### ✅ Producción
```bash
./mvnw clean package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

---

# 📡 5. Endpoints (OpenAPI)

Swagger UI disponible en:
```
http://localhost:8086/q/swagger-ui
```

## ✅ POST /transactions/fx

```json
{
  "sourceAccountId": "12345",
  "operation": "BUY",
  "sourceCurrency": "USD",
  "targetCurrency": "PEN",
  "sourceAmount": 100
}
```

## ✅ POST /transactions/transfers

```json
{
  "sourceAccountId": "A001",
  "destinationAccountId": "A002",
  "amount": 500,
  "currency": "USD"
}
```

## ✅ GET /transactions

```
/transactions?sourceAccountId=A001&type=FX_SELL&currency=PEN&createdAt=2026-04-04
```

## ✅ GET /transactions/{id}

Devuelve el detalle.

---

# 🔎 6. AKHQ – Navegación Kafka UI

Ingresar a:
```
http://localhost:8089
```

Puedes ver:
- Topics
- Mensajes Avro
- Schemas
- Consumer Groups

---

# 🛠️ 7. Troubleshooting

### ❌ Kafka no arranca
```bash
docker logs kafka
```

### ❌ Postgres rechaza conexión
```bash
docker-compose down -v
docker-compose up -d
```

### ❌ Avro error
Verificar:
- Schema Registry en `http://localhost:8081`

---

# 📴 8. Apagar Infraestructura

```bash
docker-compose down
```

Para borrar volúmenes:
```bash
docker-compose down -v
```

---

