# Smart Parking System

A RESTful backend for managing parking lots, vehicle check-in/check-out, and fee calculation.
Built with Java 17, Spring Boot 3.4, Gradle, and an H2 in-memory database.

---

## Design Rationale

### Architecture
The project follows a clean layered architecture:
- **Domain** — JPA entities and enums; no business logic leaks into other layers
- **Repository** — Spring Data JPA interfaces with custom JPQL queries
- **Service** — All business logic; services depend only on repositories and other services
- **Controller** — Thin REST adapters; map requests to service calls and entities to DTOs
- **DTO** — Separate request/response objects so the API contract is decoupled from the DB schema

### Key Design Decisions

| Pattern | Where Used | Why |
|---|---|---|
| **Strategy** | Fee calculation | Each `VehicleType` has its own pricing class; adding a new type = one new class + one line in the factory |
| **Factory** | `FeeCalculatorFactory` | Keeps `ParkingService` clean; no `if/else` chains |
| **Enum-encoded compatibility** | `VehicleType.getCompatibleSlotTypes()` | Slot compatibility lives in the domain, not scattered across services |
| **RFC 7807 ProblemDetail** | `GlobalExceptionHandler` | Standard error format, supported natively by Spring Boot 3 |

### Slot Compatibility
| Vehicle Type | Compatible Slot Types |
|---|---|
| MOTORCYCLE | MOTORCYCLE, COMPACT, LARGE, HANDICAPPED |
| CAR | COMPACT, LARGE, HANDICAPPED |
| TRUCK | LARGE |

### Fee Rates (rounded up to the nearest hour, minimum 1 hour)
| Vehicle | Rate |
|---|---|
| MOTORCYCLE | $1.00 / hr |
| CAR | $2.00 / hr |
| TRUCK | $3.00 / hr |

---

## Build & Run

### Prerequisites
- Java 17+
- No database setup needed (H2 in-memory)

### Run

```bash
./gradlew bootRun
```

The server starts on `http://localhost:8080`.  
H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:parkingdb`, user: `sa`, no password)

### Test

```bash
./gradlew test
```

---

## API Reference

Base URL: `http://localhost:8080/api/v1`

### Admin — Parking Lot Management

#### Create a parking lot
```bash
curl -X POST http://localhost:8080/api/v1/parking-lots \
  -H "Content-Type: application/json" \
  -d '{"name": "Downtown Garage", "address": "1 Main St"}'
```

#### List all parking lots
```bash
curl http://localhost:8080/api/v1/parking-lots
```

#### Delete a parking lot
```bash
curl -X DELETE http://localhost:8080/api/v1/parking-lots/1
```

#### Add a level to a parking lot
```bash
curl -X POST http://localhost:8080/api/v1/parking-lots/1/levels \
  -H "Content-Type: application/json" \
  -d '{"floorNumber": 1}'
```

#### Remove a level
```bash
curl -X DELETE http://localhost:8080/api/v1/parking-lots/1/levels/1
```

#### Add a slot to a level
```bash
curl -X POST http://localhost:8080/api/v1/parking-lots/1/levels/1/slots \
  -H "Content-Type: application/json" \
  -d '{"slotNumber": "A1", "slotType": "COMPACT"}'
```
Valid `slotType` values: `COMPACT`, `LARGE`, `MOTORCYCLE`, `HANDICAPPED`

#### Remove a slot
```bash
curl -X DELETE http://localhost:8080/api/v1/parking-lots/1/levels/1/slots/1
```

#### Set slot status (e.g., maintenance)
```bash
curl -X PATCH http://localhost:8080/api/v1/parking-lots/slots/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "MAINTENANCE"}'
```
Valid `status` values: `AVAILABLE`, `OCCUPIED`, `MAINTENANCE`

---

### Vehicle Operations

#### Check in a vehicle
```bash
curl -X POST http://localhost:8080/api/v1/parking/check-in \
  -H "Content-Type: application/json" \
  -d '{"licensePlate": "ABC-123", "vehicleType": "CAR", "parkingLotId": 1}'
```
- `vehicleType`: `CAR`, `MOTORCYCLE`, `TRUCK`
- `parkingLotId` is optional — omit to assign from any available lot

**Response:**
```json
{
  "ticketId": 1,
  "licensePlate": "ABC-123",
  "vehicleType": "CAR",
  "slotId": 1,
  "slotNumber": "A1",
  "floorNumber": 1,
  "parkingLotId": 1,
  "entryTime": "2024-01-01T10:00:00",
  "exitTime": null,
  "durationMinutes": null,
  "fee": null
}
```

#### Check out a vehicle
```bash
curl -X POST http://localhost:8080/api/v1/parking/check-out/1
```

**Response:**
```json
{
  "ticketId": 1,
  "licensePlate": "ABC-123",
  "vehicleType": "CAR",
  "slotNumber": "A1",
  "floorNumber": 1,
  "parkingLotId": 1,
  "entryTime": "2024-01-01T10:00:00",
  "exitTime": "2024-01-01T12:30:00",
  "durationMinutes": 150,
  "fee": 6.00
}
```

#### View active parking sessions
```bash
curl http://localhost:8080/api/v1/parking/sessions
```

#### Get a specific ticket
```bash
curl http://localhost:8080/api/v1/parking/tickets/1
```

---

## Quick Start Example (full flow)

```bash
# 1. Create a lot
curl -X POST http://localhost:8080/api/v1/parking-lots \
  -H "Content-Type: application/json" \
  -d '{"name": "Central Park", "address": "5th Ave"}'
# => {"id":1,...}

# 2. Add a level
curl -X POST http://localhost:8080/api/v1/parking-lots/1/levels \
  -H "Content-Type: application/json" \
  -d '{"floorNumber": 1}'
# => {"id":1,...}

# 3. Add slots
curl -X POST http://localhost:8080/api/v1/parking-lots/1/levels/1/slots \
  -H "Content-Type: application/json" \
  -d '{"slotNumber": "A1", "slotType": "COMPACT"}'

curl -X POST http://localhost:8080/api/v1/parking-lots/1/levels/1/slots \
  -H "Content-Type: application/json" \
  -d '{"slotNumber": "B1", "slotType": "LARGE"}'

# 4. Check in a car
curl -X POST http://localhost:8080/api/v1/parking/check-in \
  -H "Content-Type: application/json" \
  -d '{"licensePlate": "UA-1234", "vehicleType": "CAR", "parkingLotId": 1}'
# => {"ticketId":1,...}

# 5. Check out (returns fee)
curl -X POST http://localhost:8080/api/v1/parking/check-out/1
```

---

## Known Limitations / TODOs

- No authentication/authorization (admin vs user roles)
- No pagination on list endpoints
- Slot assignment is first-fit; no preference for "closest to entrance" ordering
- Fees are calculated in-memory; no currency or timezone support
- No soft-delete for parking lots (cascade delete removes all levels/slots)
