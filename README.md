# VTES Engine & Distributed Platform

*Vampire: The Eternal Struggle* (VTES) rules engine, card library, and horizontally scalable Quarkus microservices platform implemented in Java 24.

---

## Overview & Architecture

This repository is organized as a Maven multi-module platform (`net.vekn:vtes-parent`) separating the pure Java rules engine (`vtes-engine`) from the distributed Quarkus `3.29.2` runtime services (`vtes-registry`, `vtes-backend`, and planned `vtes-frontend`) communicating via shared wire DTOs (`vtes-protocol`).

```mermaid
flowchart LR
    Client["Client (Browser / Desktop / Mobile)"] <-->|"WebSocket JSON (/ws)"| FE["vtes-frontend (Planned)"]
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
| `vtes-protocol` | **Implemented** | Shared Java 24 immutable record DTOs for service registration (`BackendInstanceRegistration`, `FrontendInstanceRegistration`), routing/fencing (`PlayerRegistrationRequest`, `PlayerRoute`, `ClaimGameRequest`, `GameRoute`, `LeaseRenewalRequest`), messaging (`InboundMessageEnvelope`, `OutboundMessageEnvelope`), lifecycle (`CreateGameRequest`/`Response`, `SubscribeGameRequest`, `ErrorResponse`), and WebSocket frame types (`WsFrameTypes`). |
| `vtes-registry` | **Implemented** | Quarkus `3.29.2` REST + Scheduler directory service (`/api/v1/registry/**`): `RegistryStore` / `InMemoryRegistryStore`, instance heartbeats, least-loaded backend game placement, monotonic epoch fencing (`connectionEpoch`, `leaseEpoch`), GraalVM reflection registration, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-backend` | **In progress** (core implemented; REST & Dockerfiles next) | Quarkus `3.29.2` stateful game host: `GameStore` / `InMemoryGameStore`, `BackendClusterClient` / `HttpBackendClusterClient`, and `GameManager` (per-game locks, lease-fenced snapshot saves, flush-after-save outbound dispatch, lazy reconstitution). Pending: `BackendResource` (`/api/v1/backend/**`), `FileGameStore`, reflection registration, and Dockerfiles. |
| `vtes-frontend` | **Planned** | Quarkus WebSockets + REST gateway: client session tracking (`Map<UUID, WebSocketConnection>`), player registration & duplicate-socket epoch superseding, `InboundGameMessage` forwarding with stale-route retry, and `/api/v1/frontend/deliver` push endpoint. |

---

## Tech Stack & Requirements

- **Language:** Java 24 (JDK 24); GraalVM Community Edition 24 (`native-image`) for native builds
- **Build System:** Apache Maven 3.9+ (`vtes-parent` aggregator)
- **Microservice Framework:** Quarkus `3.29.2` (REST Jackson, Scheduler, Undertow / REST Client)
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

# Run full test suite across all implemented modules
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

[docker/docker-compose.yml](docker/docker-compose.yml) defines a multi-instance local test cluster on a dedicated `vtes-net` bridge network with a shared `vtes-game-store` volume (`/var/lib/vtes/games`) for testing placement, duplicate-socket superseding, split-brain lease fencing, and backend reconstitution:

| Service | Host Port | Container Port | Role & Key Environment Variables |
| :--- | :--- | :--- | :--- |
| `vtes-registry` | `8081` | `8080` | Routing directory (`VTES_REGISTRY_DEFAULT_GAME_LEASE_TTL_MS=30000`, `VTES_REGISTRY_DEFAULT_PLAYER_TTL_MS=60000`, `VTES_REGISTRY_SWEEP_INTERVAL_MS=5000`) |
| `vtes-backend-1` | `8082` | `8080` | Backend node 1 (`VTES_BACKEND_INSTANCE_ID=backend-1`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-backend-2` | `8083` | `8080` | Backend node 2 (`VTES_BACKEND_INSTANCE_ID=backend-2`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-frontend-1` | `8080` | `8080` | WebSocket gateway 1 (`VTES_FRONTEND_INSTANCE_ID=frontend-1`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |
| `vtes-frontend-2` | `8084` | `8080` | WebSocket gateway 2 (`VTES_FRONTEND_INSTANCE_ID=frontend-2`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |

Run from the repository root:

```bash
# Native container mode (default: src/main/docker/Dockerfile.native)
mvn package -Pnative -DskipTests
docker compose -f docker/docker-compose.yml up --build

# JVM container mode (fast local iteration)
mvn package -DskipTests
VTES_DOCKERFILE=src/main/docker/Dockerfile.jvm docker compose -f docker/docker-compose.yml up --build
```

> **Current Stack Readiness:** `vtes-registry` already ships REST endpoints and Dockerfiles. Completing `vtes-backend` REST/Dockerfiles and implementing `vtes-frontend` is required before bringing up all five Compose services together.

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

The repository currently includes **502 automated tests** across all four implemented modules:

| Module | Test Count | Highlighted Coverage |
| :--- | :--- | :--- |
| `vtes-engine` | 493 | Rules engine, serialization/dirty tracking, views, actions, blocking, political referendums, combat loops, triggers, standard cards, polymorphic `InboundGameMessage` & `GameStateMessage` JSON codecs |
| `vtes-protocol` | 4 | JSON round-trip serialization of registry & messaging protocol DTOs |
| `vtes-registry` | 3 | `InMemoryRegistryStore` TTL/epoch fencing and `@QuarkusTest` `RegistryResource` HTTP endpoints |
| `vtes-backend` | 2 | `InMemoryGameStore` lease fencing and `GameManager` creation/message-drain/dispatch flows |

---

## Project Structure & Design Documentation

```text
.
├── pom.xml                                     # Parent Maven POM (net.vekn:vtes-parent)
├── AGENTS.md                                   # Repository rules, architecture & coding directives
├── README.md                                   # Project overview and usage
├── .dockerignore                               # Docker build context exclusions
├── docker/
│   └── docker-compose.yml                      # 5-service local multi-instance test topology
├── docs/                                       # Architecture & game-rule design specifications
│   ├── microservices-architecture.md           # Distributed platform, protocol & native build design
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
├── vtes-protocol/                              # Shared wire protocol records & envelopes
│   ├── pom.xml
│   └── src/{main,test}/java/net/vekn/vtes/protocol/...
├── vtes-registry/                              # Quarkus REST directory & lease registry service
│   ├── pom.xml
│   └── src/{main,test}/...
├── vtes-backend/                               # Quarkus game-hosting backend service (REST pending)
│   ├── pom.xml
│   └── src/{main,test}/...
└── vtes-frontend/                              # WebSocket client gateway service (planned)
```

---

## License

`TODO:` Specify open-source or proprietary license.
