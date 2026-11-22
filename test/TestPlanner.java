public class TestPlanner {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Graph graph = new NetworkLoader(47).load("data/stops.csv", "data/roads.csv");
        check(graph.size() == 50, "Expected 50 stops");

        StopHashTable table = new StopHashTable(50);
        table.put(new Stop(17, "Hikkaduwa", "Southern"));
        check(table.get("hikkaduwa") != null, "Hash lookup failed");

        BinaryMinHeap heap = new BinaryMinHeap(10);
        heap.insert(new BinaryMinHeap.Node(3, 9));
        heap.insert(new BinaryMinHeap.Node(1, 4));
        heap.insert(new BinaryMinHeap.Node(2, 7));
        int position = heap.findPosition(3);
        check(heap.decreaseKey(position, 1), "Decrease key failed");
        check(heap.extractMin().stopNumber == 3, "Heap minimum is wrong");

        RouteResult route = new Dijkstra().run(graph, 48, 1,
                RouteResult.CostType.TIME);
        check(route.getTotalCost() >= 0, "Route from home stop should exist");

        ReachableStopSort.Item[] sorted = new ReachableStopSort().reachable(
                graph, 48, RouteResult.CostType.TIME);
        for (int i = 1; i < sorted.length; i++) {
            check(sorted[i - 1].cost <= sorted[i].cost, "Merge sort failed");
        }
        System.out.println("TestPlanner: PASS");
    }
}
