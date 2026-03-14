# Restaurant Reservation System — Design Spec

**Date**: 2026-03-13
**Status**: Approved

## Overview

Multi-restaurant reservation system where staff manage restaurants, tables, and reservations via JWT-authenticated endpoints, and customers book as guests (no account required) through public API endpoints. The system auto-assigns tables based on party size and availability.

## Tech Stack

- Java 17
- Spring Boot 3.x
- PostgreSQL
- Maven
- Docker Compose (app + database)
- JWT authentication (staff only)

## Architecture

Package-per-domain monolith. Single Spring Boot application with domains separated by package.

```
com.reservations.api/
├── RestaurantReservationsApplication.java
├── config/                  # Security, CORS, app config
├── security/                # JWT filter, auth entry point
├── controller/
│   ├── AuthController
│   ├── PublicRestaurantController
│   ├── StaffReservationController
│   ├── StaffRestaurantController
│   └── StaffTableController
├── service/
│   ├── AuthService
│   ├── ReservationService
│   ├── AvailabilityService
│   ├── RestaurantService
│   └── TableService
├── repository/
├── model/                   # JPA entities
├── dto/                     # Request/response DTOs
└── exception/               # Global handler + custom exceptions
```

## Data Model

### Restaurants

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| name | VARCHAR | Required |
| address | VARCHAR | Required |
| phone | VARCHAR | |
| email | VARCHAR | |
| timezone | VARCHAR | e.g. "America/Santo_Domingo" |
| opening_time | TIME | Default operating hours |
| closing_time | TIME | Default operating hours |
| default_reservation_duration | INT | Minutes, e.g. 90 |
| created_on | TIMESTAMP | |
| updated_on | TIMESTAMP | |

### Sections

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| restaurant_id | BIGINT (FK) | References Restaurants |
| name | VARCHAR | e.g. "Patio", "Main Hall", "VIP" |
| description | VARCHAR | |
| created_on | TIMESTAMP | |
| updated_on | TIMESTAMP | |

### Tables

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| restaurant_id | BIGINT (FK) | References Restaurants (denormalized for simpler queries/constraints) |
| section_id | BIGINT (FK) | References Sections |
| table_number | VARCHAR | Unique per restaurant (enforced via restaurant_id + table_number) |
| capacity | INT | Max seats |
| is_active | BOOLEAN | Can be taken out of service |
| created_on | TIMESTAMP | |
| updated_on | TIMESTAMP | |

### Reservations

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| restaurant_id | BIGINT (FK) | References Restaurants |
| table_id | BIGINT (FK) | Nullable, assigned by system |
| confirmation_code | VARCHAR | Auto-generated unique code for guest lookup |
| guest_name | VARCHAR | Required |
| guest_phone | VARCHAR | Nullable, at least one of phone/email required |
| guest_email | VARCHAR | Nullable, at least one of phone/email required |
| party_size | INT | Must be > 0 |
| reservation_date | DATE | Must be in the future |
| start_time | TIME | Within operating hours |
| end_time | TIME | Calculated from default_reservation_duration if not provided |
| status | ENUM | PENDING, CONFIRMED, SEATED, COMPLETED, CANCELLED, NO_SHOW |
| notes | TEXT | |
| created_on | TIMESTAMP | |
| updated_on | TIMESTAMP | |

### Users (staff only)

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| username | VARCHAR | Unique |
| email | VARCHAR | Unique |
| password | VARCHAR | BCrypt hashed |
| full_name | VARCHAR | |
| enabled | BOOLEAN | |
| restaurant_id | BIGINT (FK) | Nullable, null for super admins |
| created_on | TIMESTAMP | |
| last_login | TIMESTAMP | |

### Roles

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| name | VARCHAR | ROLE_ADMIN, ROLE_MANAGER, ROLE_STAFF |

### User_Roles (junction)

| Column | Type | Notes |
|--------|------|-------|
| user_id | BIGINT (FK) | References Users |
| role_id | BIGINT (FK) | References Roles |

## API Design

