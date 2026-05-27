# Order Pricing & Promotion Engine

## Overview
A fullstack service that calculates final order pricing by applying multiple promotion rules in a deterministic order. The API is stateless and supports both service-to-service callers and UI clients with structured JSON errors.

## Tech Stack
- Backend: Java 17, Spring Boot 3, Spring Data JPA, Flyway, PostgreSQL, SpringDoc OpenAPI
- Frontend: React 18, TypeScript 5, Vite, Tailwind CSS, React Router, Axios, React Hook Form, Zod

## Architecture Decision
- Strategy Pattern: each promotion type is a strategy implementation.
- Chain of Responsibility: strategies run sequentially based on database priority.
- Coupon is applied last on the current total to prevent excessive stacking.

## Getting Started

### Prerequisites
- Java 17
- Node.js 20
- Docker & Docker Compose

### Run with Docker (recommended)
```
docker-compose up --build
```

### Run locally

#### Backend
```
cd backend
./mvnw spring-boot:run
```

#### Frontend
```
cd frontend
npm install
npm run dev
```

## API Documentation
- Swagger UI: http://localhost:8080/swagger-ui.html

## Access Points
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

## Promotion Rules & Order
1. VIP Discount (priority 1) - 5% off currentTotal if VIP
2. Percentage Discount (priority 2) - 10% off currentTotal
3. Buy 2 Get 1 Free (priority 3) - cheapest item free per group
4. Coupon (priority 4) - flat discount on currentTotal

## Running Tests
```
cd backend
./mvnw test
```

## Design Patterns Used
- Strategy Pattern: each promotion type is a separate strategy implementation.
- Chain of Responsibility: promotions run sequentially through a configurable pipeline.
