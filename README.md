# Bandit Game - Platform Core Backend - Team 1

A modular gaming platform backend that connects players, game developers, and a game store.

## Overview

This platform manages:

- **Game Registry** - Game registration, approval, and developer management
- **Player Management** - Profiles, achievements, game sessions, lobbies
- **Store** - Shopping basket and game purchases with Stripe integration
- **Player Libraries** - Game ownership and achievements tracking

## Tech Stack

- **Java 21**, **Spring Boot 3.5.6**
- **Gradle** (wrapper included)
- **Spring Modulith** (modular monolith)
- **PostgreSQL** (multi-schema)
- **RabbitMQ** (incl. `chess` vhost for external game)
- **Keycloak** (OAuth2 / JWT)
- **Stripe** (payments)
- **WebSockets (STOMP + SockJS)**

## Architecture

- **Domain-Driven Design**
- **Modular Monolith** using Spring Modulith
- **Hexagonal architecture** per bounded context
- Cross-module communication via **domain events**
- External games integrated via **RabbitMQ + Anti-Corruption Layer**

---

## Bounded contexts (Spring Modulith modules)

This codebase is organized as a modular monolith using Spring Modulith. The modules are declared via
`@ApplicationModule` on the root packages:

## 1. GameRegistry

- Owns the lifecycle of games submitted by developers (registration, approval/activation, disabling) and the canonical
  metadata for a game.

#### Key HTTP APIs:

- `POST /api/game-registry/games` (register a game; developer/admin)
- `GET /api/game-registry/games` (list all games; admin)
- `GET /api/game-registry/active` (public list of active games)
- `PUT /api/game-registry/games/{gameId}/status` (admin approval/disable)
- `GET /api/game-registry/my-games` (developer dashboard)

#### Publishes domain events

- When a game is approved/activated: publishes `GameApprovedStoreEvent` and `GameApprovedPlayerEvent`.
- When a game is disabled: publishes `GameDisabledStoreEvent`.
- When achievements are created/updated: publishes `GameAchievementsCreatedEvent`.

## 2. Player

Owns the player profile and player-centric features:

- player profiles
- friendships
- lobbies
- game sessions
- achievements (unlocking + progress)
- player library / wishlist / favourites
- player game statistics

#### Key HTTP APIs

- `GET/POST /api/players` (players)
- `POST /api/players/me/friends/**` (friendships)
- `POST/GET /api/lobbies/**` (lobby lifecycle)
- `POST/PUT /api/games/{gameId}/message-channels` (game message channel configuration)
- `POST /api/game-sessions/**` (callbacks / finishing sessions)

#### WebSockets

- STOMP/WebSocket endpoint: `/ws` (SockJS supported)
- Client → server: `/app/**` (e.g. `/app/lobbies/{lobbyId}`)
- Server → client: `/topic/**` (e.g. `/topic/lobbies/{lobbyId}`, `/topic/game-sessions/{matchId}`)

#### Reacts to domain events from other modules

- `GameApprovedPlayerEvent` → maintains a local projection/catalog of approved games used by library/wishlist/session
  creation.
- `GameAchievementsCreatedEvent` → syncs achievement definitions into the player achievement catalog.
- `PlayerGameBoughtEvent` (from store) → adds purchased games to the player’s library.

#### RabbitMQ consumers

- **Python/internal games**: listens to `${game.queues.platform-inbound}` on the default vhost (`/`) and translates
  `GAME_READY` / `GAME_ENDED` / `GAME_ERROR` into session + achievement updates and WebSocket notifications.
- **External chess game (ACL)**: consumes raw messages from the `chess` vhost and translates them into internal
  `GameMessage` events.

## 3. Store

Owns storefront and purchase flow:

- store catalog projection
- baskets
- payments (Stripe checkout session creation)
- Stripe webhooks

#### Key HTTP APIs

- `GET /api/store/games` and `GET /api/store/games/{gameId}` (public)
- `POST /api/store` and basket item operations under `/api/store/{basketId}/...` (player)
- `POST /api/payments/{basketId}/session` (player)
- `POST /api/webhooks/stripe` (Stripe webhook)

#### Reacts to domain events from other modules

- `GameApprovedStoreEvent` / `GameDisabledStoreEvent` → keeps store catalog in sync with the canonical game registry.

#### Publishes domain events

- On successful payment webhook (`checkout.session.completed`): publishes `PlayerGameBoughtEvent` so the Player module
  can update a player’s library.

## 4. Security