### Public Endpoints (no auth)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/restaurants` | List restaurants (name, address, hours) |
| GET | `/api/restaurants/{id}/availability` | Check available slots for date + party size |
| POST | `/api/restaurants/{id}/reservations` | Create reservation (guest), returns confirmation code |
| GET | `/api/reservations/{confirmationCode}` | Look up reservation by confirmation code |
| PATCH | `/api/reservations/{confirmationCode}/cancel` | Cancel reservation by confirmation code |

### Staff Endpoints (JWT required)

**Auth**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login, returns JWT |
| POST | `/api/auth/register` | Register staff user (ADMIN only) |

**Reservations**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/staff/reservations` | Create reservation on behalf of guest (phone-in) |
| GET | `/api/staff/reservations` | List reservations (filter by date, status, restaurant) |
| GET | `/api/staff/reservations/{id}` | Get reservation details |
| PUT | `/api/staff/reservations/{id}` | Update reservation |
| PATCH | `/api/staff/reservations/{id}/status` | Change status |

**Restaurants**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/staff/restaurants` | Create restaurant (ADMIN only) |
| PUT | `/api/staff/restaurants/{id}` | Update restaurant |

**Tables & Sections**

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/staff/restaurants/{id}/sections` | List sections |
| POST | `/api/staff/restaurants/{id}/sections` | Create section |
| PUT | `/api/staff/sections/{id}` | Update section |
| DELETE | `/api/staff/sections/{id}` | Delete section (only if no tables) |
| POST | `/api/staff/restaurants/{id}/tables` | Create table |
| GET | `/api/staff/restaurants/{id}/tables` | List tables with current status |
| PUT | `/api/staff/tables/{id}` | Update table |
| DELETE | `/api/staff/tables/{id}` | Delete table (only if no future reservations) |

## Key Behaviors

### Table Auto-Assignment

When a reservation is created:
1. Find all active tables in the restaurant with capacity >= party_size
2. Filter out tables with overlapping reservations (CONFIRMED or SEATED status)
3. Assign the smallest available table that fits
4. If no table fits, set status to PENDING for staff to handle manually

### Conflict Detection

A table is unavailable if it has an existing reservation where:
- Same date
- Time ranges overlap (existing start_time < new end_time AND existing end_time > new start_time)
- Status is CONFIRMED or SEATED

### Availability Check

Given restaurant_id, date, and party_size:
1. Find all active tables with capacity >= party_size
2. For each table, find existing reservations on that date
3. Return available time windows within operating hours

### Status Transitions

Valid reservation status transitions:
- PENDING → CONFIRMED, CANCELLED
- CONFIRMED → SEATED, CANCELLED, NO_SHOW
- SEATED → COMPLETED
- COMPLETED → (terminal)
- CANCELLED → (terminal)
- NO_SHOW → (terminal)

When staff manually assigns a table to a PENDING reservation (via PUT), conflict detection runs again to prevent double-bookings.

### Staff Authorization Scoping

- ROLE_ADMIN: Access to all restaurants
- ROLE_MANAGER: Access only to their assigned restaurant (filtered by user.restaurant_id)
- ROLE_STAFF: Access only to their assigned restaurant

All staff list/detail endpoints automatically filter by the user's restaurant_id unless the user is an ADMIN.

### Pagination

All list endpoints support pagination via query parameters: `page` (0-based, default 0) and `size` (default 20). Responses include `totalElements`, `totalPages`, and `currentPage`.

### Validation Rules

- Party size must be > 0
- Reservation date must be in the future
- Start time must be within restaurant operating hours
- Guest must provide at least phone or email
- Table number must be unique per restaurant
- Operating hours assume same-day only (no overnight support in v1)

## Dev Environment

- Fully containerized via Docker Compose
- Dockerfile: Multi-stage build for Spring Boot app
- docker-compose.yml: App + PostgreSQL containers
- PostgreSQL default credentials for dev: `postgres` / `postgres`, database `reservations_db`

## Testing Strategy

- Unit tests: JUnit 5 + Mockito for service layer
- Controller tests: `@WebMvcTest` with mocked services
- Focus on: auto-assignment logic, conflict detection, availability calculations

## Future Work

- Angular frontend (separate project)
