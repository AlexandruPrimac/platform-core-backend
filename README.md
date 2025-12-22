# Platform Core Backend

A modular gaming platform backend that connects players, game developers, and a game store.

## Overview

This platform manages:
- **Game Registry** - Game registration, approval, and developer management
- **Player Management** - Profiles, achievements, game sessions, and lobbies
- **Store** - Shopping basket and game purchases with Stripe integration
- **Player Libraries** - Game ownership and achievements tracking

## Tech Stack

- **Java 21** with Spring Boot 3.5.6
- **Spring Modulith** - Modular monolith architecture
- **PostgreSQL** - Primary database
- **RabbitMQ** - Message broker for event-driven communication
- **Keycloak** - Identity and access management (OAuth2/JWT)
- **Stripe** - Payment processing
- **WebSockets** - Real-time communication

## Architecture

The project follows Domain-Driven Design with a modular monolith structure. Each bounded context (gameRegistry, player, store) uses hexagonal architecture with clear separation between domain logic, application services, and adapters.

## Prerequisites

- Java 21
- Docker and Docker Compose
- Gradle

## Getting Started

1. **Set up environment variables**
   ```bash
   cp .env.example .env
   ```
   Configure your Stripe keys and other secrets in `.env`

2. **Start infrastructure services**
   ```bash
   docker-compose up -d
   ```
   This starts PostgreSQL (port 5444), Keycloak (port 8080), and RabbitMQ (port 5672)

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```
   Application runs on port 6969

## Services

- **Application**: http://localhost:6969
- **Keycloak**: http://localhost:8080
- **RabbitMQ Management**: http://localhost:15672

## Testing

```bash
./gradlew test
```

The project uses TestContainers for integration testing with PostgreSQL and RabbitMQ.
