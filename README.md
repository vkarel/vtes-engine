# VTES Engine & Distributed Platform

*Vampire: The Eternal Struggle* (VTES) rules engine, card library, and horizontally scalable Quarkus native microservices platform implemented in Java 24.

---

## Overview & Architecture

This repository is organized as a Maven multi-module platform (`net.vekn:vtes-parent`) separating the pure Java rules engine (`vtes-engine`) from three Quarkus `3.29.2` native microservices (`vtes-registry`, `vtes-backend`, `vtes-frontend`) communicating via shared wire DTOs (`vtes-protocol`).

```mermaid
flowchart LR
    Client["Client (Browser / Desktop / Mobile)"] <-->|"WebSocket JSON (/ws)"| FE["vtes-frontend (Quarkus Native)"]
    FE <-->|"REST: register player, claim/lookup game"| REG["vtes-registry (Quarkus Native)"]
    BE <-->|"REST: heartbeat, lease, lookup player"| REG
    FE -->|"REST POST: InboundGameMessage / subscribe"| BE["vtes-backend (Quarkus Native)"]
    BE -->|"REST POST: OutboundGameMessage"| FE
    BE <-->|"Save / Load JSON Snapshot"| STORE["GameStore (In-Memory / File)"]
```

### Design Principles
- **Engine Purity (`vtes-engine`)**: Zero Quarkus, HTTP, or WebSocket dependencies; models rules via an immutable-style `Entity` attribute map, view projections (`GameView`, `PlayerView`, `MinionView`, `CardView`, `ActionView`, `CombatView`, `ReferendumView`), fluent builders, and a deterministic event queue.
- **Full Snapshot Serialization**: Complete game state persists via `Game.toJson(...)` and reconstitutes cleanly via `Game.fromJson(...)` + `reconcile()`, enabling backend failover and lazy game reconstitution.
- **Client Redaction & Polymorphic Messaging**: `ClientStateSerializer` projects fog-of-war / spectator-redacted `ClientGameUpdate` payloads (`ALL` and `DIRTY` modes, including `activePlayerId` and `impulsePlayerId`), while `GameMessage` (`InboundGameMessage` / `OutboundGameMessage`) provides polymorphic Jackson serialization.
- **Native-Friendly Service Isolation**: `vtes-registry` and `vtes-frontend` depend only on `vtes-protocol` (keeping GraalVM native binaries small), leaving card definitions and rules inside `vtes-engine` / `vtes-backend`.

---

## Module Status

