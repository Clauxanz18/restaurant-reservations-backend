# Restaurant Reservations Frontend — Design Spec

**Goal:** Build an Angular frontend for the existing restaurant reservations REST API. Single-restaurant focus with a warm, inviting guest experience and a full-featured staff dashboard.

**Tech Stack:** Angular 17+, Angular Material, TypeScript, RxJS

**Backend:** Spring Boot REST API at `http://localhost:8080/api` (JWT auth for staff, public endpoints for guests)

---

## Architecture

Lazy-loaded feature modules with a shared core:

```
restaurant-reservations-frontend/
├── src/
│   ├── app/
│   │   ├── core/                    # Singleton services, guards, interceptors
│   │   │   ├── services/
│   │   │   │   ├── auth.service.ts
│   │   │   │   ├── restaurant.service.ts
│   │   │   │   ├── reservation.service.ts
│   │   │   │   ├── availability.service.ts
│   │   │   │   ├── section.service.ts
│   │   │   │   └── table.service.ts
│   │   │   ├── guards/
│   │   │   │   ├── auth.guard.ts
│   │   │   │   └── role.guard.ts
│   │   │   ├── interceptors/
│   │   │   │   ├── jwt.interceptor.ts
│   │   │   │   └── error.interceptor.ts
│   │   │   └── models/              # TypeScript interfaces matching backend DTOs
│   │   │       ├── auth.models.ts
│   │   │       ├── restaurant.models.ts
│   │   │       ├── reservation.models.ts
│   │   │       ├── section.models.ts
│   │   │       ├── table.models.ts
│   │   │       └── common.models.ts
│   │   ├── shared/                  # Reusable components, pipes, directives
│   │   │   └── components/
│   │   │       ├── confirm-dialog/
│   │   │       └── status-badge/
│   │   ├── public/                  # Lazy-loaded guest module
│   │   │   ├── landing/
│   │   │   ├── reservation/
│   │   │   └── confirmation/
│   │   ├── staff/                   # Lazy-loaded staff module
│   │   │   ├── login/
│   │   │   ├── dashboard/
│   │   │   ├── reservations/
│   │   │   ├── restaurants/
│   │   │   ├── sections/
│   │   │   └── tables/
│   │   ├── app.component.ts
│   │   ├── app.config.ts
│   │   └── app.routes.ts
│   ├── environments/
│   │   ├── environment.ts
│   │   └── environment.prod.ts
│   └── styles.scss                  # Global theme + warm palette
```

## Routing

| Path | Module | Guard | Purpose |
|---|---|---|---|
| `/` | Public | — | Restaurant landing page |
| `/reserve` | Public | — | Reservation stepper flow |
| `/reservation/:code` | Public | — | Lookup/cancel by confirmation code |
| `/staff/login` | Staff | — | Staff login page |
| `/staff/dashboard` | Staff | AuthGuard | Calendar + list view |
| `/staff/reservations` | Staff | AuthGuard | Reservation management |
| `/staff/restaurants` | Staff | AuthGuard + RoleGuard(ADMIN, MANAGER) | Restaurant settings |
| `/staff/sections` | Staff | AuthGuard + RoleGuard(ADMIN, MANAGER) | Section management |
| `/staff/tables` | Staff | AuthGuard + RoleGuard(ADMIN, MANAGER) | Table management |

Top-level routes use `loadChildren` for lazy loading the public and staff modules.

---

## Public Guest Experience

### Landing Page (`/`)

- Hero section with restaurant name, warm background gradient, and a CTA button ("Reserve a Table")
- Below the hero: operating hours, address, phone — pulled from the restaurant API
- Warm color palette: earthy tones, rounded Material cards, soft shadows
- Restaurant ID configured in `environment.ts` (single-restaurant focus)

### Reservation Flow (`/reserve`)

A Material Stepper with 3 steps:

1. **Date & Party Size** — Material date picker (min: today) + party size number input
2. **Pick a Time** — calls `GET /api/restaurants/{id}/availability?date=X&partySize=Y`, displays available time slots as clickable Material chips. If no slots available, friendly message suggesting a different date.
3. **Your Details** — form with guest name (required), phone (optional), email (optional), notes (optional). Material form fields with inline validation.

