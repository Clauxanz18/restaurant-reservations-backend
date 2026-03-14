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

### Tables

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| section_id | BIGINT (FK) | References Sections |
| table_number | VARCHAR | Unique per restaurant |
| capacity | INT | Max seats |
| is_active | BOOLEAN | Can be taken out of service |

### Reservations

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT (PK) | Auto-generated |
| restaurant_id | BIGINT (FK) | References Restaurants |
| table_id | BIGINT (FK) | Nullable, assigned by system |
| guest_name | VARCHAR | Required |
| guest_phone | VARCHAR | Required (phone or email) |
| guest_email | VARCHAR | Required (phone or email) |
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
| POST | `/api/restaurants/{id}/reservations` | Create reservation (guest) |

### Staff Endpoints (JWT required)

**Auth**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login, returns JWT |
| POST | `/api/auth/register` | Register staff user (ADMIN only) |

**Reservations**

| Method | Endpoint | Description |
|--------|----------|-------------|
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
| POST | `/api/staff/restaurants/{id}/sections` | Create section |
| POST | `/api/staff/restaurants/{id}/tables` | Create table |
| GET | `/api/staff/restaurants/{id}/tables` | List tables with current status |
| PUT | `/api/staff/tables/{id}` | Update table |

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

### Validation Rules

- Party size must be > 0
- Reservation date must be in the future
- Start time must be within restaurant operating hours
- Guest must provide at least phone or email
- Table number must be unique per restaurant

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
