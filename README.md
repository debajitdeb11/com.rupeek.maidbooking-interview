# Maid Booking Service

Backend service for onboarding maids, searching available maids, creating instant/scheduled/recurring bookings, processing idempotent per-occurrence payments, and handling cancellations with time-based refunds. Built with Java 21 and Spring Boot 4.2.

---

## How to Build and Run

**Prerequisites:** JDK 21 installed (`java -version` should report 21). The Maven Wrapper (`./mvnw`) is included.

```bash
# Run the application (starts on http://localhost:8080)
./mvnw spring-boot:run

# Run the test suite
./mvnw test
```

---

## Architecture

The codebase under `com.rupeek.maidbooking_interview` follows a layered, hexagonal-style package layout:

```text
com.rupeek.maidbooking_interview
├── api/              # REST controllers and HTTP exception mapping
├── application/      # Use-case services and per-maid locking (MaidLockManager)
├── domain/           # Pure business logic (framework-free)
│   ├── availability/ # AvailabilityService
│   ├── booking/      # Booking, BookingOccurrence, strategies, RecurrenceRule, BookingRepository
│   ├── cancellation/ # CancellationPolicy, TimeBasedCancellationPolicy, CancellationResult
│   ├── common/       # Money, TimeSlot, Location, ServiceType, Gender, domain exceptions
│   ├── maid/         # Maid, AvailabilityWindow, ServiceOffering, MaidRepository
│   ├── payment/      # Payment, PaymentGateway, handlers, registry, PaymentRepository
│   ├── pricing/      # PricingStrategy, FlatHourlyPricingStrategy, PeakHourlyPricingStrategy
│   └── search/       # MaidFilter specification implementations & SearchCriteria
├── dto/              # Request/response payloads and Jakarta validation annotations
└── infrastructure/   # Spring configuration (AppConfig), MockPaymentGateway, in-memory repositories
```

**Dependency rule:** `domain` has **zero Spring or DTO dependencies**. Domain classes are plain Java objects wired together via `@Bean` factory methods in `infrastructure/config/AppConfig`.

---

## Key Design Decisions

- **Unified occurrence model (`1..N` `BookingOccurrence`):** `InstantBooking` and `ScheduledBooking` create 1 occurrence, while `RecurringBooking` expands a `RecurrenceRule` into `1..N` occurrences. Payments, cancellations, and slot checks operate uniformly on occurrences.
- **Single source of truth for availability (`AvailabilityService`):** Both maid search (`AvailabilityFilter`) and booking creation (`BookingService`) call `AvailabilityService.isAvailable` / `isAvailableForAll`. A maid is free for a slot iff it falls within a working `AvailabilityWindow` and does not overlap any active (`CREATED` or `CONFIRMED`) occurrence.
- **Strategy + Registry patterns:**
  - `BookingStrategy` (`InstantBookingStrategy`, `ScheduledBookingStrategy`, `RecurringBookingStrategy`) registered in `BookingStrategyRegistry` by `BookingType`.
  - `PaymentMethodHandler` (`CardPaymentHandler`, `UpiPaymentHandler`, `WalletPaymentHandler`) registered in `PaymentMethodRegistry` by `PaymentMethodType`.
  - `PricingStrategy` (`FlatHourlyPricingStrategy`, `PeakHourlyPricingStrategy` decorator) and `CancellationPolicy` (`TimeBasedCancellationPolicy`) injected via interfaces.