On submit: `POST /api/restaurants/{id}/reservations` → redirect to confirmation page.

### Confirmation Page (`/reservation/:code`)

- Displays reservation details: restaurant name, date, time, party size, status, confirmation code
- "Cancel Reservation" button with a confirm dialog → `PATCH /api/reservations/{code}/cancel`
- Also serves as a lookup page: text field to enter a confirmation code → `GET /api/reservations/{code}`

---

## Staff Experience

### Login (`/staff/login`)

- Centered Material card with username + password fields
- `POST /api/auth/login` → store JWT in localStorage → redirect to `/staff/dashboard`
- Error display for invalid credentials

### Dashboard (`/staff/dashboard`)

Toggle between views via Material button toggle group:

**Calendar View (default):**
- Custom-built day view component (no third-party calendar library): time slots on Y axis as rows, reservations as colored blocks positioned by start/end time
- Color-coded by reservation status (see status colors below)
- Click a reservation block to open a detail dialog
- Date picker in the toolbar to navigate between days
- Data source: `GET /api/staff/reservations?date=X`

**List View:**
- Material table with columns: guest name, party size, date, time, table number, status
- Filters in toolbar: date picker, status dropdown
- Sortable columns, server-side pagination matching `PagedResponse`
- Quick-action buttons per row for status transitions (confirm, seat, complete, cancel, mark no-show)
- Data source: `GET /api/staff/reservations?date=X&status=Y&page=Z&size=W`

### Reservation Status Colors

