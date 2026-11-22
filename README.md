# Regional Bus Route Planner

Compile and run from the repository root:

```bash
javac -d out src/*.java
java -cp out Main 47 data/stops.csv data/roads.csv
```

The first argument is R. The default R is 47. The remaining arguments are optional
paths to `stops.csv` and `roads.csv`.

Run the focused implementation test:

```bash
javac -d out src/*.java test/*.java
java -cp out TestPlanner
```

Run the random-graph Dijkstra benchmark:

```bash
java -cp out PerformanceBenchmark
```