# ClueGame (Java)

Desktop implementation of the board game *Clue* with a full GUI, configuration-driven board layout, and a JUnit test suite.

## Highlights

- Swing GUI: game board, turn controls, and player hand display.
- Config/data driven: board and card setup loaded from files.
- Computer player logic + suggestion/accusation flow.
- JUnit tests covering board parsing, adjacency/targets, and game rules.

## Run Locally

No Maven/Gradle build is included (intentionally kept simple).

Option A (IDE):

1. Import the project into your IDE.
2. Run the main class: `src/clueGame/ClueGame.java`

Option B (CLI):

```
mkdir -p out
javac -d out $(find src -name "*.java" -not -path "*/tests/*")
java -cp out clueGame.ClueGame
```

## Tests

Tests live under `src/tests/` and can be run from the IDE with JUnit.

## Notes for Publishing

- Built artifacts (like `*.jar`) are intentionally ignored; build locally if you want to attach a release artifact on GitHub.
