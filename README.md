# DSA_MP

## Performance analysis

### Time complexity

Let `V` be the number of stops, `E` the number of directed adjacency-list edges, and `k` the number of reachable stops.

| Component | Time complexity | Notes |
| --- | --- | --- |
| Graph initialization | `O(V)` | Creates stop and adjacency-list slots. |
| Add one road | `O(1)` | An open undirected road creates two directed edge entries. |
| Load stops and roads | `O(V + E)` | Excludes parsing cost proportional to the total input text length. |
| `Graph.getStop`, `Graph.getEdgesFrom` | `O(1)` | Direct index access. |
| Dijkstra initialization and reachable-stop collection | `O(V)` | Initializes distance state and scans stop IDs. |
| Dijkstra edge relaxations | `O(E log V)` worst case | Each examined edge has constant-time indexed membership check and a logarithmic heap update when its distance improves. |
| Dijkstra extract-min operations | `O(V log V)` | At most one settled extraction per reachable vertex. |
| Dijkstra overall | `O((V + E) log V)` | Indexed binary min-heap; space `O(V + E)` including the graph. |
| Route reconstruction | `O(V)` worst case | Follows predecessor links after the search. |
| `MinHeap.contains` | `O(1)` | Uses the vertex-to-position table. |
| `MinHeap.insert`, `decreaseKey`, `extractMin` | `O(log V)` | Binary heap sifts; heap storage is `O(V)`. |
| Merge sort reachable stops | `O(k log k)` | Uses `O(k)` auxiliary storage. |
| Stop hash table lookup/insert | Expected `O(1)` | Separate chaining; worst case `O(n)` with collisions. Hashing also reads the stop name. Resize costs `O(n)` when it occurs. |

### Measured Dijkstra times

`PerformanceTest` builds connected sparse random graphs: a chain to guarantee reachability, plus one random road per stop. Road weights are positive random travel times. Graph generation is outside the timed section. The benchmark performs two warm-up runs and reports the median of five runs of `findReachableStops` from stop 1. `E` below counts directed edge entries (each open road contributes two).

| Stops `V` | Open roads | Directed edges `E` | Median runtime |
| ---: | ---: | ---: | ---: |
| 100 | 199 | 398 | 0.630 ms |
| 1,000 | 1,999 | 3,998 | 1.944 ms |
| 10,000 | 19,999 | 39,998 | 9.157 ms |
| 50,000 | 99,999 | 199,998 | 38.160 ms |

The plotted theoretical curve is `(V + E) log2(V)`, scaled to pass through the first measured point; it illustrates growth shape and is not a second timing measurement. Measured runtimes rise in line with the expected `O((V + E) log V)` trend for these sparse graphs. The timings are machine and JVM dependent.

Run the benchmark from the project root with:

```sh
mvn compiler:compile
java -cp target/classes PerformanceTest data/dijkstra_benchmark.csv
```

Artifacts: [benchmark CSV](data/dijkstra_benchmark.csv) and [runtime plot](data/dijkstra_benchmark.svg).
