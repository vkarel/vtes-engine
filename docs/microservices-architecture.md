# VTES Distributed Microservices Architecture Design

## 1. Goals & Confirmed Decisions

This document defines the multi-service architecture, Maven multi-module layout, REST/WebSocket protocols, failure-handling flows, and Quarkus native compilation setup for running [`Game`](../src/main/java/net/vekn/vtes/Game.java) across horizontally scalable services:

| Decision | Choice | Rationale |
| :--- | :--- | :--- |
| **Inter-service RPC** | Quarkus REST (HTTP/JSON) | Zero proto boilerplate, trivial JSON inspection with Jackson, first-class Quarkus REST + Rest Client + GraalVM native support. |
| **Storage Backends** | Pluggable `RegistryStore` & `GameStore` with in-memory defaults | Zero-dependency local dev, fast JUnit/Quarkus tests, clean boundary for Redis (`RegistryStore`) and PostgreSQL JSONB (`GameStore`) adapters later. |
| **Maven Module Split** | Root `vtes-parent` + `vtes-engine`, `vtes-protocol`, `vtes-registry`, `vtes-frontend`, `vtes-backend` | Keeps `vtes-frontend` and `vtes-registry` native binaries small and fast to compile by isolating card catalog and rules classes inside `vtes-engine` / `vtes-backend`. |
| **Java & Native Stack** | Java 24 + Quarkus `3.35.3` + GraalVM CE 24 `native-image` | Matches the existing [root POM](../pom.xml) (`java.version=24`) and locally installed GraalVM CE 24, with multi-stage native Dockerfiles for reproducible builds. |

### Core Engine Invariants Preserved
1. **Engine purity**: `vtes-engine` remains a pure Java library with zero Quarkus, HTTP, or WebSocket dependencies.
2. **Serializable game state**: All live match state continues to reside in [`Entity`](../src/main/java/net/vekn/vtes/model/Entity.java) attributes persisted via `Game.toJson(...)` and reconstituted via `Game.fromJson(...)` + `reconcile()`.
3. **Explicit I/O boundaries**: All messages entering a live `Game` flow through [`GameInput.receive(UUID, InboundGameMessage)`](../src/main/java/net/vekn/vtes/messages/GameInput.java) and all messages leaving flow through [`GameOutput.send(UUID, OutboundGameMessage)`](../src/main/java/net/vekn/vtes/messages/GameOutput.java). See [client-serialization-design.md](client-serialization-design.md) for the exact payload contracts.

---

## 2. High-Level Topology & Component Responsibilities

```mermaid
flowchart LR
    Client["Client (Browser / Desktop / Mobile)"] <-->|"WebSocket JSON (/ws)"| FE["vtes-frontend (Quarkus Native)"]
    FE <-->|"REST: register player, lookup game"| REG["vtes-registry (Quarkus Native)"]
    BE <-->|"REST: heartbeat, claim lease, lookup player"| REG
    FE -->|"REST POST: InboundGameMessage / subscribe"| BE["vtes-backend (Quarkus Native)"]
    BE -->|"REST POST: OutboundGameMessage"| FE
    BE <-->|"Save / Load JSON Snapshot"| STORE["GameStore (In-Memory / Postgres)"]
```

