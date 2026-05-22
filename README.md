# Library Management System

A production-style full-stack Library Management System built with **Spring Boot + MySQL** (backend) and **Angular 17 + Bootstrap 5** (frontend).

---

## Tech Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Backend    | Java 17, Spring Boot 3.2, Spring Data JPA |
| Database   | MySQL 8+, Flyway migrations             |
| ORM        | Hibernate / JPA                         |
| Mapping    | MapStruct                               |
| Docs       | SpringDoc OpenAPI 3 (Swagger UI)        |
| Frontend   | Angular 17 (Standalone), TypeScript 5   |
| UI         | Bootstrap 5, Bootstrap Icons            |
| HTTP       | Angular HttpClient + functional interceptors |

---

## Project Structure

```
library-management/
├── backend/                          # Spring Boot application
│   ├── src/main/java/com/library/
│   │   ├── config/                   # WebConfig, JpaConfig, OpenApi, Scheduling
│   │   ├── controller/               # REST Controllers
│   │   ├── dto/request/              # Request DTOs
│   │   ├── dto/response/             # Response DTOs + ApiResponse wrapper
│   │   ├── entity/                   # JPA Entities
│   │   ├── exception/                # Custom exceptions + GlobalExceptionHandler
│   │   ├── mapper/                   # MapStruct mappers
│   │   ├── repository/               # Spring Data repositories
│   │   └── service/                  # Service interfaces + implementations
│   └── src/main/resources/
│       ├── application.yml           # Base config
│       ├── application-dev.yml       # Dev profile
│       ├── application-prod.yml      # Prod profile
│       └── db/migration/             # Flyway SQL scripts
│
└── frontend/                         # Angular application
    └── src/app/
        ├── core/
        │   ├── interceptors/         # Error + Loading interceptors
        │   └── services/             # API services (Book, Member, Transaction, Dashboard)
        ├── shared/
        │   ├── components/toast/     # Toast notification component
        │   └── models/               # TypeScript interfaces
        └── features/
            ├── dashboard/            # Dashboard with stats
            ├── books/                # Book list + create/edit form
            ├── members/              # Member list + create/edit form
            └── transactions/         # Transaction list + issue book form
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+
- Node.js 18+ & npm 9+
- Angular CLI 17+

---

## Setup & Run

### 1. Database

```sql
CREATE DATABASE IF NOT EXISTS library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> Flyway will auto-run migrations on startup (schema + seed data).

### 2. Backend

```bash
cd backend

# Dev (default) — connects to localhost:3306, user=root, password=root
./mvnw spring-boot:run

# Custom DB credentials
./mvnw spring-boot:run \
  -Dspring-boot.run.jvmArguments="\
    -Dspring.datasource.url=jdbc:mysql://localhost:3306/library_db?useSSL=false \
    -Dspring.datasource.username=YOUR_USER \
    -Dspring.datasource.password=YOUR_PASS"

# Production profile
./mvnw spring-boot:run -Dspring.profiles.active=prod \
  -DDB_URL=... -DDB_USERNAME=... -DDB_PASSWORD=...
```

Backend runs at: `http://localhost:8080/api`  
Swagger UI: `http://localhost:8080/api/swagger-ui.html`

### 3. Frontend

```bash
cd frontend
npm install
ng serve
```

Frontend runs at: `http://localhost:4200`

> API calls are proxied to `http://localhost:8080` via `proxy.conf.json`.

---

## REST API Reference

### Books — `/api/books`
| Method   | Endpoint          | Description              |
|----------|-------------------|--------------------------|
| `GET`    | `/books`          | List/search books (paginated) |
| `POST`   | `/books`          | Create book              |
| `GET`    | `/books/{id}`     | Get book by ID           |
| `PUT`    | `/books/{id}`     | Update book              |
| `DELETE` | `/books/{id}`     | Soft-delete book         |

Query params: `search`, `category`, `page`, `size`, `sortBy`, `sortDir`

### Members — `/api/members`
| Method    | Endpoint                   | Description       |
|-----------|----------------------------|-------------------|
| `GET`     | `/members`                 | List/search members |
| `POST`    | `/members`                 | Create member     |
| `GET`     | `/members/{id}`            | Get member        |
| `PUT`     | `/members/{id}`            | Update member     |
| `PATCH`   | `/members/{id}/deactivate` | Deactivate member |

Query params: `search`, `status`, `page`, `size`

### Transactions — `/api/transactions`
| Method  | Endpoint                       | Description         |
|---------|--------------------------------|---------------------|
| `GET`   | `/transactions`                | List transactions   |
| `POST`  | `/transactions/issue`          | Issue a book        |
| `GET`   | `/transactions/{id}`           | Get transaction     |
| `PATCH` | `/transactions/{id}/return`    | Return a book       |
| `POST`  | `/transactions/sync-overdue`   | Trigger overdue sync |

Query params: `memberId`, `bookId`, `status`, `page`, `size`

### Dashboard — `/api/dashboard`
| Method | Endpoint           | Description            |
|--------|--------------------|------------------------|
| `GET`  | `/dashboard/stats` | Aggregated stats       |

---

## Business Rules

| Rule | Description |
|------|-------------|
| Book availability | A book can only be issued if `availableCopies > 0` |
| No duplicate issue | A member cannot issue the same book twice without returning it |
| Max books per member | Configurable via `library.issue.max-books-per-member` (default: 5) |
| Inactive member | Books cannot be issued to `INACTIVE` members |
| Deactivation guard | Members with active issues cannot be deactivated |
| Stock management | `availableCopies` decrements on issue, increments on return |
| Soft delete | Books are soft-deleted (`deleted = true`), not physically removed |
| Overdue detection | Scheduled job (hourly) marks ISSUED → OVERDUE when past `dueDate` |

---

## Configuration

Key properties in `application.yml`:

```yaml
library:
  issue:
    default-loan-days: 14       # Days before due date
    max-books-per-member: 5     # Max concurrent active issues per member
```

---

## Running Tests

```bash
cd backend
./mvnw test
```

---

## Design Decisions

- **Soft delete for books** — preserves historical transaction integrity (transactions reference books).
- **MapStruct** — compile-time mapping, zero reflection overhead.
- **Flyway** — version-controlled schema migrations.
- **Functional interceptors** — Angular 17+ style, tree-shakeable.
- **Standalone components** — no NgModule overhead.
- **Signals** — Angular 17 reactive state for components.
- **Global exception handler** — consistent `ApiResponse<T>` error envelope.
- **DTO separation** — entities never leak to API layer.
