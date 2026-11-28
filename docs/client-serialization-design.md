# VTES Rules Engine Design: Client-Facing State & Delta Serialization

## 1. Overview & Design Goals

This document specifies **viewer-scoped client serialization** for *Vampire: The Eternal Struggle*. While the engine already provides lossless entity persistence via [`Game.toJson()`](../src/main/java/net/vekn/vtes/Game.java#L500-L509) and [`Game.Builder.fromJson(String)`](../src/main/java/net/vekn/vtes/Game.java#L650-L661) (which serialize raw [`Entity`](../src/main/java/net/vekn/vtes/model/Entity.java#L21-L71) maps for server persistence), clients cannot receive raw engine entities because:
1. **Strict hidden-information isolation**: Cards in `LIBRARY`, `CRYPT`, opponent `HAND`, opponent `UNCONTROLLED` identities/`capacity`, and opponent legal actions must never leave the server for an unauthorized recipient.
2. **Evaluated attribute audit trails**: In-play permanents/minions and player attributes such as `handSize` have live modifiers computed by [`View.value(String, String)`](../src/main/java/net/vekn/vtes/views/View.java#L572-L594) returning [`Value<T>`](../src/main/java/net/vekn/vtes/views/Value.java#L16-L85) (`value` plus audit-trail `explanations`), which are not stored verbatim on raw `Entity` attributes.
3. **Incremental deltas alongside full snapshots**: Normal turn-by-turn play uses lightweight incremental updates (`DIRTY`), while initial join and player reconnect require full viewer-scoped state (`ALL`).

### Core Architectural Invariants

- **Separation from Persistence**: `Game.toJson()` / `Game.Builder.fromJson()` remains untouched for lossless server-side persistence. Client projection lives in a dedicated package `net.vekn.vtes.client`.
- **Zero Information Leakage (Including Delta Removals)**: Neither `ALL` nor `DIRTY` payloads ever expose UUIDs or metadata of hidden cards to unauthorized viewers.
- **Read-Only, Multi-Recipient Safe Projection**: Projecting or serializing client state never mutates serialized `Entity` attributes and never clears [`Game`](../src/main/java/net/vekn/vtes/Game.java#L50) dirty state. A server loop can project a single dirty cycle once per connected player (plus spectators) and call `game.clearDirty()` afterwards.
- **Configurable, Extensible Attribute Sets**: Exposed attributes per category are declared in a fluent `ClientSerializationProfile` (with `standard()` defaults and `toBuilder()`) so additional attributes can be enabled without altering serializer logic.
- **Action Parity with Client Messages**: Every projected action entry and control prompt provides the exact fields needed alongside `game.id` and viewer `playerId` to construct inbound commands ([`ChooseGameAction`](../src/main/java/net/vekn/vtes/messages/ChooseGameAction.java#L9-L68), [`ProvideGameActionArgument`](../src/main/java/net/vekn/vtes/messages/ProvideGameActionArgument.java), action/referendum/combat impulse and response commands).
- **Full Ongoing Context & Public Play Visibility**:
  - `Region.AS_IS_PLAYED` cards are projected publicly in `entities` across all viewers and spectators.
  - Ongoing stack actions ([`GameActionView`](../src/main/java/net/vekn/vtes/views/GameActionView.java)), minion actions ([`ActionView`](action-design.md)), referendums ([`ReferendumView`](../src/main/java/net/vekn/vtes/views/ReferendumView.java)), and combats ([`CombatView`](combat-design.md)) are projected as typed context DTOs on `ClientGameUpdate` (`gameAction`, `action`, `referendum`, `combat`), alongside viewer-scoped `ClientPrompts`.
  - Inbound vs. outbound messages are strictly separated via [`InboundGameMessage`](../src/main/java/net/vekn/vtes/messages/InboundGameMessage.java) and [`OutboundGameMessage`](../src/main/java/net/vekn/vtes/messages/OutboundGameMessage.java) / [`GameStateMessage`](../src/main/java/net/vekn/vtes/messages/GameStateMessage.java) (supporting both seated players and nullable-`playerId` spectators with monotonic persisted `sequence`).
- **Code Style Alignment ([AGENTS.md](../AGENTS.md))**: Fluent builders (`builder()` / `toBuilder()`), composition over inheritance, CamelCase classes/methods, PascalCase enums, UPPER_SNAKE_CASE constants, **no `get`/`set` accessor prefixes**, complete Javadoc on all classes/public methods/public fields, and unit tests for every public method.

---

## 2. Client DTO Model (`net.vekn.vtes.client`)

All client DTOs are immutable Java records (using record accessors without `get`/`set` prefixes) serialized via Jackson (`Environment.objectMapper()`, configured in [`Environment.java`](../src/main/java/net/vekn/vtes/Environment.java#L97-L128)), with `@JsonInclude(JsonInclude.Include.NON_NULL)` omitting non-applicable or absent optional fields.

### 2.1 Mode & Value Primitives

```java
package net.vekn.vtes.client;

/**
 * Controls whether client projection outputs the complete visible game state
 * or only entities and summaries affected since the last {@code clearDirty()}.
 */
public enum ClientSerializationMode {
    /** Complete viewer-scoped snapshot (initial sync, reconnect). */
    ALL,
    /** Incremental update scoped to dirty entities and affected projections. */
    DIRTY
}
```

```java
package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;

import net.vekn.vtes.views.Value;

/**
 * Client-facing evaluated attribute carrying the current resolved value
 * and an ordered list of explanations describing every applied modifier.
 *
 * @param value        evaluated string value (nullable if attribute has no value)
 * @param explanations ordered audit-trail explanations
 */
public record ClientValue(String value, List<String> explanations) {

    public ClientValue {
        explanations = explanations != null ? List.copyOf(explanations) : List.of();
    }

    /**
     * Converts a view {@link Value} into a {@link ClientValue}.
     *
     * @param source evaluated view value, must not be null
     * @return immutable client value DTO
     */
    public static ClientValue from(Value<String> source) {
        Objects.requireNonNull(source, "source is null");
        return new ClientValue(source.value(), source.descriptions());
    }
}
```

- `explanations` is always serialized as a JSON array (empty `[]` when unmodified) so client code never needs null checks on `explanations`.

### 2.2 Action Entry (`ClientChooseAction`)

```java
package net.vekn.vtes.client;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Minimal action descriptor providing all per-action fields required
 * alongside {@code game.id} and viewer {@code playerId} to construct
 * a {@link net.vekn.vtes.messages.ChooseGameAction} command.
 *
 * @param actionId   game action definition ID
 * @param subjectId  subject entity UUID (nullable)
 * @param providerId provider entity UUID (nullable)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientChooseAction(
        String actionId,
        UUID subjectId,
        UUID providerId) {

    public ClientChooseAction {
        Objects.requireNonNull(actionId, "actionId is null");
    }
}
```

A client reconstructs the engine inbound message verbatim:
```java
ChooseGameAction.builder()
        .gameId(update.game().id())
        .playerId(viewerPlayerId)
        .actionId(action.actionId())
        .subjectId(action.subjectId())
        .providerId(action.providerId())
        .build();
```

### 2.3 Game, Player, Entity & Top-Level Envelope DTOs

```java
package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Projected root game header containing the game UUID, current active and impulse Methuselah
 * UUIDs, and configured global attributes.
 *
 * @param id              game entity UUID
 * @param activePlayerId  UUID of the active Methuselah whose turn it is (nullable before setup)
 * @param impulsePlayerId UUID of the Methuselah currently holding impulse or priority across the
 *                        active context (argument gathering, cancel window, combat, referendum,
 *                        action, or active turn phase)
 * @param attributes      configured global game attributes
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientGame(
        UUID id,
        UUID activePlayerId,
        UUID impulsePlayerId,
        Map<String, String> attributes) {

    public ClientGame(UUID id, Map<String, String> attributes) {
        this(id, null, null, attributes);
    }

    public ClientGame {
        Objects.requireNonNull(id, "id is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : Map.of();
    }
}
```

```java
package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Viewer-specific projection of a player entity.
 *
 * @param id                  player entity UUID
 * @param attributes          configured plain player attributes
 * @param evaluatedAttributes configured evaluated player attributes (e.g. handSize)
 * @param cryptCount          current number of cards in crypt
 * @param libraryCount        current number of cards in library
 * @param handCount           current number of cards in hand
 * @param possibleGameActions player-scoped usable actions ({@code self} only; null for others)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPlayer(
        UUID id,
        Map<String, String> attributes,
        Map<String, ClientValue> evaluatedAttributes,
        int cryptCount,
        int libraryCount,
        int handCount,
        List<ClientChooseAction> possibleGameActions) {

    public ClientPlayer {
        Objects.requireNonNull(id, "id is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : Map.of();
        evaluatedAttributes = evaluatedAttributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(evaluatedAttributes))
                : null;
        possibleGameActions = possibleGameActions != null ? List.copyOf(possibleGameActions) : null;
    }
}
```

- `cryptCount`, `libraryCount`, and `handCount` are always present for both `[to self]` and `[to others]` (and spectators).
- `evaluatedAttributes` holds player attributes requiring modifier audit trails—`handSize` initially, extensible in `ClientSerializationProfile`.
- `possibleGameActions` is populated **only** for the viewing player (`[to self]`) and is `null` (omitted from JSON) for `[to others]` and spectators.

```java
package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

/**
 * Unified viewer-specific projection for any visible card, minion, or permanent entity.
 *
 * @param id                  entity UUID
 * @param type                underlying entity type
 * @param region              current region of the entity
 * @param controllerId        controlling player UUID (nullable only if unset)
 * @param cardId              static card definition ID (null/redacted for opponent uncontrolled cards)
 * @param attributes          simple attribute map (used for uncontrolled cards; null where no extra attributes are configured)
 * @param evaluatedAttributes evaluated attribute map with modifier explanations (used for in-play entities)
 * @param usableGameActions   usable actions anchored on this entity (viewer's controlled minions and uncontrolled cards only; null otherwise)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientEntity(
        UUID id,
        EntityType type,
        Region region,
        UUID controllerId,
        String cardId,
        Map<String, String> attributes,
        Map<String, ClientValue> evaluatedAttributes,
        List<ClientChooseAction> usableGameActions) {

    public ClientEntity {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(type, "type is null");
        Objects.requireNonNull(region, "region is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : null;
        evaluatedAttributes = evaluatedAttributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(evaluatedAttributes))
                : null;
        usableGameActions = usableGameActions != null ? List.copyOf(usableGameActions) : null;
    }
}
```

Using a single unified `ClientEntity` shape across all visible zones lets clients store entities in one `Map<UUID, ClientEntity>` keyed by `id`, replacing entries cleanly across zone transitions (`UNCONTROLLED` -> `READY`, `IN_PLAY` -> `ASH_HEAP`, `ASH_HEAP` -> `REMOVED`) during `DIRTY` updates.

```java
package net.vekn.vtes.client;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Top-level client state payload returned for a specific viewer (or spectator when
 * {@code viewerPlayerId} is null) in either {@link ClientSerializationMode#ALL} or
 * {@link ClientSerializationMode#DIRTY} mode.
 *
 * @param mode             serialization mode used to produce this payload
 * @param game             projected game header (always non-null in ALL; null in DIRTY if unchanged)
 * @param players          projected players (all active players in ALL; dirty/affected players in DIRTY)
 * @param entities         projected visible entities
 * @param removedEntityIds entity UUIDs that ceased to be visible to this viewer in the current DIRTY cycle (null in ALL or when empty)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientGameUpdate(
        ClientSerializationMode mode,
        ClientGame game,
        List<ClientPlayer> players,
        List<ClientEntity> entities,
        List<UUID> removedEntityIds) {

    public ClientGameUpdate {
        Objects.requireNonNull(mode, "mode is null");
        players = players != null ? List.copyOf(players) : List.of();
        entities = entities != null ? List.copyOf(entities) : List.of();
        removedEntityIds = removedEntityIds != null && !removedEntityIds.isEmpty()
                ? List.copyOf(removedEntityIds)
                : null;
    }
}
```

### 2.4 Example JSON Payloads

#### Full Snapshot (`ClientSerializationMode.ALL` sent to Alice)

```json
{
  "mode": "ALL",
  "game": {
    "id": "11111111-1111-1111-1111-111111111111",
    "activePlayerId": "22222222-2222-2222-2222-222222222222",
    "impulsePlayerId": "22222222-2222-2222-2222-222222222222",
    "attributes": {
      "phase": "MINION",
      "gameWindow": "MINION_PHASE_ACTION",
      "activePlayer": "22222222-2222-2222-2222-222222222222"
    }
  },
  "players": [
    {
      "id": "22222222-2222-2222-2222-222222222222",
      "attributes": {
        "name": "Alice",
        "pool": "20",
        "predator": "33333333-3333-3333-3333-333333333333",
        "prey": "33333333-3333-3333-3333-333333333333",
        "victoryPoints": "0",
        "transfers": "4",
        "masterActions": "0",
        "ousted": "false"
      },
      "evaluatedAttributes": {
        "handSize": {
          "value": "8",
          "explanations": [
            "Entity attribute",
            "+1 hand size from Elder Library"
          ]
        }
      },
      "cryptCount": 8,
      "libraryCount": 58,
      "handCount": 1,
      "possibleGameActions": [
        {
          "actionId": "standard_draw_card",
          "subjectId": "22222222-2222-2222-2222-222222222222",
          "providerId": "22222222-2222-2222-2222-222222222222"
        },
        {
          "actionId": "standard_discard_card",
          "subjectId": "22222222-2222-2222-2222-222222222222",
          "providerId": "22222222-2222-2222-2222-222222222222"
        }
      ]
    },
    {
      "id": "33333333-3333-3333-3333-333333333333",
      "attributes": {
        "name": "Bob",
        "pool": "18",
        "predator": "22222222-2222-2222-2222-222222222222",
        "prey": "22222222-2222-2222-2222-222222222222",
        "victoryPoints": "0",
        "transfers": "0",
        "masterActions": "1",
        "ousted": "false"
      },
      "evaluatedAttributes": {
        "handSize": {
          "value": "7",
          "explanations": [
            "Entity attribute"
          ]
        }
      },
      "cryptCount": 7,
      "libraryCount": 60,
      "handCount": 7
    }
  ],
  "entities": [
    {
      "id": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
      "type": "CARD",
      "region": "HAND",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "100845"
    },
    {
      "id": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
      "type": "CARD",
      "region": "UNCONTROLLED",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "200077",
      "attributes": {
        "index": "0",
        "blood": "2",
        "capacity": "6"
      },
      "usableGameActions": []
    },
    {
      "id": "cccccccc-cccc-cccc-cccc-cccccccccccc",
      "type": "CARD",
      "region": "UNCONTROLLED",
      "controllerId": "33333333-3333-3333-3333-333333333333",
      "attributes": {
        "index": "0",
        "blood": "3"
      }
    },
    {
      "id": "dddddddd-dddd-dddd-dddd-dddddddddddd",
      "type": "CARD",
      "region": "ASH_HEAP",
      "controllerId": "33333333-3333-3333-3333-333333333333",
      "cardId": "100104"
    },
    {
      "id": "eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee",
      "type": "CARD",
      "region": "REMOVED",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "101122"
    },
    {
      "id": "ffffffff-ffff-ffff-ffff-ffffffffffff",
      "type": "MINION",
      "region": "READY",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "201557",
      "evaluatedAttributes": {
        "owner": { "value": "22222222-2222-2222-2222-222222222222", "explanations": ["Entity attribute"] },
        "locked": { "value": "false", "explanations": ["Default value"] },
        "blood": { "value": "5", "explanations": ["Entity attribute"] },
        "capacity": { "value": "6", "explanations": ["Base from card ..."] },
        "bleedAmount": { "value": "2", "explanations": ["Default value", "+1 bleed from Laptop Computer"] },
        "stealth": { "value": "0", "explanations": ["Default value"] },
        "intercept": { "value": "0", "explanations": ["Default value"] }
      },
      "usableGameActions": [
        {
          "actionId": "standard_bleed",
          "subjectId": "ffffffff-ffff-ffff-ffff-ffffffffffff",
          "providerId": "ffffffff-ffff-ffff-ffff-ffffffffffff"
        },
        {
          "actionId": "standard_hunt",
          "subjectId": "ffffffff-ffff-ffff-ffff-ffffffffffff",
          "providerId": "ffffffff-ffff-ffff-ffff-ffffffffffff"
        },
        {
          "actionId": "100845",
          "subjectId": "ffffffff-ffff-ffff-ffff-ffffffffffff",
          "providerId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        }
      ]
    },
    {
      "id": "99999999-9999-9999-9999-999999999999",
      "type": "CARD",
      "region": "IN_PLAY",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "101073",
      "evaluatedAttributes": {
        "owner": { "value": "22222222-2222-2222-2222-222222222222", "explanations": ["Entity attribute"] },
        "attachedTo": { "value": "ffffffff-ffff-ffff-ffff-ffffffffffff", "explanations": ["Entity attribute"] }
      }
    }
  ]
}
```

*(Opponent in-play minions use the exact same `evaluatedAttributes` structure as Alice's minion above, including `attachedTo` when applicable, with `usableGameActions` omitted.)*

#### Incremental Delta (`ClientSerializationMode.DIRTY` when Alice plays a hand card into `AS_IS_PLAYED` / `CANCEL_WINDOW`)

To **Alice** (`HAND -> AS_IS_PLAYED` means the card transitioned out of Alice's visible set):
```json
{
  "mode": "DIRTY",
  "game": {
    "id": "11111111-1111-1111-1111-111111111111",
    "activePlayerId": "22222222-2222-2222-2222-222222222222",
    "impulsePlayerId": "33333333-3333-3333-3333-333333333333",
    "attributes": {
      "phase": "MINION",
      "gameWindow": "CANCEL_WINDOW",
      "activePlayer": "22222222-2222-2222-2222-222222222222",
      "priorityPlayer": "33333333-3333-3333-3333-333333333333"
    }
  },
  "players": [
    {
      "id": "22222222-2222-2222-2222-222222222222",
      "attributes": {
        "name": "Alice",
        "pool": "20",
        "predator": "33333333-3333-3333-3333-333333333333",
        "prey": "33333333-3333-3333-3333-333333333333",
        "victoryPoints": "0",
        "transfers": "4",
        "masterActions": "0",
        "ousted": "false"
      },
      "evaluatedAttributes": {
        "handSize": { "value": "8", "explanations": ["Entity attribute", "+1 hand size from Elder Library"] }
      },
      "cryptCount": 8,
      "libraryCount": 58,
      "handCount": 0,
      "possibleGameActions": []
    }
  ],
  "entities": [
    {
      "id": "ffffffff-ffff-ffff-ffff-ffffffffffff",
      "type": "MINION",
      "region": "READY",
      "controllerId": "22222222-2222-2222-2222-222222222222",
      "cardId": "201557",
      "evaluatedAttributes": { "...": "..." },
      "usableGameActions": []
    }
  ],
  "removedEntityIds": [
    "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
  ]
}
```

To **Bob** for the exact same dirty cycle (Bob never saw Alice's `HAND` card `aaaaaaaa-...`, so `removedEntityIds` is **omitted** for Bob—zero UUID leak—while Bob's `players` entry for Alice updates `handCount: 0` and Bob's own `possibleGameActions` reflects cancel-window options if any):
```json
{
  "mode": "DIRTY",
  "game": {
    "id": "11111111-1111-1111-1111-111111111111",
    "activePlayerId": "22222222-2222-2222-2222-222222222222",
    "impulsePlayerId": "33333333-3333-3333-3333-333333333333",
    "attributes": {
      "phase": "MINION",
      "gameWindow": "CANCEL_WINDOW",
      "activePlayer": "22222222-2222-2222-2222-222222222222",
      "priorityPlayer": "33333333-3333-3333-3333-333333333333"
    }
  },
  "players": [
    {
      "id": "22222222-2222-2222-2222-222222222222",
      "attributes": { "...": "..." },
      "evaluatedAttributes": { "handSize": { "value": "8", "explanations": ["..."] } },
      "cryptCount": 8,
      "libraryCount": 58,
      "handCount": 0
    },
    {
      "id": "33333333-3333-3333-3333-333333333333",
      "attributes": { "...": "..." },
      "evaluatedAttributes": { "handSize": { "value": "7", "explanations": ["..."] } },
      "cryptCount": 7,
      "libraryCount": 60,
      "handCount": 7,
      "possibleGameActions": [ ... ]
    }
  ],
  "entities": []
}
```

---

## 3. Visibility, Classification & Redaction Matrix

### 3.1 Classification by `Region` & `EntityType`

In the engine, entities of the same gameplay role may carry either `CARD` or a specialized `EntityType`:
- Crypt cards drawn via [`PlayerView.drawCryptCard()`](../src/main/java/net/vekn/vtes/views/PlayerView.java#L406-L417) are `EntityType.CARD` in `Region.UNCONTROLLED`, and when influenced out by [`StandardGameActions.INFLUENCE_OUT`](../src/main/java/net/vekn/vtes/effects/StandardGameActions.java#L284-L309) move directly to `Region.READY` as `EntityType.CARD`. Tests and builders also construct `EntityType.MINION` and `EntityType.UNCONTROLLED`.
- Equipped equipment, retainers, locations, and in-play masters are `EntityType.CARD` (or `EntityType.PERMANENT`) in `Region.IN_PLAY` with `Attributes.ATTACHED_TO` pointing to their host (`MinionView`, `CardView`, or `PlayerView`).

Therefore, client projection classifies **header entities** by `EntityType` (`GAME`, `PLAYER`), skips internal/deferred entities (`GAME_ACTION`, `ACTION`, `ACTION_EFFECT`, `CONTEXT`), and classifies all card/table entities **by `Attributes.REGION`**:

| `EntityType` / `Region` | Controller (`self`) | Other Player / Spectator (`viewerPlayerId == null`) | Payload Section |
| :--- | :--- | :--- | :--- |
| `EntityType.GAME` (`Region.GAME`) | `id`, configured `attributes` | `id`, configured `attributes` | `ClientGameUpdate.game` |
| `EntityType.PLAYER` | `id`, plain `attributes`, evaluated `handSize`, counts, **`possibleGameActions`** | `id`, plain `attributes`, evaluated `handSize`, counts, **no `possibleGameActions`** | `ClientGameUpdate.players` |
| `Region.LIBRARY` | Omitted | Omitted | — |
| `Region.CRYPT` | Omitted | Omitted | — |
| `Region.AS_IS_PLAYED` | `id`, `type`, `region`, `controllerId`, `cardId`, `asIsPlayedAttributes` (`effectLevel`) | Same as self | `ClientGameUpdate.entities` |
| `EntityType.GAME_ACTION`, `ACTION`, `ACTION_EFFECT`, `REFERENDUM`, `COMBAT`, `COMBAT_EFFECT` | Typed context DTOs (`gameAction`, `action`, `referendum`, `combat`) + viewer-scoped `prompts` | Typed context DTOs; `prompts` present for active non-ousted opponent (often empty), `null` for spectators/ousted | `ClientGameUpdate.gameAction`, `action`, `referendum`, `combat`, `prompts` |
| `EntityType.CONTEXT` | Omitted *(internal)* | Omitted *(internal)* | — |
| `Region.HAND` | `id`, `type`, `region`, `controllerId`, `cardId` (no extra attributes, no actions) | Omitted | `ClientGameUpdate.entities` |
| `Region.UNCONTROLLED` | `id`, `type`, `region`, `controllerId`, `cardId`, simple `attributes` (`index`, `blood`, `capacity`), **`usableGameActions`** | Redacted: `id`, `type`, `region`, `controllerId`, **no `cardId`**, simple `attributes` (`index`, `blood`), no actions | `ClientGameUpdate.entities` |
| `Region.ASH_HEAP` | `id`, `type`, `region`, `controllerId`, `cardId` (no extra attributes, no actions) | Same as self | `ClientGameUpdate.entities` |
| `Region.REMOVED` | `id`, `type`, `region`, `controllerId`, `cardId` (no extra attributes, no actions) | Same as self | `ClientGameUpdate.entities` |
| `Region.READY`, `Region.TORPOR`, `Region.IN_PLAY`, `Region.CONTESTED` | `id`, `type`, `region`, `controllerId`, `cardId`, `evaluatedAttributes` (full `ClientValue`s incl. `attachedTo`), **`usableGameActions`** iff controlled non-contested minion | `id`, `type`, `region`, `controllerId`, `cardId`, `evaluatedAttributes` (full `ClientValue`s incl. `attachedTo`), **no `usableGameActions`** | `ClientGameUpdate.entities` |

> [!NOTE]
> What about **ousted players** in `ClientGameUpdate.players`? [`GameView.players()`](../src/main/java/net/vekn/vtes/views/GameView.java#L488-L490) lists active (non-ousted) players; however, `EntityType.PLAYER` entities remain registered in `Game` with `OUSTED = "true"`. Including all `EntityType.PLAYER` entities sorted by seating order (active ring followed by ousted players sorted by UUID) ensures clients also receive `ousted: "true"` and `victoryPoints` updates when a Methuselah is ousted. Ousted players have `cryptCount = 0`, `libraryCount = 0`, `handCount = 0`, and empty `possibleGameActions`.

### 3.2 Deterministic Ordering Rules

To ensure deterministic serialization across JSON save/load and unit tests:
1. **`players`**: Seated order starting from `GameView.players()` (active players in game order), followed by any ousted `PlayerView`s sorted by `UUID`.
2. **`entities`**: Sorted by:
   - `Region` enum ordinal,
   - `controllerId` (`UUID`, nulls last),
   - integer `Attributes.INDEX` (`Integer.MAX_VALUE` if absent),
   - `entity.id()` (`UUID`).
3. **`possibleGameActions` / `usableGameActions`**: Insertion order preserved while deduplicating on `(actionId, subjectId, providerId)`.
4. **`removedEntityIds`**: Sorted naturally by `UUID`.

---

## 4. Usable Action Discovery & `ChooseGameAction` Parity

Action discovery mirrors the exact usability and validation rules of [`GameView.newGameAction(ChooseGameAction)`](../src/main/java/net/vekn/vtes/views/GameView.java#L209-L280) and [possible-actions-and-mandatory-rules-design.md](possible-actions-and-mandatory-rules-design.md#L199-L259):

### 4.1 Complete Action Mapping Table

When the viewer (`viewerPlayerId`) exists and is **not** ousted (`!viewer.isOusted()`):

| Placement in Payload | Action Source | Filtering Check | Emitted `(actionId, subjectId, providerId)` |
| :--- | :--- | :--- | :--- |
| `[to self]` `ClientPlayer.possibleGameActions` | Assigned & permanent-provided actions on `viewer` (`viewer.gameActionEntries()`) | `entry.definition().isUsable(game, viewer)` | `(def.id(), viewer.id(), entry.providerId())` |
| `[to self]` `ClientPlayer.possibleGameActions` | Player-scoped cards in `viewer.hand()` (e.g., Masters, Events) | `card.gameActions(game)` where `def.isAssignable(game, viewer) && def.isUsable(game, viewer)` | `(def.id(), handCard.id(), handCard.id())` |
| Controlled minion `ClientEntity.usableGameActions` | Assigned & permanent-provided actions on minion `m` (`m.gameActionEntries()`) | `entry.definition().isUsable(game, m)` | `(def.id(), m.id(), entry.providerId())` |
| Controlled minion `ClientEntity.usableGameActions` | Minion-scoped cards in `viewer.hand()` (Action, Modifier, Reaction, Combat, Equipment, Ally, Retainer) | `card.gameActions(game)` where `def.isAssignable(game, m) && def.isUsable(game, m)` | `(def.id(), m.id(), handCard.id())` |
| Controlled uncontrolled `ClientEntity.usableGameActions` | Assigned actions on uncontrolled card `u` (`u.gameActionEntries()`, e.g. `INFLUENCE_TO/FROM/OUT`) | `entry.definition().isUsable(game, u)` | `(def.id(), u.id(), entry.providerId())` |

### 4.2 Critical Implementation Details

1. **Detecting Controlled Minions Correctly**:
   A minion eligible for `usableGameActions` must satisfy **all** of:
   - Controlled by `viewerPlayerId`,
   - `view.isInPlay() && !view.isContested()`,
   - [`CardRequirements.isMinion().test(game, view)`](../src/main/java/net/vekn/vtes/cards/CardRequirements.java#L163-L169) is `true`.
   Checking `CardRequirements.isMinion()` rather than only `EntityType.MINION` is essential because influenced-out vampires via `StandardGameActions.INFLUENCE_OUT` remain `EntityType.CARD` in `Region.READY` (as do ally `Card`s).
2. **Non-Minion Controlled Permanents**:
   Locations, Equipment, Retainers, and in-play Masters controlled by the viewer do **not** receive `usableGameActions` (`usableGameActions == null`), per requirement; actions provided *by* those permanents appear on the hosting minion (with `providerId = permanent.id()`) or on `ClientPlayer.possibleGameActions` (with `providerId = permanent.id()`).
3. **Preserving `providerId` in `GameActionMap` & `View`**:
   Currently [`GameActionMap`](../src/main/java/net/vekn/vtes/model/GameActionMap.java#L17-L170) keys internally by `(providerId, gameActionId)` but its public `.values()` method discards `providerId`. Batch 1 exposes:
   - `public record GameActionEntry(UUID providerId, GameActionDefinition definition)` and `public List<GameActionEntry> entries()` on `GameActionMap`,
   - `public List<GameActionMap.GameActionEntry> gameActionEntries()` on [`View`](../src/main/java/net/vekn/vtes/views/View.java#L729-L743).
4. **Deduplication**:
   Within each list (`possibleGameActions` or a minion's `usableGameActions`), actions are deduplicated by `ClientChooseAction(actionId, subjectId, providerId)` preserving insertion order. Different physical copies of the same hand card (e.g., two copies of *Conditioning* in hand) have distinct `providerId`s (`handCard1.id` vs `handCard2.id`) and remain distinguishable.

---

## 5. Configurable Attribute Profile (`ClientSerializationProfile`)

To let serialized attributes expand smoothly as new rules are implemented, attribute selection is encapsulated in an immutable configuration object `ClientSerializationProfile` with a fluent `Builder`, `ClientSerializationProfile.standard()`, and `toBuilder()`:

### 5.1 Default Attribute Sets (`ClientSerializationProfile.standard()`)

Constants from [`Attributes.java`](../src/main/java/net/vekn/vtes/views/Attributes.java#L6-L166):

| Category | Storage / DTO Target | Default Attributes & Optional Defaults |
| :--- | :--- | :--- |
| **`gameAttributes`** (`Set<String>`) | `ClientGame.attributes` (raw `Entity`/view strings, non-null) | `ROUND`, `ACTIVE_PLAYER`, `PHASE`, `GAME_WINDOW`, `PRIORITY_PLAYER`, `GAME_ACTION`, `CURRENT_ACTION`, `CURRENT_REFERENDUM`, `CURRENT_COMBAT`, `EDGE_HOLDER`, `EDGE_UNLOCK_USED` |
| **`playerAttributes`** (`Set<String>`) | `ClientPlayer.attributes` (raw `Entity`/view strings, non-null) | `PLAYER_NAME` (`"name"`), `POOL`, `PREDATOR`, `PREY`, `VICTORY_POINTS`, `TRANSFERS`, `MASTER_ACTIONS`, `OUSTED` |
| **`playerEvaluatedAttributes`** (`Map<String, String>`) | `ClientPlayer.evaluatedAttributes` via `player.value(attr, default)` | `HAND_SIZE -> "0"`, `VOTES -> null` |
| **`inPlayAttributes`** (`Map<String, String>`) | `ClientEntity.evaluatedAttributes` for `READY`, `TORPOR`, `INCAPACITATED`, `IN_PLAY`, `CONTESTED` via `view.value(attr, default)` | `OWNER`, `ATTACHED_TO`, `EFFECT_LEVEL`, `CONTESTED`, `LOCKED`, `BLOOD`, `CAPACITY`, `LIFE`, `CLAN`, `SECT`, `TITLE`, `BLEED_AMOUNT`, `STEALTH`, `INTERCEPT`, `STRENGTH`, `HUNT_AMOUNT`, `VOTES`, and all `Disciplines.ALL` *(default `null` unless overridden per minion below)* |
| **`minionEvaluatedDefaults`** (`Map<String, String>`) | Default fallback passed to `view.value(attr, default)` when projecting a minion (`isMinion()`) in play | `BLOOD -> "0"`, `LOCKED -> "false"`, `BLEED_AMOUNT -> "1"`, `STEALTH -> "0"`, `INTERCEPT -> "0"`, `STRENGTH -> "1"`, `HUNT_AMOUNT -> "1"` |
| **`uncontrolledSelfAttributes`** (`Set<String>`) | `ClientEntity.attributes` (simple `Map<String, String>`) for viewer's own `UNCONTROLLED` | `INDEX`, `BLOOD`, `CAPACITY` |
| **`uncontrolledOtherAttributes`** (`Set<String>`) | `ClientEntity.attributes` (simple `Map<String, String>`) for opponent `UNCONTROLLED` (redacted) | `INDEX`, `BLOOD` *(intentionally excludes `CAPACITY` and `OWNER`/`CARD_ID`)* |
| **`handAttributes`** (`Set<String>`) | `ClientEntity.attributes` for viewer's `HAND` | `Set.of()` *(empty -> `attributes` is `null`/omitted)* |
| **`ashHeapAttributes`** (`Set<String>`) | `ClientEntity.attributes` for `ASH_HEAP` | `Set.of()` *(empty -> `attributes` is `null`/omitted)* |
| **`removedAttributes`** (`Set<String>`) | `ClientEntity.attributes` for `REMOVED` | `Set.of()` *(empty -> `attributes` is `null`/omitted)* |
| **`asIsPlayedAttributes`** (`Set<String>`) | `ClientEntity.attributes` for `AS_IS_PLAYED` | `EFFECT_LEVEL` |

### 5.2 Evaluation & Omission Rules

- **Non-null emission**: For every configured attribute key:
  - In plain maps (`game.attributes`, `player.attributes`, `entity.attributes`), entries whose evaluated raw `view.get(key)` is `null` are omitted. If the resulting map for `entity.attributes` is empty (as in `HAND`, `ASH_HEAP`, `REMOVED`), `ClientEntity.attributes` is set to `null` (omitted from JSON).
  - In evaluated maps (`player.evaluatedAttributes`, `entity.evaluatedAttributes`), `Value<String> val = view.value(key, resolvedDefault)` is called; if `val.value() == null`, that key is omitted!
- **Why `minionEvaluatedDefaults` matters for `Value` modifiers**:
  An equipment card such as *Laptop Computer* adds `NumericAttributeEffect(Attributes.BLEED_AMOUNT, +1, ...)` onto an attached vampire. A vampire entity does not store `bleedAmount = "1"` on its `Entity`; calling `minion.value("bleedAmount", "1")` yields `ClientValue("2", ["Default value", "+1 ..."])`, while leaving `Laptop Computer` itself (`inPlayAttributes` default `null`) without a spurious `"bleedAmount": "1"` attribute.
- **Why `ATTACHED_TO` is included in `inPlayAttributes`**:
  Equipped Equipment, Retainers, and aura/master cards attached to minions or players reside in `Region.IN_PLAY` and reference their host via `Attributes.ATTACHED_TO`. Evaluating `ATTACHED_TO` guarantees clients always know which minion/player holds each attached card, even if future effects alter attachment dynamically.

---

## 6. `ALL` vs. `DIRTY` (Delta) Mode & Engine Dirty-Tracking Design

### 6.1 Serializer Entry Points (`ClientStateSerializer`)

```java
ClientStateSerializer serializer = ClientStateSerializer.builder()
        .profile(ClientSerializationProfile.standard()) // optional; defaults to standard()
        .objectMapper(customMapper)                     // optional; defaults to game.objectMapper()
        .build();

ClientGameUpdate fullUpdate  = serializer.project(game, viewerPlayerId, ClientSerializationMode.ALL);
ClientGameUpdate deltaUpdate = serializer.project(game, viewerPlayerId, ClientSerializationMode.DIRTY);

String fullJson  = serializer.toJson(game, viewerPlayerId, ClientSerializationMode.ALL);
String deltaJson = serializer.toJson(game, viewerPlayerId, ClientSerializationMode.DIRTY);
```

Additional convenience overloads:
- `project(Game, PlayerView, ClientSerializationMode)` / `toJson(Game, PlayerView, ClientSerializationMode)`
- `project(Game, UUID)` / `toJson(Game, UUID)` (defaulting to `ClientSerializationMode.ALL`)
- Spectator mode: passing `(UUID) null` (or `(PlayerView) null`) projects public table state with all private player hands, opponent uncontrolled `cardId`s, and all actions omitted.

**Broadcast Cycle Usage**:
```java
for (PlayerView player : game.view().players()) {
    String payload = serializer.toJson(game, player.id(), ClientSerializationMode.DIRTY);
    transport.sendTo(player.playerExternalId(), payload);
}
game.clearDirty();
```

### 6.2 Engine Dirty-Tracking Enhancements ([`Game.java`](../src/main/java/net/vekn/vtes/Game.java) & [`View.java`](../src/main/java/net/vekn/vtes/views/View.java))

Currently [`Game.dirtyEntities()`](../src/main/java/net/vekn/vtes/Game.java#L298-L312) is package-private (`Set<UUID>`) with three gaps that would break `DIRTY` delta accuracy. Batch 1 closes all three cleanly without persisting any transient state into `Entity`:

#### 1. Public Dirty-Cycle & Mapper Accessors on `Game`
Promote `dirtyEntities()`, `hasDirtyEntities()`, and `clearDirty()` to `public` with full Javadoc, and expose `public ObjectMapper objectMapper()` delegating to `environment.objectMapper()`.

#### 2. Host Dirty Propagation for Derived `Value` Attributes
Attaching, detaching, removing, or suppressing an attached card alters evaluated `Value` attributes (`bleedAmount`, `stealth`, `intercept`, `handSize`, etc.) on the **host** (`MinionView` or `PlayerView`) without mutating the host entity's own raw attributes. Therefore:
- [`View.attachView(View)`](../src/main/java/net/vekn/vtes/views/View.java#L419-L432) and [`View.detachView(View)`](../src/main/java/net/vekn/vtes/views/View.java#L440-L454) mark host `this` dirty (`markDirty()`).
- [`Game.removeEntity(UUID)`](../src/main/java/net/vekn/vtes/Game.java#L396-L411) marks `hostId` dirty (when present and not being removed itself) before removing the entity.
- [`View.addAttributeEffect`](../src/main/java/net/vekn/vtes/views/View.java#L462-L490), `removeAttributeEffect`, and `clearAttributeEffects` mark both `this` dirty and its `attachedTo()` host dirty (if attached).
- [`View.onAttributeChanged`](../src/main/java/net/vekn/vtes/views/View.java#L905-L923), when `REGION`, `CONTESTED`, or `EFFECT_LEVEL` changes on an attached card (e.g., an attached equipment becomes `CONTESTED` or burns to `ASH_HEAP`), marks its `attachedTo()` host dirty if present.

#### 3. Leak-Free `removedEntityIds` via Transient `DirtyOrigin` Snapshots
When a visible card leaves the game (`Game.removeEntity`) or moves into a region hidden from a viewer (e.g., `HAND -> AS_IS_PLAYED`, `ASH_HEAP -> LIBRARY`), that viewer's client must remove the stale UUID from its local store. At the same time, cards moving *from* hidden zones (`LIBRARY -> LIBRARY` shuffle, `LIBRARY -> HAND` for an opponent) must **never** leak their UUIDs into opponent deltas.

`Game` tracks two transient per-cycle maps (cleared alongside `dirtyEntities` in `game.clearDirty()` and never stored in `Entity`):
```java
record DirtyOrigin(EntityType type, Region region, UUID controllerId) { }

private final Map<UUID, DirtyOrigin> dirtyOrigins = new HashMap<>();
private final Map<UUID, DirtyOrigin> removedOrigins = new HashMap<>();
```
- **Before mutating `REGION` or `CONTROLLER` in [`View.set(String, String)`](../src/main/java/net/vekn/vtes/views/View.java#L122-L132)**: if `!attribute.equals(Attributes.INDEX)`, call `game.recordDirtyOrigin(this)` which does `dirtyOrigins.putIfAbsent(view.id(), currentOrigin)`—preserving the entity's **initial** visibility classification at the start of the dirty cycle even if it transitions across multiple regions within one event chain (e.g., `HAND -> AS_IS_PLAYED -> ASH_HEAP`).
- **On [`Game.registerEntity(Entity)`](../src/main/java/net/vekn/vtes/Game.java#L336-L350)**: does **not** record a `DirtyOrigin` (brand-new entities could not have been previously held by a client unless they already existed prior to this cycle).
- **On [`Game.removeEntity(UUID)`](../src/main/java/net/vekn/vtes/Game.java#L396-L411)**: before deleting from `entities`/`views`, captures `DirtyOrigin origin = dirtyOrigins.getOrDefault(entityId, currentOrigin)` into `removedOrigins.putIfAbsent(entityId, origin)`.
- **Evaluating `removedEntityIds` for `viewerPlayerId` in `DIRTY` mode**:
  For each `(entityId, preCycleOrigin)` in `removedOrigins` unioned with `dirtyOrigins` (where `entityId` is either no longer registered in `game` OR its *current* `(type, region, controllerId)` is NOT visible to `viewerPlayerId`):
  Include `entityId` in `removedEntityIds` **if and only if** `isVisibleToViewer(preCycleOrigin.type(), preCycleOrigin.region(), preCycleOrigin.controllerId(), viewerPlayerId)` is `true`!

**Security & Correctness Trace Across Scenarios**:

| Scenario | Pre-cycle `DirtyOrigin` | Post-cycle State | Alice (`viewer = Alice`) | Bob (`viewer = Bob`) |
| :--- | :--- | :--- | :--- | :--- |
| Bob shuffles library (`INDEX` only, `LIBRARY -> LIBRARY`) | `(CARD, LIBRARY, Bob)` | `(CARD, LIBRARY, Bob)` | Omitted everywhere | Omitted everywhere |
| Alice draws card (`LIBRARY -> HAND`) | `(CARD, LIBRARY, Alice)` | `(CARD, HAND, Alice)` | Appears in `entities` + Alice `handCount++` | **Omitted** from `entities` & `removedEntityIds`; sees Alice `libraryCount--`, `handCount++` |
| Alice plays card (`HAND -> AS_IS_PLAYED`) | `(CARD, HAND, Alice)` | `(CARD, AS_IS_PLAYED, Alice)` | In `removedEntityIds` + Alice `handCount--` | **Omitted** from `removedEntityIds`; sees Alice `handCount--` |
| Alice plays Master directly (`HAND -> AS_IS_PLAYED -> ASH_HEAP` within 1 cycle) | `(CARD, HAND, Alice)` | `(CARD, ASH_HEAP, Alice)` | Present in `entities` (`region: ASH_HEAP`), **not** in `removedEntityIds` | Present in `entities` (`region: ASH_HEAP`) |
| Equipment burned via `burn()` (`IN_PLAY -> ASH_HEAP`) | `(CARD, IN_PLAY, Alice)` | `(CARD, ASH_HEAP, Alice)` | Present in `entities` (`region: ASH_HEAP`), plus host minion updated | Present in `entities` (`region: ASH_HEAP`), plus host minion updated |
| Card removed permanently from play (`Game.removeEntity`) | `(CARD, IN_PLAY, Alice)` | Removed from `game` | In `removedEntityIds` | In `removedEntityIds` |
| Hidden library card removed via `Game.removeEntity` | `(CARD, LIBRARY, Alice)` | Removed from `game` | **Omitted** (was `LIBRARY`) + Alice `libraryCount--` | **Omitted** (was `LIBRARY`) + Alice `libraryCount--` |

#### 4. Delta Selection Rules in `ClientStateSerializer` (`DIRTY` Mode)

For a given `viewerPlayerId` in `ClientSerializationMode.DIRTY`:
1. **`game` header**: Included when `game.isDirty(game.id())` **or** any context entity (`GAME_ACTION`, `ACTION`, `ACTION_EFFECT`, `REFERENDUM`, `COMBAT`, `COMBAT_EFFECT`) is dirty/removed, so `ClientGame.activePlayerId` and `ClientGame.impulsePlayerId` (resolved in precedence order: `GATHERING_ARGUMENTS` controller > `CANCEL_WINDOW` `priorityPlayerId` > `CombatView.impulsePlayerId` > `ReferendumView.impulsePlayerId` > `ActionView.impulsePlayerId` > `priorityPlayerId` / `ACTIVE_PLAYER`) stay fresh even when an impulse transfer only mutates a child context entity.
2. **Global action-context invalidation check**:
   `actionContextChanged` is `true` when any of:
   - `game.isDirty(game.id())` (e.g., `PHASE`, `GAME_WINDOW`, `ACTIVE_PLAYER`, `PRIORITY_PLAYER`, `CURRENT_ACTION`, or `GAME_ACTION` changed),
   - Any dirty or removed entity has `EntityType.ACTION`, `EntityType.ACTION_EFFECT`, or `EntityType.GAME_ACTION`,
   - `viewerPlayerId != null` and the viewer's `PlayerView` is dirty, OR any card/minion controlled by (or formerly controlled by via `DirtyOrigin`) the viewer is dirty/removed (e.g., viewer locked a minion, gained/lost pool, drew/played a hand card, or used a once-per-phase action).
3. **`players` list**:
   A `PlayerView p` (seating-ordered) is included iff:
   - `game.isDirty(p.id())`, OR
   - Any dirty or removed entity currently has or had (`DirtyOrigin`) `controllerId == p.id()` (keeps `cryptCount`, `libraryCount`, `handCount` accurate even when a hidden card moves without mutating the `Player` entity!), OR
   - `p.id().equals(viewerPlayerId) && actionContextChanged` (keeps `[to self] possibleGameActions` up to date).
4. **`entities` list**:
   A visible `View v` is included iff:
   - `game.isDirty(v.id())`, OR
   - `actionContextChanged && viewerPlayerId != null` and `viewerPlayerId` controls `v`, AND `v` is either a non-contested in-play minion (`isMinion && isInPlay && !isContested`) or in `Region.UNCONTROLLED` (so `usableGameActions` on controlled minions and uncontrolled slots update immediately on phase/window/pool/hand changes, **without** resending opponent minions, opponent boards, ash heaps, removed cards, or viewer hand cards that weren't themselves dirty!).
5. **`removedEntityIds`**:
   Computed via `DirtyOrigin` visibility transition check (Section 6.2.3), emitted as `null` when empty.

---

## 7. Implementation Plan (`<= 10` Files per Batch)

Implementation is split into three focused batches, each within the `<= 10` files repository guideline and verified by strict JDK 24 compilation, `javadoc -Xdoclint:all`, and full unit tests:

### Batch 1 — Engine `GameActionEntry` & Dirty-Tracking Foundation (5 files)
1. `src/main/java/net/vekn/vtes/model/GameActionMap.java`: add `GameActionEntry(UUID providerId, GameActionDefinition definition)` record and `List<GameActionEntry> entries()`.
2. `src/main/java/net/vekn/vtes/views/View.java`: add `List<GameActionMap.GameActionEntry> gameActionEntries()`, host dirty propagation (`attachView`, `detachView`, `addAttributeEffect`, `removeAttributeEffect`, `clearAttributeEffects`, `onAttributeChanged`), and pre-mutation `game.recordDirtyOrigin(this)` on non-`INDEX` updates.
3. `src/main/java/net/vekn/vtes/Game.java`: promote `dirtyEntities()`, `hasDirtyEntities()`, `clearDirty()` to `public` with Javadoc; add `public ObjectMapper objectMapper()`; add transient `DirtyOrigin`, `dirtyOrigins`, and `removedOrigins` tracking captured on `View` attribute mutations and `removeEntity`, cleared on `clearDirty()`.
4. `src/test/java/net/vekn/vtes/model/GameActionMapTest.java`: unit test `GameActionEntry` and `entries()` preservation of distinct providers.
5. `src/test/java/net/vekn/vtes/GameDirtyTrackingTest.java`: new test suite verifying host dirty propagation on attach/detach/attribute-effect/burn, `DirtyOrigin` preservation across multi-hop transitions (`HAND -> AS_IS_PLAYED -> ASH_HEAP`), `removeEntity` cleanup, and `clearDirty()`.

### Batch 2 — Client DTOs & `ClientSerializationProfile` (9 files)
Package `src/main/java/net/vekn/vtes/client/`:
1. `ClientSerializationMode.java`
2. `ClientValue.java`
3. `ClientChooseAction.java`
4. `ClientGame.java`
5. `ClientPlayer.java`
6. `ClientEntity.java`
7. `ClientGameUpdate.java`
8. `ClientSerializationProfile.java` (fluent `Builder`, `standard()`, `toBuilder()`, accessors without `get`/`set`)
9. `src/test/java/net/vekn/vtes/client/ClientSerializationProfileTest.java` + Jackson serialization checks for every DTO (`NON_NULL` omission, defensive immutability, builder overrides).

### Batch 3 — `ClientStateSerializer` & Comprehensive Projection/Delta Tests (2 files)
1. `src/main/java/net/vekn/vtes/client/ClientStateSerializer.java`: fluent builder (`profile`, `objectMapper`), `project(...)`, `toJson(...)`, deterministic sorting, redaction, `Value` audit trails (`handSize`, `attachedTo`, `minionEvaluatedDefaults`), `ChooseGameAction` parity discovery, and `DIRTY` delta + leak-free `removedEntityIds`.
2. `src/test/java/net/vekn/vtes/client/ClientStateSerializerTest.java`:
   - `[to self]` vs `[to others]` vs spectator (`null` viewer) projection isolation.
   - `LIBRARY` & `CRYPT` always excluded; `HAND` visible only to controller with no extra attributes; `ASH_HEAP` & `REMOVED` visible to all with no extra attributes; `AS_IS_PLAYED`, `ACTION`, `ACTION_EFFECT`, `GAME_ACTION` omitted; `UNCONTROLLED` full + actions to controller vs redacted (`cardId` and `capacity` hidden, `index` and `blood` exposed) to others.
   - In-play entities (`READY`, `TORPOR`, `IN_PLAY`, `CONTESTED`): `evaluatedAttributes` including `attachedTo` and modifier explanations (*Laptop Computer* `+1 bleedAmount`, *Elder Library* `+1 handSize`); `usableGameActions` strictly on controlled non-contested minions (both `EntityType.MINION` and influenced-out `EntityType.CARD`) including hand-card plays and provided equipment actions; round-trip reconstruction of `ChooseGameAction` processed through `game.input().receive(...)`.
   - `DIRTY` mode cycle: play card (`HAND -> AS_IS_PLAYED`) emits `removedEntityIds` only to controller and zero leaked UUIDs to opponent; attach/burn equipment propagates `attachedTo` & modified `bleedAmount` on host; phase change refreshes viewer `usableGameActions` without resending opponent boards or ash heaps; multi-player broadcast before single `game.clearDirty()`; initial join / reconnect via `ALL` after `DIRTY` mutations.

---

- **Verification Criteria** (`-Xlint:all,-processing,-serial -Werror`, `-Xdoclint:all -quiet`, and full `mvn -o clean test`) apply across all client projection and messaging modules.

---

## 9. Finalized Context DTOs, Prompts & Outbound Messaging

### 9.1 Typed Context & Prompt Fields on `ClientGameUpdate`

`ClientGameUpdate` carries five optional fields alongside `mode`, `game`, `players`, `entities`, and `removedEntityIds`:
- **`gameAction`** ([`ClientGameAction`](../src/main/java/net/vekn/vtes/client/ClientGameAction.java)): Active top-of-stack action metadata, `currentArgumentName`, `remainingArgumentNames`, and gathered `arguments`.
- **`action`** ([`ClientAction`](../src/main/java/net/vekn/vtes/client/ClientAction.java)): Ongoing minion action state, targets, blocker order/declines/attempts, impulse, live evaluated `stealth`/`intercept`/`bleedAmount`/`huntAmount`, and ordered [`ClientActionEffect`](../src/main/java/net/vekn/vtes/client/ClientActionEffect.java) entries.
- **`referendum`** ([`ClientReferendum`](../src/main/java/net/vekn/vtes/client/ClientReferendum.java)): Active political vote totals (standard, Priscus 3-vote block, combined effective totals, ballots), Edge-burn status, abstaining minions, and structured [`ClientCastVote`](../src/main/java/net/vekn/vtes/client/ClientCastVote.java) / [`ClientCastBallot`](../src/main/java/net/vekn/vtes/client/ClientCastBallot.java) records.
- **`combat`** ([`ClientCombat`](../src/main/java/net/vekn/vtes/client/ClientCombat.java)): Active combat round, step, range, strike pass, impulse, live evaluated strengths, [`ClientDeclaredStrike`](../src/main/java/net/vekn/vtes/client/ClientDeclaredStrike.java)s, [`ClientDamagePacket`](../src/main/java/net/vekn/vtes/client/ClientDamagePacket.java)s, [`ClientPendingRegionChange`](../src/main/java/net/vekn/vtes/client/ClientPendingRegionChange.java)s, and [`ClientCombatEffect`](../src/main/java/net/vekn/vtes/client/ClientCombatEffect.java)s.
- **`prompts`** ([`ClientPrompts`](../src/main/java/net/vekn/vtes/client/ClientPrompts.java)): Viewer-scoped container holding [`ClientArgumentPrompt`](../src/main/java/net/vekn/vtes/client/ClientArgumentPrompt.java), [`ClientActionPrompt`](../src/main/java/net/vekn/vtes/client/ClientActionPrompt.java), [`ClientReferendumPrompt`](../src/main/java/net/vekn/vtes/client/ClientReferendumPrompt.java), and [`ClientCombatPrompt`](../src/main/java/net/vekn/vtes/client/ClientCombatPrompt.java). Omitted (`null`) for spectators and ousted players; emitted as `ClientPrompts.empty()` (`{}`) in `DIRTY` mode when context changes clear prior prompts so clients reset UI controls deterministically.
  - **`ClientArgumentPrompt.spec` (`ArgumentPromptSpec`)**: When the active top-of-stack `GameActionView` enters `GATHERING_ARGUMENTS`, `GameActionArgument.evaluate(GameActionView)` stores an evaluated polymorphic [`ArgumentPromptSpec`](../src/main/java/net/vekn/vtes/client/ArgumentPromptSpec.java) on the action entity (`NUMBER_RANGE`, `ENTITY_CHOICE` collapsing players and in-play permanents/minions/cards with `entityTypes`/`candidateIds`, `ALLOCATION`, or `OPTION_CHOICE` with domain `CLAN` etc.), plus optional `sourceCardId` and `actionName`. `ClientStateSerializer` projects it read-only to the prompted viewer (`argumentPromptPlayerId()`), who answers with `ProvideGameActionArgument` carrying a typed [`ArgumentValue`](../src/main/java/net/vekn/vtes/messages/ArgumentValue.java) (`NUMBER`, `ENTITIES`, `ALLOCATION`, `OPTIONS`) and canonical `value`.

### 9.2 Inbound vs. Outbound `GameMessage` Hierarchy & Dispatch

- **`GameMessage`** (`@JsonTypeInfo` / `@JsonSubTypes`): Shared polymorphic base (`gameId()`, nullable `playerId()`).
- **`InboundGameMessage extends GameMessage`**: Client-to-engine commands carrying `handle(GameMessageHandler)` and accepted exclusively by `GameInput.receive(UUID, InboundGameMessage)`.
- **`OutboundGameMessage extends GameMessage`**: Engine-to-client messages adding monotonic `long sequence()` and `isSpectator()` (`playerId() == null`), dispatched exclusively through `GameOutput.send(UUID, OutboundGameMessage)`.
- **`GameStateMessage implements OutboundGameMessage`**: Carries `(gameId, nullable playerId, sequence, ClientGameUpdate state)` with `@JsonInclude(NON_NULL)`.
- **Explicit Caller-Driven Dispatch on [`Game`](../src/main/java/net/vekn/vtes/Game.java)**:
  - `sendGameState()`, `sendGameState(mode)`, and `sendGameState(mode, spectatorExternalIds)` assign a shared persisted monotonic `Attributes.MESSAGE_SEQUENCE` across all non-empty recipients before clearing dirty state (`GameView.advanceMessageSequence()` persists directly on the entity without dirtying `GameView`).
  - `sendGameState(playerId/PlayerView, mode)` and `sendGameStateToSpectator(spectatorExternalId, mode)` target a single reconnect/initial subscriber without advancing the broadcast sequence or clearing pending dirty state.