- **Specification-style search (`MaidFilter`):** `MaidSearchService` filters maids through a list of `MaidFilter` beans, running only those where `isApplicable(criteria)` is true. `AppConfig` registers cheap attribute filters (`LocalityFilter`, `ServiceTypeFilter`, `RatingFilter`, `PriceRangeFilter`, `SkillFilter`, `GenderFilter`) before `AvailabilityFilter`.
- **Per-maid locking (`MaidLockManager`):** Uses a `ConcurrentHashMap<String, ReentrantLock>` keyed by `maidId` so availability checks + booking persistence, payment + occurrence confirmation, and cancellations execute atomically per maid without double-booking or payment/cancellation races.
- **Derived booking status (`Booking.refreshStatus()`):** `BookingStatus` (`PENDING_PAYMENT`, `CONFIRMED`, `PARTIALLY_CANCELLED`, `CANCELLED`, `COMPLETED`) is always derived from the statuses of its `BookingOccurrence`s rather than mutated directly.
- **Idempotent payments:** `PaymentService.pay` requires an `Idempotency-Key`. Repeated calls with the same key return the stored `Payment` instead of charging the gateway again (and reject key reuse for a different `occurrenceId`).
- **In-memory persistence behind interfaces:** `InMemoryMaidRepository`, `InMemoryBookingRepository`, and `InMemoryPaymentRepository` (`ConcurrentHashMap`-backed) implement domain repository interfaces (`MaidRepository`, `BookingRepository`, `PaymentRepository`).
- **Mock payment gateway (`MockPaymentGateway`):** Simulates charges and refunds with `MOCK-...` / `MOCK-REFUND-...` reference IDs. Any card charge whose `cardNumber` ends in `0000` is declined (`402 Payment Failed`).

---

## How to Extend

Because `AppConfig` auto-collects strategy, handler, and filter beans into registries/lists:

- **Add a booking type:** Add a value to `BookingType`, implement `BookingStrategy` (and a `Booking` / `CreateBookingRequest` subtype if needed), and register one `@Bean` in `infrastructure/config/AppConfig`.
- **Add a payment method:** Add a value to `PaymentMethodType`, implement `PaymentMethodHandler` (validation + charge request mapping), and register one `@Bean` in `infrastructure/config/AppConfig`.
- **Add a search filter:** Implement `MaidFilter` (`isApplicable` + `matches`) and register one `@Bean` in `infrastructure/config/AppConfig` in the desired evaluation order.

---

## API Examples

Error responses map to:
- `400` — validation failure or invalid input
- `402` — payment declined by gateway
- `404` — maid, booking, occurrence, or payment not found
- `409` — slot conflict or invalid state transition

### 1. Onboard a Maid (`POST /maids`)

```bash
curl -s -X POST http://localhost:8080/maids \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Anita Sharma",
    "gender": "FEMALE",
    "location": {
      "city": "Bengaluru",
      "locality": "Koramangala",
      "pincode": "560034"
    },
    "services": [
      { "type": "CLEANING", "hourlyRate": 300 },
      { "type": "COOKING", "hourlyRate": 450 }
    ],
    "availability": [
      { "day": "MONDAY", "from": "08:00", "to": "18:00" },
      { "day": "WEDNESDAY", "from": "08:00", "to": "18:00" },
      { "day": "FRIDAY", "from": "08:00", "to": "18:00" }
    ]
  }'
```

### 2. Get Maid by ID (`GET /maids/{id}`)

```bash
curl -s http://localhost:8080/maids/{id}
```

### 3. Search Maids (`GET /maids/search`)

Supported query parameters: `locality`, `service` (`CLEANING` | `COOKING` | `DISHWASHING`), `start`, `end` (ISO-8601 `LocalDateTime`), `minRating`, `maxPrice`, `gender` (`MALE` | `FEMALE` | `OTHER`), `skills` (comma-separated or repeated `ServiceType` values).

```bash
curl -s "http://localhost:8080/maids/search?locality=Koramangala&service=CLEANING&start=2026-12-21T10:00:00&end=2026-12-21T12:00:00&minRating=0&maxPrice=400&gender=FEMALE&skills=CLEANING,COOKING"
```

### 4. Create Booking (`POST /bookings`)

`durationMinutes` must be between `1` and `480`. The `type` discriminator selects `INSTANT`, `SCHEDULED`, or `RECURRING`.

**Instant booking:**
```bash
curl -s -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "type": "INSTANT",
    "customerId": "cust-1",
    "maidId": "{maidId}",
    "serviceType": "CLEANING",
    "durationMinutes": 120
  }'
```

**Scheduled booking:**
```bash
curl -s -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "type": "SCHEDULED",
    "customerId": "cust-1",
    "maidId": "{maidId}",
    "serviceType": "CLEANING",
    "durationMinutes": 120,
    "start": "2026-12-21T10:00:00"
  }'
```

