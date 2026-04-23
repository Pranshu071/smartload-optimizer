# SmartLoad Optimization API

Stateless REST microservice that finds the most profitable combination of shipment orders a truck can legally carry — respecting weight, volume, hazmat, and route constraints.

## How to run

```bash
git clone <your-repo>
cd smartload-optimizer
docker compose up --build
```

Service will be available at `http://localhost:8080`

---

## Health check

```bash
curl http://localhost:8080/actuator/health
```

---

## Example request

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d @sample-request.json
```

Expected response:

```json
{
  "truck_id": "truck-123",
  "selected_order_ids": ["ord-001", "ord-002"],
  "total_payout_cents": 430000,
  "total_weight_lbs": 30000,
  "total_volume_cuft": 2100,
  "utilization_weight_percent": 68.18,
  "utilization_volume_percent": 70.0
}
```

---

## Algorithm

The core problem is a **2D 0/1 Knapsack** (weight + volume as two dimensions). With at most 22 orders, bitmask enumeration over all 2^22 ≈ 4M subsets runs comfortably under 800ms.

**Flow:**

1. Validate order dates (pickup ≤ delivery)
2. Group orders by lane (origin → destination) — orders on different lanes cannot share a truck
3. Within each lane, split hazmat and non-hazmat — they cannot be mixed
4. Run bitmask DP on each group independently
5. Return the globally best result across all lane groups

---

## Constraints & error codes

| Scenario | HTTP Status |
|---|---|
| Valid request | 200 |
| Missing/invalid fields | 400 |
| Malformed JSON | 400 |
| More than 22 orders | 413 |
| Unexpected server error | 500 |

---

## Tech stack

- Java 21
- Spring Boot 3.5
- Gradle (multi-stage Docker build)
- No database — fully stateless, in-memory only

---

## Running tests locally

```bash
./gradlew test
```

## Building the JAR locally (without Docker)

```bash
./gradlew bootJar
java -jar build/libs/smartload-optimizer.jar
```
