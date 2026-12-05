# Repository Directives

## Project Description
- **General:** Vampire the Eternal Struggle rules engine. Implements all rules as described in the rulebook. Implements cards interactions and how they change the game state. 
The game state must be serializable/deserializable at all times.
The project is work in progress. 
- **Cards:** Primary resource for cards data is https://static.krcg.org/data/vtes.json (this file is updated when new cards are released)

## Project Stack
- **Language:** Java (JDK 24)
- **Build System:** Maven
- **Core Libraries:**
    - Guava (for utilities)
- **Testing:**
    - JUnit 5
    - Mockito

## Architecture & Code Style
- **Pattern:** Use fluent builders (e.g. builder-style API for objects)
- **Pattern:** Prefer composition over inheritance
- **Naming Conventions:** CamelCase for classes, interfaces and methods. PascalCase for enums. UPPER_SNAKE_CASE for constants. Do not use get/set prefix for property accessors.
- **File Size Limit:** Keep every source file **≤ 300 KB** (strictly below the 512 KB IDE diff-preview truncation limit, which otherwise corrupts files with `... [truncated for diff preview]` when accepted/saved). Split large card registries or action catalogs into smaller shards (e.g., alphabetical ranges such as `AtoG`, `HtoP`, `QtoZ`, or group-based files) before they exceed 300 KB.
- **Serialization & State Management:**
    - Everything that needs to be serialized must be stored within an `Entity` (`id`, `type`, `attributes`).
    - All references to other entities or static definitions (`Card`, `GameActionDefinition`, `ActionDefinition`, `ActionEffectDefinition`, etc.) must be persisted in `Entity` attributes strictly as IDs (`UUID` or `String`).
    - Single-ID references on `View` subclasses may delegate directly to `game().getView(...)`.
    - Cached collection/object references on `View` subclasses (e.g., `players`, `hand`, `library`, `crypt`, `ashHeap`, `attachedViews`, `definition`) must be re-established in `View.reconcile()` (and via explicit `game.reconcile()`). `reconcile()` must never mutate serialized `Entity` state.
- **View Attribute Contract (Mandatory vs. Defaulted vs. Optional):**
    - **Mandatory structural invariants (`mandatory*`):** Attributes without which an entity of that `EntityType` cannot legally exist (`OWNER`, `CONTROLLER`, `CARD_ID`/`REGION` on cards/minions/permanents/uncontrolled, `INDEX` on `CardView`, `PLAYER_EXTERNAL_ID` on `PlayerView`, `GAME_ACTION_ID` on `GameActionView`, `ACTION_DEFINITION_ID`/`ACTING_MINION`/`ACTING_PLAYER` on `ActionView`, and `ACTION_EFFECT_DEFINITION_ID`/`ATTACHED_TO` (`action()`)/`EFFECT_KIND` on `ActionEffectView`). Must be enforced in `Builder.build()`, accessed via `mandatory*` (fail fast with `EngineNoSuchElementException`), and have derived cached references (`definition`) unconditionally bound in `reconcile()` — never add `optionalDefinition()` workarounds for missing invariants.
    - **Defaulted state (`optional*(attr, defaultValue)`):** Counters, boolean flags, and state-machine steps with natural zero/initial values (`BLOOD=0`, `LOCKED=false`, `CONTESTED=false`, `POOL`/`TRANSFERS`/`MASTER_ACTIONS`/`VICTORY_POINTS=0`, `OUSTED=false`, `PHASE=UNLOCK`, `GAME_WINDOW=UNLOCK_PHASE`, `ACTION_STATE=INITIALIZING`, `ACTION_STEP=DECLARED`, `BLOCK_ATTEMPT=0`, `CONSECUTIVE_PASSES=0`, `INDEX=0` on `ActionEffectView`, `LIMITED_BLEED=false`). Always return primitive or non-null types.
    - **Genuinely optional / contextual attributes (`optional*(attr)` -> `Optional<T>`):** Attributes legitimately absent in valid game states (`CARD_ID`/`SOURCE_CARD` on innate actions/effects, `SUBJECT` on player-level effects, `EFFECT_LEVEL` on disciplineless cards, `PARENT` on root `GameActionView`, `TARGET_*`, `BLOCKING_MINION`, `ACTION_OUTCOME`, `CURRENT_ACTION`, `PRIORITY_PLAYER`, `CURRENT_BLOCKING_PLAYER`, `IMPULSE_PLAYER`).
- **Documentation**
    - All classes must be documented with Javadoc.
    - All public methods must be documented with Javadoc.
    - All public fields must be documented with Javadoc.
    - Never use absolute local filesystem paths or `file://` URLs in repository documentation or design documents; always use repository-relative paths (e.g., `../src/main/java/...` or `../AGENTS.md` from inside `docs/`).
- **Observability (Tracing, Logging & Metrics)**
    - All microservices (`vtes-frontend`, `vtes-registry`, `vtes-backend`) use Quarkus OpenTelemetry (W3C `traceparent` / `tracestate`, automatic MDC `traceId`/`spanId`, OTLP export) and Quarkus Micrometer (`quarkus-micrometer-registry-prometheus`, `/q/metrics`) for counters, timers, and gauges.
    - Every client message and inter-service HTTP call must propagate a unique correlation identifier (`X-Correlation-Id`, defined in `net.vekn.vtes.protocol.TraceHeaders`) alongside W3C `traceparent` across `vtes-frontend` -> `vtes-registry` -> `vtes-backend` -> `vtes-frontend`, bound in SLF4J MDC (`correlationId`, `traceId`, `spanId`, `gameId`, `playerId`) and always cleaned up after handling.
    - Emit structured `INFO`/`DEBUG` logs for lifecycle, routing, and state-transition milestones and Micrometer counters/timers/gauges on hot paths; never log secrets, tokens, or hidden private card hands.

## Testing & Quality
- All methods should be unit tested. Do not commit code that is not tested.
- Code must pass SonarLint / SonarQube analysis. Fix all warnings and issues.

## Code Change Workflow
- **Plan:** Describe what parts the intended change will affect. Allow clarification of intent before proceeding.
- **Evaluation:** If the change is affecting more then 10 files at a time, we need to split it into more changes.5
- **Test**: Existing and added test cases must succeed