import java.util.Random;

public class PerformanceBenchmark {
    public static class Result {
        public final int vertices;
        public final long milliseconds;

        public Result(int vertices, long milliseconds) {
            this.vertices = vertices;
            this.milliseconds = milliseconds;
        }
    }

    public Result[] run() {
        int[] sizes = {100, 1000, 10000, 50000};
        Result[] results = new Result[sizes.length];
        Random random = new Random(4365);
        for (int s = 0; s < sizes.length; s++) {
            Graph graph = new Graph();
            for (int i = 1; i <= sizes[s]; i++) {
                graph.addStop(new Stop(i, "S" + i, "Benchmark"));
            }
            for (int i = 1; i < sizes[s]; i++) {
                graph.addTwoWayRoad(new Road(i, i, i + 1, i % 20 + 1,
                        1 + random.nextInt(20), 1 + random.nextInt(50)));
                if (i % 3 == 0) {
                    int target = i + 7;
                    if (target <= sizes[s]) {
                        graph.addTwoWayRoad(new Road(i + sizes[s], i, target,
                                i % 20 + 1, 1 + random.nextInt(20),
                                1 + random.nextInt(50)));
                    }
                }
            }
            long start = System.nanoTime();
            new Dijkstra().distances(graph, 1, RouteResult.CostType.TIME);
            long elapsed = System.nanoTime() - start;
            results[s] = new Result(sizes[s], elapsed / 1000000);
        }
        return results;
    }

    public static void main(String[] args) {
        Result[] results = new PerformanceBenchmark().run();
        for (int i = 0; i < results.length; i++) {
            System.out.println(results[i].vertices + "," + results[i].milliseconds);
        }
    }
}
