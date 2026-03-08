# Circuit Breaker — Hexagonal Architecture Demo

> **📖 Blog Post:** [The Insurance of Software Systems: Circuit Breaker](https://abidino.dev/blog/circuit-breaker)
>
> This repository is the companion project for the blog post above. Read the full article for the theory, diagrams, and deep-dive explanations. This README focuses on **running and testing the application**.

---

## What is this?

A Spring Boot application that demonstrates the **Circuit Breaker** pattern using **Resilience4j**, built with **Hexagonal Architecture (Ports & Adapters)**.

The app simulates an order flow where an external service call can randomly succeed or fail. The circuit breaker monitors these failures and protects the system by stopping requests when the failure rate is too high.

---

## Project Structure

```
circuit-breaker/
├── domain/                        # Pure Java — no framework dependencies
│   ├── model/                     # Order, OrderStatus
│   ├── port/input/                # CreateOrderUseCase
│   ├── port/output/               # SendOrderConnector, ResiliencePort
│   └── exception/                 # ExternalServiceException, OrderDomainException
│
├── application/                   # Use cases — depends only on domain
│   └── service/                   # CreateOrderService
│
├── infrastructure/
│   ├── infrastructure-web/        # REST controllers & external API adapter
│   │   ├── in/order/              # OrderController (inbound)
│   │   ├── in/mock/               # MockApiController (simulates external API)
│   │   └── out/                   # ExternalOrderAdapter (outbound)
│   │
│   └── infrastructure-resilience/ # Circuit breaker adapter (Resilience4j)
│       └── CircuitBreakerAdapter  # Implements ResiliencePort
│
└── container/                     # Spring Boot app — wires everything together
    ├── config/                    # BeanConfiguration, CircuitBreakerConfiguration
    └── resources/application.yaml # All configuration lives here
```

**Key principle:** The domain layer has zero knowledge of "Circuit Breaker." It only knows a `ResiliencePort` interface. The infrastructure layer decides that resilience means Resilience4j Circuit Breaker.

---

## How to Run

```bash
./mvnw clean package -DskipTests
java -jar container/target/container-0.0.1-SNAPSHOT.jar
```

The app starts on `http://localhost:8080`.

---

## How to Test

### Create an Order

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"productName": "Laptop", "quantity": 2}'
```

The external service call is **randomized** (50/50 success or fail). Run the command multiple times to see different outcomes.

### Possible Responses

**Success — External service responded OK:**
```json
// HTTP 201 Created
{
  "orderId": "...",
  "productName": "Laptop",
  "quantity": 2,
  "status": "SENT"
}
```

**Failure — External service returned 5xx (circuit breaker records this):**
```json
// HTTP 503 Service Unavailable
{
  "message": "External service returned server error: 500 INTERNAL_SERVER_ERROR"
}
```

**Circuit OPEN — Too many failures, circuit breaker is active:**
```json
// HTTP 400 Bad Request
{
  "message": "Service is currently unavailable due to high failure rate. Please try again later."
}
```

> Notice the difference: when the circuit is **CLOSED**, you get individual external service errors. When the circuit is **OPEN**, requests are **rejected instantly** without even calling the external service — this is the **Fail-Fast** strategy.

---

## Smart Error Detection

Not every error triggers the circuit breaker. Only external service errors count:

| Error Type | Example | Triggers Circuit Breaker? |
|:---|:---|:---|
| `HttpServerErrorException` (5xx) | External API returned 500 | ✅ Yes |
| `ResourceAccessException` | Timeout, connection refused | ✅ Yes |
| `HttpClientErrorException` (4xx) | Bad request (our fault) | ❌ No |
| Other `Exception` | Serialization error | ❌ No |

This is configured via `ExternalServiceException`. Only exceptions of this type are recorded by the circuit breaker. Client-side errors (4xx) and unexpected errors are thrown as-is and do **not** affect the circuit state.

---

## Circuit Breaker Configuration

All configuration is in [`container/src/main/resources/application.yaml`](container/src/main/resources/application.yaml):

| Parameter | Value | What it means |
|:---|:---|:---|
| Sliding Window Type | `TIME_BASED` | Monitors failures over a time window (seconds) |
| Sliding Window Size | `300` | Looks at the last 5 minutes of calls |
| Min. Number of Calls | `15` | Circuit won't trip until at least 15 calls are made |
| Failure Rate Threshold | `50%` | Circuit opens if 50%+ of calls fail |
| Slow Call Rate Threshold | `50%` | Circuit opens if 50%+ of calls are slow |
| Slow Call Duration | `2s` | A call taking longer than 2s is flagged as "slow" |
| Wait Duration (Open) | `60s` | Circuit stays OPEN for 60s before testing again |
| Half-Open Calls | `10` | Allows 10 test calls in HALF-OPEN state |
| Max Wait (Half-Open) | `0` | Stays in HALF-OPEN until traffic arrives |

### For faster testing

To see the circuit breaker trip quickly, you can lower the values in `application.yaml`:

```yaml
circuit-breaker:
  sliding-window-type: COUNT_BASED
  sliding-window-size: 10
  minimum-number-of-calls: 5
  failure-rate-threshold: 50
  wait-duration-in-open-state-seconds: 15
```

With these values, after **5 calls** if **50%+ fail**, the circuit opens. It re-tests after **15 seconds**.

---

## Actuator Endpoints

The app exposes Resilience4j actuator endpoints:

```bash
# List all circuit breakers and their state
curl http://localhost:8080/actuator/circuitbreakers

# View circuit breaker events (state transitions, errors, successes)
curl http://localhost:8080/actuator/circuitbreakerevents
```

---

## Tech Stack

- Java 25
- Spring Boot 4.0.3
- Resilience4j 2.3.0
- Hexagonal Architecture (Ports & Adapters)
- Maven (multi-module)

