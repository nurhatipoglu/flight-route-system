# Flight Route System

Full-stack aviation route application. Calculates all valid routes (max 3 connected transportations, exactly 1 flight) between two locations on a given date.

## Tech Stack

| Layer    | Technology                          |
|----------|-------------------------------------|
| Backend  | Spring Boot 4.0.5, Java 21, Maven  |
| ORM      | Hibernate (auto DDL)                |
| Database | MySQL 8                             |
| Cache    | Redis 7                             |
| Auth     | JWT + Spring Security (users from `application.properties`) |
| API Docs | Swagger / springdoc-openapi         |
| Frontend | React 19.2.0, TypeScript, Vite      |
| Map      | Leaflet / react-leaflet             |
| Docker   | docker-compose (MySQL, Redis, backend, frontend) |

## Quick Start (Docker)

```bash
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## Quick Start (Local Dev)

### Prerequisites

- Java 21+
- Maven
- Node.js 20+
- MySQL running on port 3306 (user: root, password: root)
- Redis running on port 6379

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on http://localhost:3000 and proxies API calls to http://localhost:8080.

## Default Users

Credentials are read from [`backend/src/main/resources/application.properties`](backend/src/main/resources/application.properties) (`app.security.admin.*` and `app.security.agency.*`). Override at runtime with environment variables, e.g. `APP_SECURITY_ADMIN_PASSWORD`.

| Username | Password                         | Role   | Access                                      |
|----------|----------------------------------|--------|---------------------------------------------|
| admin    | `ThyFlight-Admin-local-9mK2`     | ADMIN  | Locations, Transportations, Routes          |
| agency   | `ThyFlight-Agency-local-5pQ8`    | AGENCY | Routes only (403 on Locations/Transportations) |

### Chrome: “Change your password” / data breach warning

Google Password Manager flags passwords that appear in known public breaches. Short demo passwords like `admin123` often trigger this; it is **not** an error from this app. Default passwords above are longer random-style strings to reduce that warning. You can change them anytime in `application.properties`.

## API Endpoints

| Method | Path                      | Auth    | Description                  |
|--------|---------------------------|---------|------------------------------|
| POST   | /api/auth/login           | Public  | Login, returns JWT           |
| GET    | /api/locations            | ADMIN   | List all locations           |
| POST   | /api/locations            | ADMIN   | Create location              |
| PUT    | /api/locations/{id}       | ADMIN   | Update location              |
| DELETE | /api/locations/{id}       | ADMIN   | Delete location              |
| GET    | /api/transportations      | ADMIN   | List all transportations     |
| POST   | /api/transportations      | ADMIN   | Create transportation        |
| PUT    | /api/transportations/{id} | ADMIN   | Update transportation        |
| DELETE | /api/transportations/{id} | ADMIN   | Delete transportation        |
| GET    | /api/routes               | AUTH    | Search routes (originId, destinationId, date) |

## Route Rules

A valid route has 1-3 connected transportations:
- **Before-flight transfer** (optional): BUS, SUBWAY, or UBER
- **Flight** (mandatory): exactly one FLIGHT
- **After-flight transfer** (optional): BUS, SUBWAY, or UBER

All segments must be available on the selected day (operating days check) and connected (previous destination = next origin).

## Caching (Redis)

- Route search results cached by `(originId, destinationId, date)`, TTL 30 min
- Location list cached
- Cache evicted on Location/Transportation create, update, or delete

## Tests

```bash
cd backend
mvn test
```

- `RouteServiceTest`: Unit tests for route-finding algorithm (8 test cases covering direct flights, transfers, multiple options, day filtering, disconnected routes)
- `SecurityTest`: WebMvc tests for 401/403/200 authorization rules