| Service | Owned State | Core Responsibilities |
| :--- | :--- | :--- |
| **`vtes-registry`** | `playerExternalId -> FrontendRoute` (`instanceId`, `baseUrl`, `connectionEpoch`, `expiresAt`); `gameId -> GameRoute` (`backendId`, `baseUrl`, `leaseEpoch`, `expiresAt`); `instanceId -> BackendNode` (`baseUrl`, `activeGames`, `lastHeartbeat`) | Single source of truth for player-to-frontend and game-to-backend routing; least-loaded backend placement; fencing epochs (`connectionEpoch`, `leaseEpoch`) to prevent stale overwrites and split-brain game execution. |
| **`vtes-frontend`** | `Map<UUID, WebSocketConnection>` keyed by authenticated `playerExternalId`; short-lived local cache of `gameId -> GameRoute` | Terminates client WebSockets, authenticates `playerExternalId`, registers/heartbeats live sockets in `vtes-registry`, forwards `InboundGameMessage` & session commands (`SUBSCRIBE_GAME`, `UNSUBSCRIBE_GAME`) to the owning `vtes-backend`, and pushes received `OutboundGameMessage` JSON frames to connected clients. |
| **`vtes-backend`** | `Map<UUID, ManagedGame>` keyed by `gameId` (each with a dedicated per-game serialization lock, subscriber/spectator tracking, and current `leaseEpoch`); short-lived cache of `playerExternalId -> FrontendRoute` | Hosts live [`Game`](../src/main/java/net/vekn/vtes/Game.java) instances, serializes command + `handleEvent()` drain per `gameId`, persists snapshots with lease fencing, lazily reconstitutes evicted/migrated games from `GameStore`, and routes `GameOutput` dispatches through `vtes-registry` to the target `vtes-frontend`. |

---

## 3. Maven Multi-Module Structure (`vtes-parent`)

### 3.1 Directory Layout

```text
vtes-engine/                    (root aggregator POM: net.vekn:vtes-parent, packaging=pom)
├── pom.xml                     (shared versions: Java 24, Quarkus 3.35.3 BOM, Jackson, Lombok, JUnit 5)
├── docker/
│   └── docker-compose.yml      (local multi-instance stack: registry + 2x backend + 2x frontend)
├── docs/                       (design & architecture documentation)
├── vtes-engine/                (pure Java rules engine moved cleanly from root src/)
│   ├── pom.xml
│   └── src/{main,test}/...
├── vtes-protocol/              (tiny shared wire contracts & routing DTOs, Java 24)
│   ├── pom.xml
│   └── src/{main,test}/java/net/vekn/vtes/protocol/...
├── vtes-registry/              (Quarkus REST microservice + RegistryStore)
│   ├── pom.xml
│   └── src/{main/java,main/resources,main/docker,test/java}/...
├── vtes-frontend/              (Quarkus WebSockets Next + REST microservice)
│   ├── pom.xml
│   └── src/{main/java,main/resources,main/docker,test/java}/...
└── vtes-backend/               (Quarkus REST microservice wrapping vtes-engine + GameStore)
    ├── pom.xml
    └── src/{main/java,main/resources,main/docker,test/java}/...
```

### 3.2 Module Dependency DAG

```mermaid
flowchart BT
    PROTO["vtes-protocol"]
    ENG["vtes-engine"]
    REG["vtes-registry"] --> PROTO
    FE["vtes-frontend"] --> PROTO
    BE["vtes-backend"] --> PROTO
    BE --> ENG
```

- **Why `vtes-frontend` and `vtes-registry` do NOT depend on `vtes-engine`**:
  `vtes-engine` embeds all VTES card definitions, rule predicates, triggers, and Guava collections. Isolating the engine behind `vtes-protocol` ensures `vtes-frontend` and `vtes-registry` keep tiny native binaries and fast GraalVM compilation times.
- **`vtes-frontend` envelope forwarding**:
  On an inbound WebSocket message from a client, `vtes-frontend` deserializes just the lightweight routing envelope (`type`, `gameId`, `playerId`)—or passes the raw JSON payload along inside `InboundMessageEnvelope`—verifies authenticated `playerExternalId`, and forwards the raw JSON payload to `vtes-backend`, which performs full polymorphic [`InboundGameMessage`](../src/main/java/net/vekn/vtes/messages/InboundGameMessage.java) deserialization and engine validation.
- **Jackson & SLF4J compatibility**:
  - Quarkus `3.35.3` uses JBoss LogManager (`org.jboss.slf4j:slf4j-jboss-logmanager`). Moving `logback-classic` in `vtes-engine/pom.xml` from `runtime` scope to `test` scope avoids multiple SLF4J binding warnings or Quarkus native-image build failures, while keeping `vtes-engine` tests identical.
  - Quarkus `3.35.3` manages Jackson, JUnit 5, Mockito, and AssertJ in `io.quarkus:quarkus-bom`. Services import `quarkus-bom` while `vtes-engine` continues compiling standalone as a plain library jar.

