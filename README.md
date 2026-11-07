# VTES Engine

Vampire: The Eternal Struggle (VTES) rules engine and card library implemented in Java.

## Overview

VTES Engine is an in-progress game rules engine that models the rules of the *Vampire: The Eternal Struggle* customizable card game as described in the official rulebook. It manages card definitions, game state, entity attributes, views, and an event-driven queue for resolving actions and card interactions.

Key characteristics:
- **State Representation:** Entity-attribute model with view projections (`GameView`, `PlayerView`, `MinionView`, `CardView`, etc.).
- **Serialization:** Designed to keep game state fully serializable and deserializable at all times.
- **Card Library:** Built-in standard cards database and card builder matching card data from [KRCG VTES JSON](https://static.krcg.org/data/vtes.json).
- **Architecture:** Prefers composition over inheritance and fluent builder APIs.

---

## Tech Stack

- **Language:** Java 24 (JDK 24)
- **Build System & Package Manager:** Apache Maven 3.9+
- **Core Libraries & Frameworks:**
  - [Google Guava](https://github.com/google/guava) (Utilities & collections)
  - [Jackson](https://github.com/FasterXML/jackson) (`jackson-databind`, `jackson-annotations` for JSON data/serialization)
  - [Project Lombok](https://projectlombok.org/) (Boilerplate reduction)
  - [SLF4J](https://www.slf4j.org/) & [Logback](https://logback.qos.ch/) (Logging)
- **Testing:**
  - [JUnit 5 (Jupiter)](https://junit.org/junit5/)
  - [Mockito](https://site.mockito.org/) (`mockito-core`, `mockito-junit-jupiter`)
  - [AssertJ](https://assertj.github.io/doc/) (`assertj-core`)

---

## Requirements

- **Java Development Kit (JDK):** Version 24 or newer
- **Apache Maven:** Version 3.9 or newer

Ensure `java -version` and `mvn -version` point to compatible installations.

---

## Setup & Build Commands

Clone the repository and build using Maven:

### Compile
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Full Verification & Package
```bash
mvn clean verify
```

### Package JAR
```bash
mvn clean package
```

---

## Scripts

Currently, standard Apache Maven commands manage the build lifecycle and testing.
- `mvn clean compile` — Compiles the source files.
- `mvn test` — Executes JUnit 5 unit tests.
- `mvn clean verify` — Executes verification and tests against the compiled artifacts.
- `TODO:` Add CI/CD automation workflows (e.g., GitHub Actions) and helper scripts (e.g., card data sync scripts).

---

## Environment Variables

- `JAVA_HOME` — Path to your JDK 24 installation.
- `MAVEN_HOME` / `M2_HOME` — Path to your Apache Maven installation (optional if `mvn` is on `PATH`).
- *Runtime Application Variables:* None currently required for the core rules engine library.
  - `TODO:` Define environment variables if external services (card data sync, web/WebSocket server, persistence backends) are integrated.

---

## Entry Points & Usage

`vtes-engine` is currently structured as a Java library without a standalone CLI or server executable.

### Instantiating the Game Engine

You can initialize and drive the engine programmatically:

```java
import java.util.UUID;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Views;

// 1. Initialize environment with standard card database and views
var cards = StandardCards.create();
var views = Views.instance();
var environment = new Environment(cards, views);

// 2. Build game instance with initial entities
UUID gameId = UUID.randomUUID();
Game game = new Game.Builder()
        .environment(environment)
        .id(gameId)
        .build();

// 3. Process event queue
while (game.handleEvent()) {
    // Process game events
}
```

- `TODO:` Implement a standalone CLI runner or game server entry point (`main()` method).

---

## Tests

Unit tests are written using JUnit 5, AssertJ, and Mockito.

To run all unit tests:
```bash
mvn test
```

Test coverage includes:
- **Game Engine & State:** `GameTest`, `GameViewTest`, `ViewTest`
- **Events & Queue:** `GameEventQueueTest`, `GameEventHandlerTest`, `DrawToHandSizeEventTest`
- **Cards & Disciplines:** `CardImplTest`, `DisciplineHelperTest`, `StandardCardsTest`, `DisciplineLevelTest`

---

## Project Structure

```text
.
├── pom.xml                               # Maven project descriptor & dependencies
├── AGENTS.md                             # Repository rules & architecture directives
├── README.md                             # Project documentation
├── docs/
│   └── requirements_roadmap.md           # Card requirements & engine roadmap
└── src/
    ├── main/
    │   ├── java/net/vekn/vtes/
    │   │   ├── Game.java                 # Core game orchestrator & builder
    │   │   ├── Environment.java          # Card repository and view mappings provider
    │   │   ├── EntitiesProvider.java     # Entity lookup interface
    │   │   ├── GameOperation.java        # Operation abstraction on game state
    │   │   ├── cards/                    # Card models, builder, repository & standard card sets
    │   │   ├── effects/                  # Card effects and game action definitions
    │   │   ├── enums/                    # Domain enums (Clan, Sect, Title, Region, etc.)
    │   │   ├── events/                   # Event queue and event handlers
    │   │   ├── exceptions/               # Domain-specific exception types
    │   │   ├── messages/                 # Game communication & action messages
    │   │   ├── model/                    # Entity-attribute core model
    │   │   ├── triggers/                 # Reactive game trigger functions
    │   │   ├── utils/                    # Conversion & string utilities
    │   │   └── views/                    # Projection views for entities (Player, Minion, Card, etc.)
    │   └── resources/                    # Application resources
    └── test/
        ├── java/net/vekn/vtes/           # Unit tests and test utilities
        └── resources/                    # Test resources
```

---

## License

`TODO:` Specify open-source or proprietary license (e.g., MIT, Apache-2.0, etc.).
