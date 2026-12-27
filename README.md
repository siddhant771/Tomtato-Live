# Tomato Live — Backend

A backend system for managing food orders and rider delivery in a single city.

I built this project to understand how real backend systems handle order processing, payment verification, rider assignment, and concurrent requests.

The goal was not just to create CRUD APIs. I wanted to work on backend problems like duplicate requests, database transactions, race conditions, asynchronous processing, payment verification, and location-based rider assignment.

## Tech Stack

- Java
- Spring Boot
- Spring Security + JWT
- PostgreSQL + PostGIS
- Spring Data JPA
- Flyway
- Maven
- Gemini API

## Core Features

- User authentication with role-based access.
- Order creation with idempotency support.
- Order status management with transition validation.
- Rider registration and live location updates.
- Nearby rider discovery using PostGIS.
- Background dispatch worker for rider offers.
- Transaction-safe rider assignment and capacity management.
- Payment webhook verification using HMAC-SHA256.
- Duplicate payment event protection.
- AI-powered customer support using actual order data.

## Project Structure

```text
com.tomato.live
├── auth
├── order
├── rider
├── dispatch
├── payment
├── tracking
├── support
├── config
└── common
```

## API Endpoints

| Method | Endpoint                                   | Description             |
| ------ | ------------------------------------------ | ----------------------- |
| POST   | `/api/auth/register`                       | Register user           |
| POST   | `/api/auth/login`                          | Login                   |
| POST   | `/api/orders`                              | Create order            |
| GET    | `/api/orders/{id}`                         | Get order               |
| POST   | `/api/orders/{id}/status`                  | Update order status     |
| POST   | `/api/riders/{id}/location`                | Update rider location   |
| GET    | `/api/riders/{id}/offers`                  | Get rider offers        |
| POST   | `/api/riders/{id}/offers/{offerId}/accept` | Accept offer            |
| POST   | `/api/payments/webhook`                    | Process payment webhook |
| POST   | `/api/support/ask`                         | Ask AI support          |
| GET    | `/api/orders/{id}/track`                   | Track order             |



`POST /api/eval/actors`

## Local Setup

### Requirements

- Java (matching the project's configured version)
- Maven
- PostgreSQL
- PostGIS

### Database

Create a PostgreSQL database named `tomato_live`.

Enable PostGIS:

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

### Environment Variables

Configure these variables before starting the application:

```env
DB_URL=jdbc:postgresql://localhost:5432/tomato_live
DB_USERNAME=postgres
DB_PASSWORD=your_database_password

JWT_SECRET=your_jwt_secret
PAYMENT_WEBHOOK_SECRET=your_payment_webhook_secret

GEMINI_API_KEY=your_gemini_api_key
```

See `.env.example` for the required variable names. Never commit actual credentials.

### Run the application

```bash
mvn spring-boot:run
```

The backend starts at:

`http://localhost:8080`

Flyway manages database migrations on startup.

## Deployment

The backend is deployed on Render.

**Live URL:** [https://tomato-live-backend-mxb5.onrender.com](https://tomato-live-backend-mxb5.onrender.com)

Health check:

[https://tomato-live-backend-mxb5.onrender.com/actuator/health](https://tomato-live-backend-mxb5.onrender.com/actuator/health)

Note: The free hosting service may sleep when inactive.

## Testing

API testing was performed using Postman.

| Area            | Test                                 |
| --------------- | ------------------------------------ |
| Authentication  | Registration and login               |
| Orders          | Creation and idempotency             |
| Order lifecycle | Valid and invalid status transitions |
| Rider           | Location updates                     |
| Dispatch        | Rider offers and acceptance          |
| Payments        | Webhook signature verification       |
| Support         | AI responses using order data        |

Update this table with the actual test results before submission.


## Feature Status

Update this section according to what has actually been implemented and verified.

- [x] Authentication and JWT
- [x] Order management
- [x] Idempotency support
- [x] Rider location management
- [x] Location-based rider discovery
- [x] Dispatch worker
- [x] Payment webhook verification
- [x] AI customer support
- [ ] End-to-end concurrency and load testing
- [ ] Full live tracking and ETA verification
- [ ] Evaluation endpoint verification

## AI Usage

AI tools were used as development assistance for:

- Understanding backend architecture and implementation choices.
- Debugging Spring Boot and database issues.
- Reviewing API behavior and validation.
- Understanding transaction handling and concurrency.
- Preparing and reviewing test cases.

The implementation and testing decisions were reviewed during development.

## What I Learned

Working on Tomato Live helped me understand how different backend components interact.

Some of the most important concepts I explored were database transactions, idempotency, atomic updates, race-condition prevention, HMAC signature verification, spatial queries with PostGIS, and asynchronous background processing.

The project is an attempt to build a practical backend system while learning how to make APIs reliable under real-world conditions.
