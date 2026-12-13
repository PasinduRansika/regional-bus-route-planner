import java.util.Random;

public class PerformanceBenchmark {

    static void main() {
        int[] sizes = {100, 1000, 10000, 50000};
        int runs = 5;
        Random rand = new Random(42);

        // Warm-up so the JIT compiler has optimised the code before we measure
        DijkstraPlanner warm = new DijkstraPlanner(buildGraph(10000, rand), 9999);
        for (int i = 0; i < 20; i++) warm.run(0, DijkstraPlanner.CostType.TIME);

        System.out.println("V,E,avg_ms,(V+E)log2V,ms_per_million_ops");
        for (int v : sizes) {
            BusGraph graph = buildGraph(v, rand);
            int e = (v - 1) + 2 * v;
            DijkstraPlanner planner = new DijkstraPlanner(graph, v - 1);

            long total = 0;
            for (int r = 0; r < runs; r++) {
                long start = System.nanoTime();
                planner.run(0, DijkstraPlanner.CostType.TIME);
                total += System.nanoTime() - start;
            }
            double avgMs = total / (double) runs / 1_000_000;
            double theory = (v + e) * (Math.log(v) / Math.log(2));
            System.out.printf("%d,%d,%.3f,%.0f,%.3f%n", v, e, avgMs, theory, avgMs / theory * 1_000_000);
        }
    }

    // Random connected graph: a chain 0-1-2-...-(v-1) plus 2v random roads
    static BusGraph buildGraph(int v, Random rand) {
        BusGraph g = new BusGraph(v - 1);
        int id = 0;
        for (int i = 0; i < v - 1; i++) {
            g.addRoad(new Road(++id, i, i + 1, "R", 5 + rand.nextInt(30), 20 + rand.nextInt(150)));
        }
        int added = 0;
        while (added < 2 * v) {
            int a = rand.nextInt(v), b = rand.nextInt(v);
            if (a == b) continue;
            g.addRoad(new Road(++id, a, b, "R", 5 + rand.nextInt(40), 20 + rand.nextInt(200)));
            added++;
        }
        return g;
    }
}