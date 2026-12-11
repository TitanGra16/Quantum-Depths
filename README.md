# Quantum Depths

Quantum Depths is a turn-based, text-based dungeon role-playing game built in Java. Players form a party, explore a randomly populated dungeon, fight monsters, collect equipment and treasure, interact with merchants, complete quests, and save or reload a game.

![Quantum Depths console intro screen](./image.png)

## Project background

This project was created as a group assignment for the Object-Oriented Programming Laboratory course at the University of L'Aquila. It was recovered from a local copy; the original Git history was not available, so this repository preserves the recovered source without reconstructing or fabricating past commits.

The application is a university project and a work in progress, not a production-ready game. Its command-line flows are interactive, and the automated tests do not cover every complete gameplay path.

## Features

- Create a party and choose a difficulty.
- Explore a grid-based dungeon with randomly generated rooms, encounters, traps, treasure, and hidden passages.
- Take turns in combat; use weapons, spells, equipment, and consumable items.
- Manage inventory, trade with merchants, and progress through quests.
- Save, load, and delete named games as JSON files.

## Technology and design

- Java 21
- Maven, with a Maven Wrapper pinned to 3.9.15
- JUnit 5
- Jackson for JSON persistence
- Log4j 2 for application logging
- Lombok for selected generated boilerplate

The code is organized as a console application with separate model, service, and view packages. `runner.Runner` starts the application; `GameManager` coordinates the game loop, services implement game and persistence operations, and views handle console interaction. The `datamodel` package contains game state, players, rooms, maps, items, and quests.

Object-oriented concepts in the code include entity inheritance, interfaces for combat operations, encapsulated game objects, enums for game state and actions, and functional interfaces for spell and consumable effects. `FileServiceImpl` uses a singleton-style accessor. The code also includes service and utility classes; this description does not imply a broader architecture or design pattern that is not present.

```mermaid
flowchart LR
    Runner[runner.Runner] --> Manager[service.impl.GameManager]
    Runner --> Views[view]
    Manager --> Services[service]
    Manager --> Views
    Services --> Model[datamodel]
    GameService[GameService] --> StateService[GameStateService]
    StateService --> FileService[FileServiceImpl]
    FileService --> Jackson[Jackson JSON]
    Views --> Input[GameInputManager]
```

The original [Draw.io class diagram](./class-diagram/DungeonQuestFinal.drawio) is retained unchanged as historical documentation. Its package-level structure corresponds to the source layout, but individual class details may not reflect every later change.

## Build, test, and run

Requirements: a Java 21 JDK and network access on the first Wrapper run so Maven and dependencies can be downloaded.

```bash
git clone https://github.com/TitanGra16/Quantum-Depths.git
cd Quantum-Depths/dungeon-quest
./mvnw clean verify
./mvnw exec:java
```

On Windows, use `.\mvnw.cmd` in place of `./mvnw`. To run the test suite separately:

```bash
./mvnw clean test
```

The Maven project is in `dungeon-quest/`, not the repository root. A GitHub Actions workflow is configured to run `clean verify` on pushes and pull requests targeting `Main`.

## Saves and logs

Game saves and runtime logs are written beneath `dungeon-quest/data/`. This directory is excluded from Git so local save files and logs are not published. Named saves use JSON files in that directory.

## Team and attribution

The recovered source contains `@author` tags for Giuseppe Maglione, Marco Marinanza, and Daniplant (the name/handle as recorded in the source). Tags naming Giuseppe appear on selected model classes and on classes including `GameService`, `MapService`, `InventoryService`, and `PlayerTradingUtility`. These source comments are partial attribution evidence, not a complete record of each member's work or a claim of sole authorship.

The original project report is not included because it contains personal identifying and contact information. No percentages of contribution or individual roles are asserted here.

## License

No license is currently included. As a group project, licensing and reuse should be agreed with the other authors before a license is added.
