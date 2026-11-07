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

## Testing & Quality
- All methods should be unit tested. Do not commit code that is not tested.
- Code must pass SonarLint / SonarQube analysis. Fix all warnings and issues.

## Code Change Workflow
- **Plan:** Describe what parts the intended change will affect. Allow clarification of intent before proceeding.
- **Evaluation:** If the change is affecting more then 10 files at a time, we need to split it into more changes.5
- **Test**: Existing and added test cases must succeed