# Tomato Live — Backend

A backend system for managing food orders and rider delivery in a single city.

I built this project to understand how real backend systems handle order processing, payment verification, rider assignment, and concurrent requests.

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


The goal was not just to create CRUD APIs. I wanted to work on backend problems like duplicate requests, database transactions, race conditions, asynchronous processing, payment verification, and location-based rider assignment.

This project is my attempt to understand how these pieces work together in a real backend application.
