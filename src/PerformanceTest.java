import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/** Reproducible sparse-graph benchmark for Dijkstra's reachable-stop search. */
public final class PerformanceTest {
    private static final int[] SIZES = {100, 1_000, 10_000, 50_000};
    private static final int WARMUPS = 2;
    private static final int TRIALS = 5;

    private PerformanceTest() { }

    public static void main(String[] args) throws IOException {
        String output = args.length == 0 ? "data/dijkstra_benchmark.csv" : args[0];
        try (FileWriter writer = new FileWriter(output)) {
            writer.write("vertices,roads,directed_edges,median_ms,complexity_scale_v_plus_e_log2_v\n");
            for (int vertices : SIZES) {
                Graph graph = makeGraph(vertices, 0x5EEDL + vertices);
                int roads = graph.getOpenRoadCount();
                int directedEdges = roads * 2;

                for (int i = 0; i < WARMUPS; i++) {
                    Dijkstra.findReachableStops(graph, 1, Dijkstra.CostMetric.TRAVEL_TIME);
                }
                long[] samples = new long[TRIALS];
                for (int i = 0; i < TRIALS; i++) {
                    long start = System.nanoTime();
                    Dijkstra.findReachableStops(graph, 1, Dijkstra.CostMetric.TRAVEL_TIME);
                    samples[i] = System.nanoTime() - start;
                }
                ArrayList<Long> sorted = new ArrayList<>();
                for (long sample : samples) sorted.add(sample);
                Collections.sort(sorted);
                double medianMs = sorted.get(TRIALS / 2) / 1_000_000.0;
                double scale = (vertices + directedEdges) * (Math.log(vertices) / Math.log(2));
                writer.write(String.format(java.util.Locale.ROOT, "%d,%d,%d,%.6f,%.3f%n",
                        vertices, roads, directedEdges, medianMs, scale));
                writer.flush();
                System.out.printf("V=%d roads=%d directedEdges=%d median=%.3f ms%n",
                        vertices, roads, directedEdges, medianMs);
            }
        }
        System.out.println("Wrote " + output);
    }

    private static Graph makeGraph(int vertices, long seed) {
        ArrayList<String[]> stops = DataLoader.getStops();
        stops.clear();
        for (int id = 1; id <= vertices; id++) {
            stops.add(new String[]{Integer.toString(id), "Stop " + id, "Benchmark"});
        }
        Graph graph = new Graph(vertices);
        graph.loadStops();
        Random random = new Random(seed);
        int roadId = 1;
        // Chain guarantees every stop is reachable; random roads keep the graph sparse.
        for (int id = 1; id < vertices; id++) {
            roadId = openRoadId(roadId);
            graph.addRoad(roadId++, id, id + 1, 1 + random.nextInt(60),
                    1 + random.nextInt(500), 1);
        }
        for (int i = 0; i < vertices; i++) {
            int a = 1 + random.nextInt(vertices);
            int b = 1 + random.nextInt(vertices - 1);
            if (b >= a) b++;
            roadId = openRoadId(roadId);
            graph.addRoad(roadId++, a, b, 1 + random.nextInt(60),
                    1 + random.nextInt(500), 1);
        }
        return graph;
    }

    private static int openRoadId(int id) {
        while (Road.isClosed(id)) id++;
        return id;
    }
}
