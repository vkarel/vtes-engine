# VTES Engine & Distributed Platform

*Vampire: The Eternal Struggle* (VTES) rules engine, card library, horizontally scalable Quarkus native microservices platform (Java 24), and React/Redux/PixiJS web client (`vtes-web-client`).

---

## Overview & Architecture

This repository combines a Maven multi-module Java platform (`net.vekn:vtes-parent`) — separating the pure Java rules engine (`vtes-engine`) from three Quarkus `3.29.2` native microservices (`vtes-registry`, `vtes-backend`, `vtes-frontend`) communicating via shared wire DTOs (`vtes-protocol`) — with a TypeScript/React web frontend (`vtes-web-client`).

```mermaid
flowchart LR
    Client["vtes-web-client (React / Redux / PixiJS + Nginx)"] <-->|"WebSocket JSON (/ws)"| FE["vtes-frontend (Quarkus Native)"]
    Client -.->|"GET vtes.json & card images"| KRCG["KRCG Card Catalog CDN"]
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
- **Browser Table & Catalog Separation (`vtes-web-client`)**: Redux Toolkit synchronizes server `GAME_STATE` (`ALL` / `DIRTY`) deltas and prompt state over WebSocket (`wsMiddleware`), PixiJS renders the interactive 2D table surface, and `cardsSlice` loads static card metadata and image URLs from KRCG JSON.

---

## Module Status

| Module | Status | Description & Key Components |
| :--- | :--- | :--- |
| `vtes-engine` | **Implemented** (First Blood & 2-Player complete) | Pure Java 24 VTES rules library: card repository ([KRCG JSON](https://static.krcg.org/data/vtes.json) compatible), deck validator, entity-attribute views, event queue, actions, blocking, political actions & referendums, combat (maneuvers, strikes, damage prevention, presses), triggers, client state serialization, polymorphic Jackson `GameMessage` contracts, and 100% of **First Blood** (`109` cards) + **VEKN 2-Player Format** (`311` cards: `198` library + `113` crypt). |
| `vtes-protocol` | **Implemented** | Shared Java 24 immutable record DTOs for service registration (`BackendInstanceRegistration`, `FrontendInstanceRegistration`), routing/fencing (`PlayerRegistrationRequest`, `PlayerRoute`, `ClaimGameRequest`, `GameRoute`, `LeaseRenewalRequest`), messaging (`InboundMessageEnvelope`, `OutboundMessageEnvelope`), lifecycle (`CreateGameRequest`/`Response`, `SubscribeGameRequest`, `ErrorResponse`), WebSocket frame constants (`WsFrameTypes`), and correlation/MDC constants (`TraceHeaders`). |
| `vtes-registry` | **Implemented** | Quarkus `3.29.2` REST + Scheduler directory service (`/api/v1/registry/**`): `RegistryStore` / `InMemoryRegistryStore`, instance heartbeats, least-loaded backend game placement, monotonic epoch fencing (`connectionEpoch`, `leaseEpoch`), OpenTelemetry + Micrometer (`/q/metrics`) + `RegistryCorrelationFilter`, `ProtocolReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-backend` | **Implemented** | Quarkus `3.29.2` stateful game host (`/api/v1/backend/**`): `GameStore` (`InMemoryGameStore` + file-locked `FileGameStore`), `GameStoreProducer`, `BackendClusterClient` / `HttpBackendClusterClient`, `GameManager` (per-game locks, lease-fenced snapshot saves, flush-after-save outbound dispatch, lazy reconstitution), `GameLobbyManager` + `VdbDeckResolver` (multi-player pre-game lobby + `vdb.im` deck import validated via `StandardDeckValidator`), OpenTelemetry + Micrometer (`/q/metrics`) + `BackendCorrelationFilter`, `BackendReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-frontend` | **Implemented** | Quarkus `3.29.2` Vert.x WebSocket + REST gateway (`/ws`, `/api/v1/frontend/**`): `FrontendWebSocketRouter`, `FrontendSessionManager` (register-before-subscribe, duplicate-socket local/remote epoch superseding, `PING`/`PONG`, stale-backend retry, `deliver`), `FrontendResource` (including `/api/v1/frontend/lobbies/**` registry-routed proxy endpoints), `FrontendCorrelationFilter`, `HttpFrontendClusterClient` trace propagation, OpenTelemetry `ws.frame` spans + Micrometer (`/q/metrics`), `FrontendReflectionConfig`, and `Dockerfile.native`, `Dockerfile.native-micro`, and `Dockerfile.jvm`. |
| `vtes-web-client` | **Implemented** (basic lobby & table UI) | React 19 + TypeScript + Redux Toolkit + PixiJS `8.x` browser client: `lobbySlice` & `LobbyPanel` (create/join rooms, per-player `vdb.im` deck validation, host start & auto-connect), `gameSlice` (`ALL`/`DIRTY` state merge & prompts), `wsMiddleware` (`/ws` connect, `SUBSCRIBE_GAME`/`SUBMIT_INPUT`, `PING`/`PONG`), `cardsSlice` (KRCG `vtes.json` catalog & image URL lookup), `PixiTableCanvas`, `ConnectionBar`, `ActionPanel`, plus multi-stage `Dockerfile` (`node:22-alpine` &rarr; `nginx:1.27-alpine`) and `nginx.conf` (`/api/` + `/ws` proxy & `/healthz`). |

---

## Observability (Tracing, Logging & Metrics)

All three microservices implement unified distributed tracing, correlation logging, and Prometheus metrics:
- **End-to-End Correlation & Distributed Tracing**: Every client frame and inter-service HTTP call propagates `X-Correlation-Id` ([TraceHeaders](vtes-protocol/src/main/java/net/vekn/vtes/protocol/TraceHeaders.java)) alongside W3C `traceparent` / `tracestate` via Quarkus OpenTelemetry across `vtes-frontend` &rarr; `vtes-registry` &rarr; `vtes-backend` &rarr; `vtes-frontend`.
- **Structured MDC Console Format**: Every log line binds `[corr=%X{correlationId} trace=%X{traceId} span=%X{spanId} game=%X{gameId} player=%X{playerId}]`, cleaned up after request/frame completion. Never logs secrets, tokens, or hidden private card hands.
- **Prometheus Metrics (`/q/metrics`) & Compose Scraping**:
  - [docker/prometheus.yaml](docker/prometheus.yaml) (mounted into `otel-lgtm` at `/otel-lgtm/prometheus.yaml`) configures Prometheus to scrape `/q/metrics` every `10s` across `vtes-registry`, `vtes-backend-1`, `vtes-backend-2`, `vtes-frontend-1`, and `vtes-frontend-2`. Inspect scrape status at `http://localhost:9090/targets`.
  - `vtes-registry`: `vtes_registry_backends_active`, `vtes_registry_frontends_active`, `vtes_registry_players_active`, `vtes_registry_games_active`, `vtes_registry_claims_total`, `vtes_registry_player_registrations_total`, `vtes_registry_lease_conflicts_total`
  - `vtes-backend`: `vtes_backend_games_active`, `vtes_backend_games_created_total`, `vtes_backend_messages_total`, `vtes_backend_message_duration_seconds`, `vtes_backend_reconstitutions_total`, `vtes_backend_lease_fences_total`, `vtes_backend_outbound_deliveries_total`
  - `vtes-frontend`: `vtes_frontend_sessions_active`, `vtes_frontend_ws_frames_in_total`, `vtes_frontend_ws_frames_out_total`, `vtes_frontend_route_retries_total`, `vtes_frontend_forward_duration_seconds`

---

## Tech Stack & Requirements

- **Backend & Engine:**
  - Java 24 (JDK 24); GraalVM Community Edition 24 (`native-image`) for native builds
  - Apache Maven 3.9+ (`vtes-parent` aggregator)
  - Quarkus `3.29.2` (REST Jackson, Vert.x HTTP WebSockets, OpenTelemetry, Micrometer/Prometheus)
  - [Google Guava](https://github.com/google/guava) `33.4.0-jre`, [Jackson](https://github.com/FasterXML/jackson) `2.21.2`, [Project Lombok](https://projectlombok.org/) `1.18.42`, [SLF4J](https://www.slf4j.org/) `2.0.17`
  - Testing: JUnit 5 (`5.13.4`), Mockito (`5.21.0`), AssertJ (`3.27.3`), Quarkus Test (`@QuarkusTest`)
- **Web Client (`vtes-web-client`):**
  - React `19.x`, TypeScript `5.x`, Redux Toolkit (`@reduxjs/toolkit`), PixiJS `8.x`
  - Build & Test: Node.js 22+, Vite `6.x`, Vitest `3.x`, served in Docker via `nginx:1.27-alpine`
- **Containers (Optional):** Docker & Docker Compose v2

---

## Build & Test Commands

```bash
# Compile all Java/Maven modules
mvn clean compile

# Run full Java/Quarkus test suite (846 tests across 5 modules)
mvn test

# Package JAR artifacts across all Maven modules
mvn clean package

# Verify full Maven lifecycle
mvn clean verify

# Run tests for a single Maven module (example: rules engine)
mvn -pl vtes-engine test

# Build Quarkus GraalVM native executables (requires GraalVM 24 / GRAALVM_HOME)
mvn package -Pnative -DskipTests

# Web client (install, typecheck, test, production build, local Vite dev server)
npm --prefix vtes-web-client install
npm --prefix vtes-web-client run typecheck
npm --prefix vtes-web-client test
npm --prefix vtes-web-client run build
npm --prefix vtes-web-client run dev
```

---

## Local Multi-Instance Testing Environment (`docker/docker-compose.yml`)

[docker/docker-compose.yml](docker/docker-compose.yml) defines a multi-instance local test cluster on a dedicated `vtes-net` bridge network with a shared `vtes-game-store` volume (`/var/lib/vtes/games`) for testing placement, duplicate-socket superseding, split-brain lease fencing, backend reconstitution, browser UI interaction, and end-to-end observability:

| Service | Host Port | Container Port | Role & Key Environment Variables |
| :--- | :--- | :--- | :--- |
| `vtes-registry` | `8081` | `8080` | Routing directory (`VTES_REGISTRY_DEFAULT_GAME_LEASE_TTL_MS=30000`, `VTES_REGISTRY_DEFAULT_PLAYER_TTL_MS=60000`, `VTES_REGISTRY_SWEEP_INTERVAL_MS=5000`) |
| `vtes-backend-1` | `8082` | `8080` | Backend node 1 (`VTES_BACKEND_INSTANCE_ID=backend-1`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-backend-2` | `8083` | `8080` | Backend node 2 (`VTES_BACKEND_INSTANCE_ID=backend-2`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games`) |
| `vtes-frontend-1` | `8080` | `8080` | WebSocket gateway 1 (`VTES_FRONTEND_INSTANCE_ID=frontend-1`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |
| `vtes-frontend-2` | `8084` | `8080` | WebSocket gateway 2 (`VTES_FRONTEND_INSTANCE_ID=frontend-2`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080`) |
| `vtes-web-client` | `5173` | `80` | Nginx static SPA (`http://localhost:5173`) + `/ws` WebSocket reverse proxy to `vtes-frontend-1:8080` (`VITE_WS_URL=/ws`, `VITE_KRCG_DATA_URL=https://static.krcg.org/data/vtes.json`) |
| `otel-lgtm` *(optional)* | `3000`, `4317`, `4318`, `9090` | `3000`, `4317`, `4318`, `9090` | Optional Grafana OpenTelemetry UI, OTLP receiver, & Prometheus scraper/UI configured via [docker/prometheus.yaml](docker/prometheus.yaml) (`--profile observability`) |

Run from the repository root:

```bash
# Native container mode (default: src/main/docker/Dockerfile.native)
mvn package -Pnative -DskipTests
docker compose -f docker/docker-compose.yml up --build

# Once healthy, open the web client at:
#   http://localhost:5173

# Self-contained multi-stage native Docker build (no local GraalVM/Maven needed)
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-registry -t vtes-registry:native .
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-backend -t vtes-backend:native .
docker build -f docker/Dockerfile.multistage-native --build-arg SERVICE_MODULE=vtes-frontend -t vtes-frontend:native .

# JVM container mode (fast local iteration)
mvn package -DskipTests
VTES_DOCKERFILE=src/main/docker/Dockerfile.jvm docker compose -f docker/docker-compose.yml up --build

# Enable optional Grafana OTLP observability UI (http://localhost:3000) & Prometheus UI (http://localhost:9090/targets)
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

The repository includes **908 automated tests** (**846 Maven tests** across the five Java modules + **62 Vitest tests** in `vtes-web-client`):

| Module | Test Count | Highlighted Coverage |
| :--- | :--- | :--- |
| `vtes-engine` | 821 | Rules engine, serialization/dirty tracking, views, actions, blocking, political referendums, combat loops, triggers, standard cards (incl. 100% First Blood & 2-Player Format suites), polymorphic `InboundGameMessage` & `GameStateMessage` JSON codecs |
| `vtes-protocol` | 6 | JSON round-trip serialization of registry/messaging/lobby DTOs, `PlayerSeat.deckUrl`, and `TraceHeaders` correlation normalization |
| `vtes-registry` | 3 | `InMemoryRegistryStore` TTL/epoch fencing and `@QuarkusTest` `RegistryResource` HTTP, `X-Correlation-Id`, & `/q/metrics` |
| `vtes-backend` | 12 | `InMemoryGameStore`, `FileGameStore`, `GameManager`, `VdbDeckResolver` + `GameLobbyManager`, `@QuarkusTest` `BackendResource`, OTel/MDC propagation, & `/q/metrics` |
| `vtes-frontend` | 4 | `FrontendSessionManager` superseding/stale-route retry and `@QuarkusTest` live `/ws`, `/deliver`, `/lobbies/**` routing, OTel/MDC, & `/q/metrics` |
| `vtes-web-client` | 62 | Redux `cardsSlice` KRCG JSON lookup, `gameSlice` `ALL`/`DIRTY` merges, `lobbySlice` VDB lobby thunks & WS URL resolution, i18n, combat/referendum/stats UI utilities, and `tableLayout` PixiJS seating/zone geometry |

---

## Project Structure & Design Documentation

```text
.
├── pom.xml                                     # Parent Maven POM (net.vekn:vtes-parent)
├── AGENTS.md                                   # Repository rules, architecture & coding directives
├── README.md                                   # Project overview and usage
├── .dockerignore                               # Docker build context exclusions
├── docker/
│   ├── docker-compose.yml                      # 6-service + optional otel-lgtm local test topology
│   ├── prometheus.yaml                         # Prometheus /q/metrics scrape targets & OTLP attribute promotion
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
│   ├── card-game-actions-summary.md            # Per-card implementation audit & First Blood / 2-Player roadmap
│   ├── tasks.md                                # Completed task checklist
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
├── vtes-frontend/                              # Quarkus Vert.x WebSocket & REST gateway service
│   ├── pom.xml
│   └── src/{main,main/docker,test}/...
└── vtes-web-client/                            # React + Redux Toolkit + PixiJS browser client
    ├── Dockerfile                              # Multi-stage Node 22 build -> Nginx 1.27 SPA container
    ├── nginx.conf                              # Static SPA + /healthz + /ws proxy config
    ├── package.json
    ├── tsconfig.json
    ├── vite.config.ts
    └── src/{components,store,types}/...
```

---

## License

`TODO:` Specify open-source or proprietary license.