**Recurring booking:**
```bash
curl -s -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "type": "RECURRING",
    "customerId": "cust-1",
    "maidId": "{maidId}",
    "serviceType": "COOKING",
    "durationMinutes": 90,
    "startTime": "09:00",
    "days": ["MONDAY", "WEDNESDAY", "FRIDAY"],
    "startDate": "2026-12-21",
    "endDate": "2027-01-04"
  }'
```

### 5. Get Booking by ID (`GET /bookings/{id}`)

```bash
curl -s http://localhost:8080/bookings/{id}
```

### 6. Pay for an Occurrence (`POST /bookings/{id}/occurrences/{occId}/payments`)

Requires an `Idempotency-Key` header.

**Card** (`cardNumber`: 13–19 digits, `cvv`: 3–4 digits; cards ending in `0000` are declined with `402`):
```bash
curl -s -X POST http://localhost:8080/bookings/{id}/occurrences/{occId}/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: pay-occ-1-attempt-1" \
  -d '{
    "method": "CARD",
    "details": {
      "cardNumber": "4111111111111111",
      "cvv": "123"
    }
  }'
```

**UPI** (`vpa` matching `^[\w.-]{2,}@[a-zA-Z]{2,}$`):
```bash
curl -s -X POST http://localhost:8080/bookings/{id}/occurrences/{occId}/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: pay-occ-1-attempt-2" \
  -d '{
    "method": "UPI",
    "details": {
      "vpa": "customer@okaxis"
    }
  }'
```

**Wallet** (`walletId` non-blank):
```bash
curl -s -X POST http://localhost:8080/bookings/{id}/occurrences/{occId}/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: pay-occ-1-attempt-3" \
  -d '{
    "method": "WALLET",
    "details": {
      "walletId": "wallet-123"
    }
  }'
```

### 7. Cancel Single Occurrence (`POST /bookings/{id}/occurrences/{occId}/cancel`)

```bash
curl -s -X POST http://localhost:8080/bookings/{id}/occurrences/{occId}/cancel \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Schedule changed"
  }'
```

### 8. Cancel Entire Booking (`POST /bookings/{id}/cancel`)

```bash
curl -s -X POST http://localhost:8080/bookings/{id}/cancel \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "No longer needed"
  }'
```

---

## Assumptions

- **Unpaid bookings hold the slot:** Both `CREATED` (unpaid) and `CONFIRMED` (paid) occurrences block overlapping bookings.
- **All-or-nothing recurring bookings:** A recurring series is rejected entirely (`409`) if any generated occurrence overlaps an existing booking or falls outside the maid's working windows.
- **Per-occurrence payment:** Payments are collected individually per `BookingOccurrence`, not as a single upfront charge for an entire recurring series.
- **Max 60 occurrences:** `RecurrenceRule` caps a recurring booking at 60 occurrences.
- **Weekly working windows cannot span midnight:** Each `AvailabilityWindow` is defined per `DayOfWeek` with `from < to`, and a slot must start and end on the same calendar day.
- **Initial maid rating:** Newly onboarded maids start with `rating = 0.0`.
- **Time-based refund tiers:** Cancelling a paid occurrence refunds `100%` if `>= 24h` before start, `70%` if `>= 12h`, `30%` if `>= 2h`, and `0%` otherwise; unpaid occurrences refund `0`.
- **Single-JVM concurrency:** `MaidLockManager` uses in-process `ReentrantLock`s per maid ID, assuming a single application instance.
- **Currency:** All monetary amounts default to `INR`.

---

## What I Would Do With More Time

- **Persistent storage & distributed safety:** Back repositories with a relational database (e.g., PostgreSQL) using exclusion/unique constraints or optimistic/pessimistic locking for multi-instance deployments.
- **Unpaid hold expiry scheduler:** Automatically cancel `CREATED` occurrences whose payment window has expired so abandoned bookings release maid slots.
- **Occurrence completion job:** Periodically transition past `CONFIRMED` occurrences to `COMPLETED` (which also drives `BookingStatus.COMPLETED`).
- **OpenAPI / Swagger:** Add `springdoc-openapi` to publish interactive API docs from the controller and DTO definitions.
- **Ratings & reviews:** Add a post-completion review endpoint to update `Maid.rating`.
- **Richer search:** Add pagination, sorting, and additional filters (e.g., distance/pincode proximity or peak-aware price filtering).