---

## 4. Wire Protocol & REST API Contracts

### 4.1 Client <-> `vtes-frontend` WebSocket Protocol (`/ws`)

Clients connect to `ws(s)://<frontend-host>/ws` (or authenticate via token/header / query parameter in local dev resolving to `playerExternalId`).

All frames are JSON objects:

1. **Session control messages** (handled between `vtes-frontend` and `vtes-backend`, distinguished by `"kind"` or `"type"`):
   - Client &rarr; Frontend:
     - `SUBSCRIBE_GAME`: `{ "type": "SUBSCRIBE_GAME", "gameId": "<uuid>", "asSpectator": false }`
     - `UNSUBSCRIBE_GAME`: `{ "type": "UNSUBSCRIBE_GAME", "gameId": "<uuid>" }`
     - `PING`: `{ "type": "PING", "timestamp": 1732700000 }`
   - Frontend &rarr; Client:
     - `PONG`: `{ "type": "PONG", "timestamp": 1732700000 }`
     - `ERROR`: `{ "type": "ERROR", "code": "...", "message": "...", "gameId": "<uuid|null>" }`
2. **Engine gameplay messages** (passed transparently):
   - Client &rarr; Frontend &rarr; Backend: Standard polymorphic [`InboundGameMessage`](../src/main/java/net/vekn/vtes/messages/InboundGameMessage.java) JSON (`ChooseGameAction`, `ProvideGameActionArgument`, `DeclareBlock`, `ChooseStrike`, etc.), identified by `gameId`.
   - Backend &rarr; Frontend &rarr; Client: Standard polymorphic [`OutboundGameMessage`](../src/main/java/net/vekn/vtes/messages/OutboundGameMessage.java) JSON ([`GameStateMessage`](../src/main/java/net/vekn/vtes/messages/GameStateMessage.java)).

### 4.2 `vtes-protocol` Shared Contracts (`net.vekn.vtes.protocol`)

Key immutable Java `record` DTOs in `vtes-protocol`:

- `BackendInstanceRegistration(String instanceId, String baseUrl, int activeGames, long leaseTtlMs)`
- `FrontendInstanceRegistration(String instanceId, String baseUrl, long heartbeatTtlMs)`
- `PlayerRegistrationRequest(UUID playerExternalId, String frontendInstanceId, String frontendBaseUrl, long connectionEpoch)`
- `PlayerRoute(UUID playerExternalId, String frontendInstanceId, String frontendBaseUrl, long connectionEpoch, long expiresAtEpochMs)`
- `ClaimGameRequest(UUID gameId, String preferredBackendId)` *(optional preferred hint; if absent, registry chooses least-loaded healthy backend)*
- `GameRoute(UUID gameId, String backendInstanceId, String backendBaseUrl, long leaseEpoch, long expiresAtEpochMs)`
- `InboundMessageEnvelope(UUID playerExternalId, UUID gameId, String payloadJson)`
- `OutboundMessageEnvelope(UUID recipientExternalId, UUID gameId, long sequence, String payloadJson)`
- `SubscribeGameRequest(UUID playerExternalId, UUID gameId, boolean spectator)`
- `CreateGameRequest(UUID gameId, List<PlayerSeatSpec> players)` / `CreateGameResponse(UUID gameId, String backendInstanceId, String backendBaseUrl, long leaseEpoch)`
- `ErrorResponse(String code, String message)`

### 4.3 Service REST Endpoints

#### A. `vtes-registry` (`/api/v1/registry`)

