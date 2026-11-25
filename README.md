# DerivaX — Options & Derivatives Trading Platform

An educational Java/Spring Boot backend for options contracts, pricing, simulated trading and risk analytics.

## Current milestone: DVX-001

This repository contains the initial application skeleton, an application entry point and a Spring Boot context-loading test. Pricing, trade endpoints and database persistence are **not implemented yet**.

## Requirements

- Java 25 (LTS)
- Apache Maven 3.9+ (install separately; Maven Wrapper is not included)

## Run

```bash
mvn test
mvn spring-boot:run
```

The app runs at `http://localhost:8080`. A 404 at `/` is expected until an API endpoint is implemented.

## Package layout

- `domain` — option contracts and value objects
- `pricing` — payoff and pricing algorithms
- `api` — REST controllers and DTOs
- `marketdata` — simulated underlying prices
- `trading` — simulated trades and positions
- `risk` — Greeks and portfolio exposures

## Next ticket: DVX-002

Implement European call/put option domain models, expiry payoff calculations, and JUnit tests.

> Educational simulation only; no real trading or brokerage connectivity.