OAuth2 resource-server security configuration + role/authority mapping from Keycloak.

#### Key HTTP APIs

- `POST /api/me/role` (role selection; guarded by `@PreAuthorize`)
-

#### Notable runtime behavior

- Uses a custom JWT decoder that accepts multiple valid issuers (to support both `localhost` and docker-internal
  Keycloak hostnames).

- **`be.kdg.platform.platformcorebackend.common`** (OPEN module)

Shared cross-cutting utilities and infrastructure (events, RabbitMQ config, WebSocket config, etc.).

---

## How the app runs (runtime flow)

Entry point is `PlatformCoreBackendApplication`.

### Profiles

- Default profile is `dev` (`spring.profiles.active=dev`).
- Docker “live” stack runs with `SPRING_PROFILES_ACTIVE=live`.

### HTTP request flow

- Requests come in via Spring MVC controllers under `/api/**`.
- Authentication/authorization is handled via Spring Security OAuth2 resource server (JWT).
- Fine-grained authorization is mainly done with `@PreAuthorize` at controller/use-case level.
- Some endpoints are explicitly public (see `SecurityConfig`), including:
    - `/api/store/games/**`
    - `/api/players/**`
    - `/api/game-sessions/**`
    - `/ws/**`

### WebSockets

- STOMP endpoint is `/ws`.
- WebSocket authentication is done by `JwtStompChannelInterceptor` which expects an `Authorization: Bearer <token>`
  header on CONNECT/SEND.

### Cross-module communication

- Inside the monolith, modules communicate via Spring application events (Spring Modulith style): e.g. Game Registry
  publishes approval/achievement events, Store publishes purchase events.

### RabbitMQ integration

- The platform consumes game events from RabbitMQ for:
    - internal/Python games on the default vhost (`/`)
    - the external chess game on the `chess` vhost via an Anti-Corruption Layer listener
- RabbitMQ virtual hosts/users/exchanges/queues are provisioned in Docker via `infrastructure/definitions.json`.

---

## Prerequisites

- Java 21
- Docker + Docker Compose (for local infrastructure)

---

## Environment files

This repo uses two different `.env` files depending on how you run it:

- Backend local run
    - Copy `./.env.example` to `./.env`
    - Loaded by the app via `spring-dotenv`


- **Docker Compose stack (`infrastructure/*.yaml`)**
    - Copy `./infrastructure/.env.example` to `./infrastructure/.env`

---

## Run locally (recommended for development)

This runs PostgreSQL + Keycloak + RabbitMQ in Docker, and the backend via Gradle.

1. **Create backend `.env`**

   ```bash
   cp .env.example .env
   ```

2. **Create infrastructure `.env`**

   ```bash
   cp infrastructure/.env.example infrastructure/.env
   ```

3. **Start local infrastructure (dev)**

   ```bash
   docker compose --env-file infrastructure/.env -f infrastructure/docker-compose-dev.yaml up -d
   ```

4. **Run the backend**

   ```bash
   ./gradlew bootRun
   ```

The application runs on port **6969** and uses the `dev` profile by default (`spring.profiles.active=dev`).

## Run the full Docker stack (live profile)

This uses prebuilt images configured in `infrastructure/.env` (backend + frontend images), and runs the backend with
`SPRING_PROFILES_ACTIVE=live`.

 ```bash
 docker compose --env-file infrastructure/.env -f infrastructure/docker-compose.yaml up -d
 ```

## Services / URLs (local dev)

- **Backend API**: http://localhost:6969
- **PostgreSQL (dev)**: `localhost:5444` (from `infrastructure/docker-compose-dev.yaml`)
- **Keycloak (dev)**: http://localhost:**8180**
- **MySQL (Keycloak DB)**: `localhost:3307`
- **RabbitMQ Management**: http://localhost:15672

---

## Database initialization

When you start Postgres via the dev compose file, it runs:

- `infrastructure/init-scripts/sql/01-create-schemas.sql`

The live stack uses:

- `infrastructure/init-scripts/sql-live/01-init-schemas.sql` (adds an extra `telemetry` schema)

## External game integration (Chess)

There is an external chess game stack under `infrastructure/external-game/`.

- It publishes game events to RabbitMQ on the **`chess` vhost**.
- RabbitMQ docker setup loads `infrastructure/definitions.json` to provision the `chess` vhost, exchange
  `gameExchange`, and queue `chess.to-platform`.

To run the chess stack, follow:

- `infrastructure/external-game/README.md`

## Tests

 ```bash
   ./gradlew test
 ```