| Method & Path | Caller | Semantics |
| :--- | :--- | :--- |
| `PUT /instances/backends/{instanceId}` | `vtes-backend` | Register / heartbeat a live backend with its `baseUrl` and `activeGames` count. |
| `DELETE /instances/backends/{instanceId}` | `vtes-backend` | Graceful deregistration on shutdown; marks its games ready for reconstitution elsewhere. |
| `PUT /instances/frontends/{instanceId}` | `vtes-frontend` | Register / heartbeat a live frontend instance with its `baseUrl`. |
| `PUT /players/{playerExternalId}` | `vtes-frontend` | Upsert `playerExternalId -> (frontendId, baseUrl, connectionEpoch)`. Monotonically ignores stale epochs; returns the previous `PlayerRoute` (if on another frontend) so superseding closes can be sent. |
| `DELETE /players/{playerExternalId}?connectionEpoch=...` | `vtes-frontend` | Compare-and-delete: removes route only if stored `connectionEpoch` matches (prevents an old socket close from wiping a newer session). |
| `GET /players/{playerExternalId}` | `vtes-backend` | Lookup current `FrontendRoute` (`404 Not Found` if offline or expired). |
| `GET /games/{gameId}` | `vtes-frontend`, `vtes-backend` | Lookup current `GameRoute` (`404 Not Found` if unassigned or expired). |
| `POST /games/{gameId}/claim` | `vtes-frontend`, `vtes-backend` | **Atomic placement / lease claim**: returns existing valid `GameRoute` if live, or picks the least-loaded healthy backend (or caller if backend-initiated creation), increments `leaseEpoch`, and returns the authoritative `GameRoute`. |
| `PUT /games/{gameId}/lease` | `vtes-backend` | Renew active game lease while `leaseEpoch` matches (`409 Conflict` if fenced/superseded). |
| `DELETE /games/{gameId}?leaseEpoch=...` | `vtes-backend` | Compare-and-release lease on idle eviction or clean shutdown. |

#### B. `vtes-backend` (`/api/v1/backend`)

| Method & Path | Caller | Semantics |
| :--- | :--- | :--- |
| `POST /games` | Admin / Matchmaker | Creates and persists a new [`Game`](../src/main/java/net/vekn/vtes/Game.java), claims a backend lease via `vtes-registry` (or loads locally when claimed as self), and saves initial snapshot in `GameStore`. |
| `POST /games/{gameId}/subscribe` | `vtes-frontend` | Registers spectator/player subscription interest and triggers immediate single-recipient `ClientSerializationMode.ALL` sync via `game.sendGameState(player, ALL)` or `sendGameStateToSpectator(externalId, ALL)`. Lazily reconstitutes `Game` from `GameStore` if not yet in memory. |
| `POST /games/{gameId}/unsubscribe` | `vtes-frontend` | Removes `externalId` from the game's optional spectator set on explicit unsubscribe or WebSocket disconnect. |
| `POST /games/{gameId}/messages` | `vtes-frontend` | Acquires per-`gameId` serialized lock, ensures `Game` is loaded/reconstituted under valid `leaseEpoch`, deserializes `InboundMessageEnvelope.payloadJson` into `InboundGameMessage`, calls `game.input().receive(playerExternalId, msg)`, drains `while (game.handleEvent()) {}`, persists snapshot with `leaseEpoch` check, and dispatches `game.sendGameState(ClientSerializationMode.DIRTY, spectators)`. |

#### C. `vtes-frontend` (`/api/v1/frontend`)

| Method & Path | Caller | Semantics |
| :--- | :--- | :--- |
| `POST /deliver` | `vtes-backend` | Receives `OutboundMessageEnvelope(recipientExternalId, gameId, sequence, payloadJson)`, looks up active local `WebSocketConnection` for `recipientExternalId`, and writes `payloadJson` directly to the socket (`404 Not Found` if disconnected so caller can skip/evict stale player route cache). |
| `DELETE /sessions/{playerExternalId}?supersededByEpoch=...` | `vtes-frontend` / `vtes-registry` | Closes an older local WebSocket connection cleanly when a player reconnects on another frontend instance. |

---

## 5. End-to-End Flows & Distributed Edge Cases