| Status | Color | Use |
|---|---|---|
| PENDING | Amber (#FFA000) | New, unconfirmed |
| CONFIRMED | Blue (#1976D2) | Confirmed by staff |
| SEATED | Green (#388E3C) | Guest is seated |
| COMPLETED | Grey (#757575) | Finished |
| CANCELLED | Muted red (#E57373) | Cancelled |
| NO_SHOW | Deep orange (#E64A19) | Guest didn't arrive |

### Reservation Management (`/staff/reservations`)

- Staff can create reservations via a form (same fields as public + more control)
- Edit existing reservations: change time, party size, notes
- Status transitions follow backend's allowed transition rules
- `POST /api/staff/reservations`, `PUT /api/staff/reservations/{id}`, `PATCH /api/staff/reservations/{id}/status`

### Restaurant Settings (`/staff/restaurants`)

- Single form page (not a list — single-restaurant focus)
- Fields: name, address, phone, email, timezone, opening time, closing time, default reservation duration
- Material time pickers for operating hours
- Save with success snackbar
- `PUT /api/staff/restaurants/{id}`

### Section Management (`/staff/sections`)

- Material table: name, description columns
- Add/edit via Material dialog form
- Delete with confirmation dialog
- `GET /api/staff/restaurants/{id}/sections`, `POST /api/staff/restaurants/{id}/sections`, `PUT /api/staff/sections/{id}`, `DELETE /api/staff/sections/{id}`

### Table Management (`/staff/tables`)

- Material table: table number, section name, capacity, active status (toggle)
- Filter by section dropdown
- Add/edit via Material dialog (section dropdown, table number, capacity, active toggle)
- Delete with confirmation dialog
- `GET /api/staff/restaurants/{id}/tables`, `POST /api/staff/restaurants/{id}/tables`, `PUT /api/staff/tables/{id}`, `DELETE /api/staff/tables/{id}`

---

## Core Services

### AuthService
- `login(username, password)` → stores JWT + user info in localStorage
- `logout()` → clears storage, redirects to `/staff/login`
- `getToken()`, `getCurrentUser()`, `isLoggedIn()`, `getUserRole()`
- Decodes JWT payload for role information

### RestaurantService
- `getRestaurant()` → uses `restaurantId` from environment config
- `updateRestaurant(data)` → staff only

### ReservationService
- Public: `createReservation(restaurantId, data)`, `getByConfirmationCode(code)`, `cancel(code)`
- Staff: `list(filters, page)`, `getById(id)`, `create(data)`, `update(id, data)`, `changeStatus(id, status)`

### AvailabilityService
- `checkAvailability(restaurantId, date, partySize)` → returns time slots

### SectionService
- `list(restaurantId, page)`, `create(restaurantId, data)`, `update(id, data)`, `delete(id)`

### TableService
- `list(restaurantId, page)`, `create(restaurantId, data)`, `update(id, data)`, `delete(id)`

---

## Cross-Cutting Concerns

### JWT Interceptor
- Attaches `Authorization: Bearer <token>` header to requests targeting `/api/staff/` endpoints
- Does not attach to public API calls

### Error Interceptor
- 401 → clear token, redirect to `/staff/login`
- 400/404/409 → extract error message from response body, display via Material snackbar
- 500 → generic "Something went wrong" snackbar

### Auth Guard
- Checks for valid (non-expired) JWT in localStorage
- Redirects to `/staff/login` if missing or expired

### Role Guard
- Reads role from decoded JWT payload
- Accepts a `roles` parameter (e.g., `[ADMIN, MANAGER]`)
- Redirects to `/staff/dashboard` if user's role is not in the allowed list

---

## Environment Configuration

```typescript
// environment.ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  restaurantId: 1  // The single restaurant this frontend serves
};
```

---

## Visual Design Direction

- **Tone:** Warm and inviting — boutique restaurant feel
- **Colors:** Earthy warm palette (amber/terracotta accents, warm neutrals, cream backgrounds)
- **Material theme:** Custom Angular Material theme with warm primary/accent colors
- **Typography:** Rounded, friendly — Material's default with adjusted weights
- **Cards:** Rounded corners (`border-radius: 12px`), soft shadows
- **Spacing:** Generous padding, not cramped
- **Staff dashboard:** Same warmth but slightly more structured/professional for usability

---

## TypeScript Models

Interfaces matching backend DTOs. Date/time format conventions from the backend:
- Dates (`LocalDate`): ISO format `yyyy-MM-dd` (e.g., `"2026-03-14"`)
- Times (`LocalTime`): ISO format `HH:mm` (e.g., `"18:30"`)
- DateTimes (`LocalDateTime`): ISO format `yyyy-MM-ddTHH:mm:ss` (e.g., `"2026-03-14T18:30:00"`)

```typescript
// auth.models.ts
interface LoginRequest { username: string; password: string; }
interface LoginResponse { token: string; username: string; fullName: string; }
interface RegisterRequest { username: string; email: string; password: string; fullName: string; restaurantId?: number; role: string; }

// restaurant.models.ts
interface RestaurantRequest { name: string; address: string; phone?: string; email?: string; timezone: string; openingTime: string; closingTime: string; defaultReservationDuration: number; }
interface RestaurantResponse { id: number; name: string; address: string; phone: string; email: string; timezone: string; openingTime: string; closingTime: string; defaultReservationDuration: number; }

// reservation.models.ts
interface ReservationRequest { restaurantId?: number; guestName: string; guestPhone?: string; guestEmail?: string; partySize: number; reservationDate: string; startTime: string; notes?: string; }
interface ReservationResponse { id: number; restaurantId: number; restaurantName: string; tableId: number; tableNumber: string; confirmationCode: string; guestName: string; guestPhone: string; guestEmail: string; partySize: number; reservationDate: string; startTime: string; endTime: string; status: ReservationStatus; notes: string; createdOn: string; }
type ReservationStatus = 'PENDING' | 'CONFIRMED' | 'SEATED' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW';

// section.models.ts
interface SectionRequest { name: string; description?: string; }
interface SectionResponse { id: number; restaurantId: number; name: string; description: string; }

// table.models.ts
interface TableRequest { sectionId: number; tableNumber: string; capacity: number; isActive?: boolean; }
interface TableResponse { id: number; restaurantId: number; sectionId: number; sectionName: string; tableNumber: string; capacity: number; isActive: boolean; }

// common.models.ts
interface PagedResponse<T> { content: T[]; currentPage: number; totalPages: number; totalElements: number; }
interface AvailabilityResponse { restaurantId: number; date: string; partySize: number; availableSlots: TimeSlot[]; }
interface TimeSlot { startTime: string; endTime: string; }
interface StatusChangeRequest { status: string; }
```

---

## Out of Scope

- **Staff registration UI** — the backend has `POST /api/auth/register` (admin-only) but staff account management is not included in this frontend. Staff accounts are created via API/seed data.
- **Multi-restaurant switching** — the frontend serves a single restaurant configured via `environment.restaurantId`.
