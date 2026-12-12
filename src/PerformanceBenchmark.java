import java.util.Random;

// Benchmarks DijkstraPlanner query execution across sparse graphs from 100 to 50,000 stops
public class PerformanceBenchmark {

    // Java 25 entry point without unused parameters or redundant modifiers
    static void main() {
        System.out.println("Starting benchmark...");
        System.out.flush();

        int[] stopCounts = {100, 1000, 10000, 50000};
        Random rand = new Random(42); // Fixed seed for reproducible benchmark runs

        System.out.println("=== Dijkstra Performance Benchmark ===");
        System.out.printf("%-10s %-10s %-15s%n", "Stops(V)", "Edges(E)", "Time (ms)");

        for (int v : stopCounts) {
            int maxStopId = v - 1;
            BusGraph graph = new BusGraph(maxStopId);

            // Build a connected backbone across consecutive stops before adding random roads
            int edgeCount = 0;
            for (int i = 0; i < maxStopId; i++) {
                int time = 5 + rand.nextInt(30);
                double fare = 20.0 + rand.nextInt(150);
                graph.addRoad(new Road(++edgeCount, i, i + 1, "R1", time, fare));
            }

            // Add ~2V random two-way roads while skipping self-loops to keep the graph sparse
            int extraEdges = v * 2;
            for (int e = 0; e < extraEdges; e++) {
                int a = rand.nextInt(v);
                int b = rand.nextInt(v);
                if (a == b) continue;
                int time = 5 + rand.nextInt(40);
                double fare = 20.0 + rand.nextInt(200);
                graph.addRoad(new Road(++edgeCount, a, b, "R2", time, fare));
            }

            DijkstraPlanner planner = new DijkstraPlanner(graph, maxStopId);

            // Measure a single shortest-path query from stop 0 to the highest stop ID
            long startNs = System.nanoTime();
            planner.findBestRoute(0, maxStopId, DijkstraPlanner.CostType.TIME);
            long elapsedNs = System.nanoTime() - startNs;

            double elapsedMs = elapsedNs / 1_000_000.0;
            System.out.printf("%-10d %-10d %-15.3f%n", v, edgeCount, elapsedMs);
            System.out.flush();
        }

        System.out.println("Benchmark finished.");
    }
}