### 5.1 New Player Connection, Reconnect & Initial `ALL` Sync

```mermaid
sequenceDiagram
    participant C as "Client"
    participant FE_NEW as "vtes-frontend (New)"
    participant REG as "vtes-registry"
    participant FE_OLD as "vtes-frontend (Old)"
    participant BE as "vtes-backend"
    participant STORE as "GameStore"

    C->>FE_NEW: WebSocket Connect (auth -> playerExternalId)
    FE_NEW->>REG: PUT /players/{playerExternalId} (epoch=2)
    REG-->>FE_NEW: 200 OK (previousRoute=FE_OLD, epoch=1)
    opt previousRoute != null and instanceId != FE_NEW
        FE_NEW->>FE_OLD: DELETE /sessions/{playerExternalId}?supersededByEpoch=2
        FE_OLD-->>C: Close stale socket (1000 Replaced)
    end
    FE_NEW-->>C: Socket Ready
    C->>FE_NEW: WS Frame SUBSCRIBE_GAME(gameId)
    FE_NEW->>REG: POST /games/{gameId}/claim
    REG-->>FE_NEW: GameRoute(backendUrl, leaseEpoch)
    FE_NEW->>BE: POST /games/{gameId}/subscribe(playerExternalId)
    alt Game not in BE memory
        BE->>STORE: load(gameId)
        STORE-->>BE: Snapshot(json, savedLeaseEpoch)
        BE->>BE: Game.fromJson() + reconcile()
    end
    BE->>BE: game.sendGameState(player, ALL)
    BE->>REG: GET /players/{playerExternalId}
    REG-->>BE: FrontendRoute(FE_NEW)
    BE->>FE_NEW: POST /deliver(OutboundMessageEnvelope)
    FE_NEW-->>C: WS Frame GameStateMessage(mode=ALL, sequence=N)
```

**Why this eliminates connection races:**
- **Register before subscribe**: `FE_NEW` confirms registration in `vtes-registry` **before** calling `POST /games/{gameId}/subscribe`. Therefore `BE`'s `GameOutput` callback always finds the live frontend route on first sync.
- **Disconnect cleanup safety**: When `FE_OLD` closes its superseded socket, its `onClose` handler sends `DELETE /players/{playerExternalId}?connectionEpoch=1`. `vtes-registry` sees stored `connectionEpoch == 2` and ignores the delete.
- **Client sequence resync**: Because `GameStateMessage` carries a monotonic `sequence`, a client receiving a `DIRTY` message with `sequence > lastSeen + 1` (e.g., mid-reconnect) simply re-sends `SUBSCRIBE_GAME` to trigger a non-mutating `ClientSerializationMode.ALL` snapshot at the current `sequence`.

### 5.2 Inbound Command -> Engine Drain -> Snapshot Persist -> `DIRTY` Outbound Broadcast

```mermaid
sequenceDiagram
    participant C as "Client (Alice)"
    participant FE_A as "vtes-frontend (Alice)"
    participant REG as "vtes-registry"
    participant BE as "vtes-backend"
    participant STORE as "GameStore"
    participant FE_B as "vtes-frontend (Bob)"

    C->>FE_A: WS Frame InboundGameMessage(ChooseGameAction)
    FE_A->>REG: GET /games/{gameId} (cached)
    REG-->>FE_A: GameRoute(BE)
    FE_A->>BE: POST /games/{gameId}/messages(envelope)
    Note over BE: Acquire per-gameId lock
    BE->>BE: game.input().receive(aliceExt, msg)
    loop Queue non-empty
        BE->>BE: game.handleEvent()
    end
    BE->>STORE: saveSnapshot(gameId, game.toJson(), leaseEpoch)
    BE->>BE: game.sendGameState(DIRTY, spectators)
    BE->>REG: GET /players/{aliceExt}, GET /players/{bobExt}
    BE->>FE_A: POST /deliver(Alice GameStateMessage seq=N+1)
    BE->>FE_B: POST /deliver(Bob GameStateMessage seq=N+1)
    Note over BE: Release per-gameId lock
    FE_A-->>C: WS Frame GameStateMessage
```

