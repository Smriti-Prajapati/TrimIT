# TrimIT — URL Shortener & Analytics Platform

TrimIT is a full-stack URL shortening platform with real-time click analytics, QR code generation, and an admin dashboard. Built with Spring Boot on the backend and React on the frontend.

---

## Tech Stack

| Layer | Technologies |
|-------|-------------|
| Backend | Java 21, Spring Boot 3.2, Spring Security, JWT, Spring Data JPA |
| Database | PostgreSQL, Flyway migrations |
| Cache | Redis (URL lookups, rate limiting, dashboard stats) |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS, Recharts |
| DevOps | Docker, Docker Compose, Nginx |

---

## Features

- **URL Shortening** — custom aliases, expiry dates, enable/disable links
- **Analytics** — per-link click tracking with browser, OS, device, and referrer breakdown
- **Dashboards** — user summary dashboard and admin platform overview
- **QR Codes** — auto-generated, downloadable PNG for every link
- **Auth** — JWT-based authentication, BCrypt passwords, role-based access (USER / ADMIN)
- **Rate Limiting** — Redis-backed limits on login attempts and URL creation
- **Search** — filter links by keyword, status, and date

---

## Getting Started

### With Docker (recommended)

Make sure Docker is installed and running, then:

```bash
docker compose up --build
```

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |

---

### Local Development

**Backend** — requires PostgreSQL on port 5432 and Redis on port 6379

```bash
cd backend
mvn spring-boot:run
```

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173` and proxies API calls to the backend automatically.

---

---

## Running Tests

```bash
cd backend
mvn test
```

Covers authentication, URL service, analytics, redirect logic, and utility classes (~27 tests).

---
Developed By Smriti Prajapati
