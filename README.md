# Java Travel Route Planner

A compact Java graph example demonstrating:

- weighted graph modeling with nodes and edges
- bidirectional route support
- shortest path calculation using Dijkstra-style search
- user input by numeric selection to avoid case-sensitivity issues

## How to run locally

1. Open the project folder in VS Code.
2. Compile the source files with the Java compiler:

```powershell
& "C:\Program Files\JetBrains\PyCharm Community Edition 2023.3.1\jbr\bin\javac.exe" -source 1.8 -target 1.8 Main.java Graph.java PathFinder.java
```

3. Run the compiled program:

```powershell
java -cp . Main
```

4. Follow the prompts to select the source and destination by number.

## Example node menu

1. Airport
2. Downtown
3. Museum
4. ScenicLake
5. ObservationDeck
6. Harbor

## Notes

- The graph is modeled as bidirectional, so routes can be computed from `Airport` to `Harbor` and also from `Harbor` to `Airport`.
- The program calculates the shortest route by distance.