**Key runtime behaviors:**
- **Serialized per-`gameId` execution**: Only one thread enters a given `Game` at a time, guaranteeing [`GameEventQueue`](../src/main/java/net/vekn/vtes/events/GameEventQueue.java), `dirtyEntities`, `DirtyOrigin`, and `GameView.advanceMessageSequence()` remain race-free while multiple games run in parallel.
- **Offline recipient tolerance**: If Bob is currently disconnected (`GET /players/{bobExt}` returns `404` or `POST /deliver` returns `404`), `BackendGameOutput` logs at `FINE`/`DEBUG`, evicts any cached route for Bob, and completes cleanly without failing Alice's move.
- **Stale backend route retry in `vtes-frontend`**: If `vtes-frontend` caches `gameId -> BE1` and receives `404` / connection refused or `409 Wrong Lease`, it invalidates the cached entry, calls `POST /games/{gameId}/claim` once to get the newly elected `BE2`, and retries delivery transparently.

### 5.3 Game Creation, Placement & Split-Brain Fencing

1. **Creation**: Matchmaking or a lobby endpoint calls `POST /api/v1/backend/games` (or `vtes-registry` `POST /games/{gameId}/claim`). The selected backend constructs the `Game` with the player deck/table setup, persists the initial JSON snapshot to `GameStore` with `leaseEpoch`, marks it loaded locally, and returns `CreateGameResponse`.
2. **Reconstitution**: If `BE1` crashes or evicts an idle game after saving its snapshot:
   - `vtes-registry` expires `BE1`'s heartbeat/lease and assigns the next `POST /games/{gameId}/claim` to healthy `BE2` with `leaseEpoch = k + 1`.
   - When `BE2` receives `subscribe` or `messages` for `gameId`, it checks its local `Map<UUID, ManagedGame>`, misses, loads the latest snapshot from `GameStore`, validates its `leaseEpoch >= storedEpoch`, calls `Game.fromJson(...)` + `reconcile()`, and executes the request.
3. **Fencing against zombie backends**: If `BE1` pauses (network partition) while `BE2` acquires `leaseEpoch = k + 1`:
   - `GameStore.save(gameId, json, expectedLeaseEpoch)` compares `leaseEpoch` atomically against the highest persisted epoch (or `vtes-registry` `PUT /games/{gameId}/lease`).
   - Any stale write from `BE1` fails with a fencing conflict, causing `BE1` to immediately evict `gameId` from memory and return `409 Conflict` to the caller so `vtes-frontend` invalidates its route cache and retries against `BE2`.

### 5.4 Spectators & Reconnect Semantics

- Each `ManagedGame` maintains `Set<UUID> spectatorExternalIds` (in-memory subscriber state per active backend session; re-populated automatically on reconnect via `POST /subscribe?spectator=true`).
- Whenever `game.sendGameState(ClientSerializationMode.DIRTY, spectators)` runs after an action/event drain, registered spectators receive redacted updates sharing the exact same monotonic `sequence`.

---

## 6. Pluggable Storage Abstractions

### 6.1 `RegistryStore` (`vtes-registry`)
- Interface exposing atomic instance registration/heartbeats, player epoch upserts (`compareAndDelete`), game placement (`claimOrGet`), and lease renewal.
- **Default implementation**: `InMemoryRegistryStore` using `ConcurrentHashMap`, `ConcurrentHashMap.compute(...)` atomic updates, and scheduled TTL expiration via Quarkus Scheduler (zero external infra required for local/CI tests).
- **Production upgrade path**: `RedisRegistryStore` backed by Lua scripts / Redisson atomic maps implementing the exact same interface.