| Module | Status | Description & Key Components |
| :--- | :--- | :--- |
| `vtes-engine` | **Implemented** (active rules & card expansion) | Pure Java 24 VTES rules library: card repository ([KRCG JSON](https://static.krcg.org/data/vtes.json) compatible), deck validator, entity-attribute views, event queue, actions, blocking, political actions & referendums, combat (maneuvers, strikes, damage prevention, presses), triggers, client state serialization, and polymorphic Jackson `GameMessage` contracts. |
| `vtes-protocol` | **Implemented** | Shared Java 24 immutable record DTOs for service registration (`BackendInstanceRegistration`, `FrontendInstanceRegistration`), routing/fencing (`PlayerRegistrationRequest`, `PlayerRoute`, `ClaimGameRequest`, `GameRoute`, `LeaseRenewalRequest`), messaging (`InboundMessageEnvelope`, `OutboundMessageEnvelope`), lifecycle (`CreateGameRequest`/`Response`, `SubscribeGameRequest`, `ErrorResponse`), WebSocket frame constants (`WsFrameTypes`), and correlation/MDC constants (`TraceHeaders`). |
| `vtes-registry` | **Implemented** | Quarkus `3.29.2` REST + Scheduler directory service (`/api/v1/registry/**`): `RegistryStore` / `InMemoryRegistryStore`, instance heartbeats, least-loaded backend game placement, monotonic epoch fencing (`connectionEpoch`, `leaseEpoch`), OpenTelemetry + Micrometer (`/q/metrics`) + `RegistryCorrelationFilter`, `ProtocolReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-backend` | **Implemented** | Quarkus `3.29.2` stateful game host (`/api/v1/backend/**`): `GameStore` (`InMemoryGameStore` + file-locked `FileGameStore`), `GameStoreProducer`, `BackendClusterClient` / `HttpBackendClusterClient`, `GameManager` (per-game locks, lease-fenced snapshot saves, flush-after-save outbound dispatch, lazy reconstitution), OpenTelemetry + Micrometer (`/q/metrics`) + `BackendCorrelationFilter`, `BackendReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-frontend` | **Implemented** | Quarkus `3.29.2` Vert.x WebSocket + REST gateway (`/ws`, `/api/v1/frontend/**`): `FrontendWebSocketRouter`, `FrontendSessionManager` (register-before-subscribe, duplicate-socket local/remote epoch superseding, `PING`/`PONG`, stale-backend retry, `deliver`), `FrontendCorrelationFilter`, `HttpFrontendClusterClient` trace propagation, OpenTelemetry `ws.frame` spans + Micrometer (`/q/metrics`), `FrontendReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |

---

## Observability (Tracing, Logging & Metrics)

All three microservices implement unified distributed tracing, correlation logging, and Prometheus metrics:
- **End-to-End Correlation & Distributed Tracing**: Every client frame and inter-service HTTP call propagates `X-Correlation-Id` ([TraceHeaders](vtes-protocol/src/main/java/net/vekn/vtes/protocol/TraceHeaders.java)) alongside W3C `traceparent` / `tracestate` via Quarkus OpenTelemetry across `vtes-frontend` &rarr; `vtes-registry` &rarr; `vtes-backend` &rarr; `vtes-frontend`.
- **Structured MDC Console Format**: Every log line binds `[corr=%X{correlationId} trace=%X{traceId} span=%X{spanId} game=%X{gameId} player=%X{playerId}]`, cleaned up after request/frame completion. Never logs secrets, tokens, or hidden private card hands.
- **Prometheus Metrics (`/q/metrics`)**:
  - `vtes-registry`: `vtes_registry_backends_active`, `vtes_registry_frontends_active`, `vtes_registry_players_active`, `vtes_registry_games_active`, `vtes_registry_claims_total`, `vtes_registry_player_registrations_total`, `vtes_registry_lease_conflicts_total`
  - `vtes-backend`: `vtes_backend_games_active`, `vtes_backend_games_created_total`, `vtes_backend_messages_total`, `vtes_backend_message_duration_seconds`, `vtes_backend_reconstitutions_total`, `vtes_backend_lease_fences_total`, `vtes_backend_outbound_deliveries_total`
  - `vtes-frontend`: `vtes_frontend_sessions_active`, `vtes_frontend_ws_frames_in_total`, `vtes_frontend_ws_frames_out_total`, `vtes_frontend_route_retries_total`, `vtes_frontend_forward_duration_seconds`

---

## Tech Stack & Requirements

- **Language:** Java 24 (JDK 24); GraalVM Community Edition 24 (`native-image`) for native builds
- **Build System:** Apache Maven 3.9+ (`vtes-parent` aggregator)
- **Microservice Framework:** Quarkus `3.29.2` (REST Jackson, Vert.x HTTP WebSockets, OpenTelemetry, Micrometer/Prometheus)
- **Core Libraries:**
  - [Google Guava](https://github.com/google/guava) `33.4.0-jre`
  - [Jackson](https://github.com/FasterXML/jackson) `2.21.2`
  - [Project Lombok](https://projectlombok.org/) `1.18.42`
  - [SLF4J](https://www.slf4j.org/) `2.0.17` (`logback-classic` `1.5.18` in `vtes-engine` `test` scope; JBoss LogManager in Quarkus services)
- **Testing:** JUnit 5 (`5.13.4`), Mockito (`5.21.0`), AssertJ (`3.27.3`), Quarkus Test (`@QuarkusTest`)
- **Containers (Optional):** Docker & Docker Compose v2

---

## Build & Test Commands

```bash
# Compile all modules
mvn clean compile

# Run full test suite across all 5 modules
mvn test

# Package JAR artifacts across all modules
mvn clean package

# Verify full Maven lifecycle
mvn clean verify

# Run tests for a single module (example: rules engine)
mvn -pl vtes-engine test

# Build Quarkus GraalVM native executables (requires GraalVM 24 / GRAALVM_HOME)
mvn package -Pnative -DskipTests
```

---

## Local Multi-Instance Testing Environment (`docker/docker-compose.yml`)

[docker/docker-compose.yml](docker/docker-compose.yml) defines a multi-instance local test cluster on a dedicated `vtes-net` bridge network with a shared `vtes-game-store` volume (`/var/lib/vtes/games`) for testing placement, duplicate-socket superseding, split-brain lease fencing, backend reconstitution, and end-to-end observability:

| Service | Host Port | Container Port | Role & Key Environment Variables |
| :--- | :--- | :--- | :--- |
| `vtes-registry` | `8081` | `8080` | Routing directory (`VTES_REGISTRY_DEFAULT_GAME_LEASE_TTL_MS=30000`, `VTES_REGISTRY_DEFAULT_PLAYER_TTL_MS=60000`, `VTES_REGISTRY_SWEEP_INTERVAL_MS=5000`) |
| `vtes-backend-1` | `8082` | `8080` | Backend node 1 (`VTES_BACKEND_INSTANCE_ID=backend-1`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-backend-2` | `8083` | `8080` | Backend node 2 (`VTES_BACKEND_INSTANCE_ID=backend-2`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-frontend-1` | `8080` | `8080` | WebSocket gateway 1 (`VTES_FRONTEND_INSTANCE_ID=frontend-1`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |
| `vtes-frontend-2` | `8084` | `8080` | WebSocket gateway 2 (`VTES_FRONTEND_INSTANCE_ID=frontend-2`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |
| `otel-lgtm` *(optional)* | `3000`, `4317`, `4318` | `3000`, `4317`, `4318` | Optional Grafana OpenTelemetry UI + OTLP receiver enabled via `--profile observability` |

Run from the repository root:

```bash
# Native container mode (default: src/main/docker/Dockerfile.native)
mvn package -Pnative -DskipTests
docker compose -f docker/docker-compose.yml up --build

# Self-contained multi-stage native Docker build (no local GraalVM/Maven needed)
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-registry -t vtes-registry:native .
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-backend -t vtes-backend:native .
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-frontend -t vtes-frontend:native .

# JVM container mode (fast local iteration)
mvn package -DskipTests
VTES_DOCKERFILE=src/main/docker/Dockerfile.jvm docker compose -f docker/docker-compose.yml up --build

# Enable optional Grafana OTLP observability UI (http://localhost:3000)
VTES_OTEL_TRACES_EXPORTER=otlp docker compose -f docker/docker-compose.yml --profile observability up --build
```

---

## Programmatic Rules Engine Usage

`vtes-engine` can still be embedded directly as a standalone Java library:

```java
import java.util.UUID;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.views.Views;

var cards = StandardCards.create();
var environment = Environment.builder()
        .cards(cards)
        .views(Views.instance())
        .gameActionDefinitions(StandardGameActions.create(cards))
        .build();

UUID gameId = UUID.randomUUID();
Game game = new Game.Builder()
        .environment(environment)
        .id(gameId)
        .build();

while (game.handleEvent()) {
    // Drain engine event queue
}
```

---

## Tests

The repository includes **508 automated tests** across all five modules:

| Module | Test Count | Highlighted Coverage |
| :--- | :--- | :--- |
| `vtes-engine` | 493 | Rules engine, serialization/dirty tracking, views, actions, blocking, political referendums, combat loops, triggers, standard cards, polymorphic `InboundGameMessage` & `GameStateMessage` JSON codecs |
| `vtes-protocol` | 6 | JSON round-trip serialization of registry/messaging DTOs and `TraceHeaders` correlation normalization |
| `vtes-registry` | 3 | `InMemoryRegistryStore` TTL/epoch fencing and `@QuarkusTest` `RegistryResource` HTTP, `X-Correlation-Id`, & `/q/metrics` |
| `vtes-backend` | 4 | `InMemoryGameStore`, `FileGameStore` file-locked persistence, `GameManager`, `@QuarkusTest` `BackendResource`, OTel/MDC propagation, & `/q/metrics` |
| `vtes-frontend` | 2 | `FrontendSessionManager` session superseding/stale-route retry and `@QuarkusTest` live `/ws` + REST `/deliver` + OTel/MDC + `/q/metrics` |

---

## Project Structure & Design Documentation

```text
.
├── pom.xml                                     # Parent Maven POM (net.vekn:vtes-parent)
├── AGENTS.md                                   # Repository rules, architecture & coding directives
├── README.md                                   # Project overview and usage
├── .dockerignore                               # Docker build context exclusions
├── docker/
│   ├── docker-compose.yml                      # 5-service + optional otel-lgtm local test topology
│   └── Dockerfile.multistage-native            # Self-contained GraalVM 24 multi-stage native build
├── docs/                                       # Architecture & game-rule design specifications
│   ├── microservices-architecture.md           # Distributed platform, protocol, observability & native design
│   ├── client-serialization-design.md          # Client state projection & redaction contract
│   ├── action-design.md                        # Action & block resolution specification
│   ├── combat-design.md                        # Combat steps, maneuvers, strikes, prevention & press
│   ├── political-action-design.md              # Referendum & voting mechanics
│   ├── draw-and-discard-design.md              # Draw-to-hand-size & discard flows
│   ├── game-action-and-effect-design.md        # GameAction & ActionEffect model
│   ├── possible-actions-and-mandatory-rules-design.md
│   ├── triggers-design.md                      # Reactive trigger framework
│   ├── cleanup-and-refactoring-plan.md         # Engineering notes & refactoring status
│   └── requirements_roadmap.md                 # Card requirements & rules roadmap
├── vtes-engine/                                # Pure Java 24 rules engine module
│   ├── pom.xml
│   └── src/{main,test}/...
├── vtes-protocol/                              # Shared wire protocol records, envelopes & TraceHeaders
│   ├── pom.xml
│   └── src/{main,test}/java/net/vekn/vtes/protocol/...
├── vtes-registry/                              # Quarkus REST directory & lease registry service
│   ├── pom.xml
│   └── src/{main,main/docker,test}/...
├── vtes-backend/                               # Quarkus game-hosting backend service
│   ├── pom.xml
│   └── src/{main,main/docker,test}/...
└── vtes-frontend/                              # Quarkus Vert.x WebSocket & REST gateway service
    ├── pom.xml
    └── src/{main,main/docker,test}/...
```

---

## License

`TODO:` Specify open-source or proprietary license.
