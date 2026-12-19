# Ant World Simulation (Java)

Grid simulation of ants, termites and wood, with console and StdDraw views. Coursework for EPL132, University of Cyprus (Assignment 3).

- `model`: `Entity`, `Insect`, `Ant`, `Termite`, `Wood`, `World`
- `simulation`: `Simulation`
- `view`: `WorldView`, `ConsoleView`, `GraphicView`, `StdDraw`
- `AntWorld`: entry point; asks for settings interactively

## Build and run

Requires Java 9+ (uses `module-info.java`).

```bash
javac -d bin $(find src -name "*.java")
java -p bin -m EPL132_HW3/epl132.assignment3.AntWorld
```

## License

MIT, except `StdDraw.java` (Sedgewick & Wayne, GPLv3).