### 6.2 `GameStore` (`vtes-backend`)
- Interface:
  - `StoredGameSnapshot(UUID gameId, long leaseEpoch, long version, String stateJson, Instant updatedAt)`
  - `Optional<StoredGameSnapshot> load(UUID gameId)`
  - `void create(UUID gameId, long leaseEpoch, String stateJson)`
  - `void save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson)` *(throws `StaleLeaseException` on fencing mismatch)*
- **Default implementations**:
  - `InMemoryGameStore` (`ConcurrentHashMap` with atomic `compute`) for fast single-node/unit tests.
  - `FileGameStore` (atomic temp-file + rename per `gameId` directory) selectable via config (`vtes.backend.store=file`) so `vtes-backend` restarts and multi-instance reconstitution against shared disk work locally without PostgreSQL.
- **Production upgrade path**: `PostgresGameStore` (`JSONB` column + `WHERE lease_epoch <= :epoch AND version = :expected`).

---

## 7. Quarkus `3.35.3` + GraalVM 24 Native Compilation & Dockerfiles

### 7.1 Build Modes

Because GraalVM CE 24 (`native-image`) is available both locally and in container builds, each service supports:
- **JVM dev / fast test**:
  `mvn test` and `mvn quarkus:dev`
- **Local GraalVM native executable** (using local `GRAALVM_HOME` / `native-image`):
  `mvn package -Pnative -DskipTests` (produces `target/*-runner`)
- **Containerized Docker build without requiring host GraalVM** (multi-stage Dockerfile compiling inside a GraalVM 24 builder image and copying the resulting native binary into a minimal `ubi9/ubi-micro` or distroless runtime image):
  - `src/main/docker/Dockerfile.native-micro` (for pre-built Linux `*-runner` via `-Dnative`)
  - `src/main/docker/Dockerfile.multistage-native` (self-contained `docker build` using `ghcr.io/graalvm/native-image-community:24` + Maven wrapper/image to build directly from source)
  - `src/main/docker/Dockerfile.jvm` (fast JVM container for debugging)

### 7.2 Reflection Registration in `vtes-backend` Native Image

GraalVM `native-image` removes unreferenced reflection metadata at compile time. Because `vtes-engine` serializes:
1. [`Entity`](../src/main/java/net/vekn/vtes/model/Entity.java) & engine views,
2. [`GameMessage`](../src/main/java/net/vekn/vtes/messages/GameMessage.java), [`InboundGameMessage`](../src/main/java/net/vekn/vtes/messages/InboundGameMessage.java), [`OutboundGameMessage`](../src/main/java/net/vekn/vtes/messages/OutboundGameMessage.java), and all 16 message subclasses (`@JsonTypeInfo` / `@JsonSubTypes`),
3. [`ClientGameUpdate`](../src/main/java/net/vekn/vtes/client/ClientGameUpdate.java) and all `net.vekn.vtes.client.*` records,

`vtes-backend` provides a `@RegisterForReflection(targets = { ... })` configuration class listing these polymorphic/Jackson-bound classes (plus `@RegisterForReflection` on all `vtes-protocol` records), verified by `@QuarkusIntegrationTest` against the native binary.

### 7.3 Local `docker/docker-compose.yml` Topology

The [docker/docker-compose.yml](../docker/docker-compose.yml) file defines a multi-instance local testing environment across a dedicated `vtes-net` bridge network and a shared `vtes-game-store` volume (mounted at `/var/lib/vtes/games` on both backend nodes for split-brain lease fencing and lazy reconstitution testing):

| Container | Internal Port | Host Port | Key Environment Variables |
| :--- | :--- | :--- | :--- |
| `vtes-registry` | `8080` | `8081` | `QUARKUS_HTTP_PORT=8080`, `VTES_REGISTRY_DEFAULT_GAME_LEASE_TTL_MS=30000`, `VTES_REGISTRY_DEFAULT_PLAYER_TTL_MS=60000`, `VTES_REGISTRY_SWEEP_INTERVAL_MS=5000` |
| `vtes-backend-1` | `8080` | `8082` | `VTES_BACKEND_INSTANCE_ID=backend-1`, `VTES_BACKEND_PUBLIC_URL=http://vtes-backend-1:8080`, `VTES_BACKEND_REGISTRY_URL=http://vtes-registry:8080`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games` |
| `vtes-backend-2` | `8080` | `8083` | `VTES_BACKEND_INSTANCE_ID=backend-2`, `VTES_BACKEND_PUBLIC_URL=http://vtes-backend-2:8080`, `VTES_BACKEND_REGISTRY_URL=http://vtes-registry:8080`, `VTES_BACKEND_STORE_TYPE=file`, `VTES_BACKEND_STORE_DIR=/var/lib/vtes/games` |
| `vtes-frontend-1` | `8080` | `8080` | `VTES_FRONTEND_INSTANCE_ID=frontend-1`, `VTES_FRONTEND_PUBLIC_URL=http://vtes-frontend-1:8080`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080` |
| `vtes-frontend-2` | `8080` | `8084` | `VTES_FRONTEND_INSTANCE_ID=frontend-2`, `VTES_FRONTEND_PUBLIC_URL=http://vtes-frontend-2:8080`, `VTES_FRONTEND_REGISTRY_URL=http://vtes-registry:8080` |

Startup modes controlled by `VTES_DOCKERFILE` (run from repository root):

```bash
# Native mode (default: src/main/docker/Dockerfile.native)
mvn package -Pnative -DskipTests
docker compose -f docker/docker-compose.yml up --build

# JVM mode (fast local iteration)
mvn package -DskipTests
VTES_DOCKERFILE=src/main/docker/Dockerfile.jvm docker compose -f docker/docker-compose.yml up --build
```

---

## 8. Phased Implementation Plan (`<= 10` Files per Batch)

Implementation proceeds incrementally so every step compiles cleanly, passes strict checks, and remains easy to review:

1. **Batch 1 — Multi-Module Maven Migration** (`<= 10` structural file edits + `git mv`):
   - Create root aggregator `pom.xml` (`net.vekn:vtes-parent`, `<packaging>pom</packaging>`, Quarkus `3.35.3` BOM management, `native` profile).
   - Move existing engine sources/tests/resources into `vtes-engine/` via `git mv`, adjust `vtes-engine/pom.xml` (inheriting parent, `logback-classic` scoped `test`).
   - Verify all 492 existing `vtes-engine` tests and strict `javac` / `javadoc` checks pass unchanged.
2. **Batch 2 — `vtes-protocol` Module**:
   - Shared routing, envelope, registration, and subscription Java 24 records + Jackson round-trip unit tests.
3. **Batch 3 — `vtes-registry` Microservice**:
   - Quarkus REST + Scheduler app, `RegistryStore` & `InMemoryRegistryStore`, instance/player/game REST resource, `@QuarkusTest` suite covering epoch fencing and least-loaded placement, and Dockerfiles.
4. **Batch 4 — `vtes-backend` Microservice**:
   - Quarkus REST + Rest Client + Scheduler app, `GameStore` (`InMemoryGameStore` + `FileGameStore`), `GameManager` (per-game locks, snapshot save/load, lease fencing), `RegistryGameOutput` (`GameOutput` bridge), `@RegisterForReflection` config, `@QuarkusTest` suite covering game creation, reconstitution, and message processing, and Dockerfiles.
5. **Batch 5 — `vtes-frontend` Microservice**:
   - Quarkus WebSockets Next + REST + Rest Client + Scheduler app, `SessionRegistry` (`Map<UUID, WebSocketConnection>`), connection registration/epoch superseding, `SUBSCRIBE_GAME` / `InboundGameMessage` forwarding with stale-route retry, `/api/v1/frontend/deliver` push endpoint, `@QuarkusTest` WebSocket integration tests, and Dockerfiles.
6. **Batch 6 — Docker Compose & Native Verification**:
   - [docker/docker-compose.yml](../docker/docker-compose.yml), Quarkus native build verification (`mvn package -Pnative` / multi-stage Docker build), and updated documentation links.
