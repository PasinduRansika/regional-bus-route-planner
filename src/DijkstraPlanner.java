import java.util.ArrayList;
import java.util.Arrays;

// Finds the cheapest routes by time or fare using Dijkstra and my MinHeap
public class DijkstraPlanner {

    public enum CostType {
        TIME, FARE
    }

    private final BusGraph graph;
    private final int maxStopId;
    private double[] dist;     // best cost found so far for each stop
    private int[] prevStop;    // the stop we came from
    private Road[] prevRoad;   // the road we used to get here

    public DijkstraPlanner(BusGraph graph, int maxStopId) {
        this.graph = graph;
        this.maxStopId = maxStopId;
    }

    // one run gives the cheapest cost from start to every stop
    public void run(int start, CostType type) {
        dist = new double[maxStopId + 1];
        prevStop = new int[maxStopId + 1];
        prevRoad = new Road[maxStopId + 1];
        Arrays.fill(dist, Double.POSITIVE_INFINITY); // nothing reached yet
        Arrays.fill(prevStop, -1);
        dist[start] = 0;

        MinHeap heap = new MinHeap(maxStopId);
        heap.insert(start, 0);

        while (!heap.isEmpty()) {
            int u = heap.extractMin().stopId(); // closest stop not finished yet

            for (BusGraph.Edge edge : graph.getEdgesFrom(u)) {
                Road road = edge.road();
                if (road.isClosed()) continue; // skip closed roads
                int v = edge.to();
                double weight = (type == CostType.TIME) ? road.getTime() : road.getFareRs();
                double newCost = dist[u] + weight;

                // found a cheaper way to v, through u
                if (newCost < dist[v]) {
                    dist[v] = newCost;
                    prevStop[v] = u;
                    prevRoad[v] = road;
                    if (heap.contains(v)) heap.decreaseKey(v, newCost);
                    else heap.insert(v, newCost);
                }
            }
        }
    }

    public double getDist(int stop) {
        return dist[stop];
    }

    // prints the route, the buses and the total cost to the end stop
    public void printRoute(int end, CostType type) {
        if (dist[end] == Double.POSITIVE_INFINITY) {
            System.out.println("No open route.");
            return;
        }

        // follow prevStop back from the end, adding each stop to the front
        ArrayList<Integer> path = new ArrayList<>();
        ArrayList<Road> roads = new ArrayList<>();
        for (int at = end; at != -1; at = prevStop[at]) {
            path.add(0, at);
            if (prevRoad[at] != null) roads.add(0, prevRoad[at]);
        }

        System.out.print("Route: ");
        for (int i = 0; i < path.size(); i++) {
            System.out.print(name(path.get(i)));
            if (i < path.size() - 1) System.out.print(" -> ");
        }
        System.out.println();

        // one line per bus: roads next to each other with the same route number are one bus
        System.out.println("Buses:");
        int from = 0;
        for (int i = 0; i < roads.size(); i++) {
            boolean lastRoad = (i == roads.size() - 1);
            if (lastRoad || !roads.get(i + 1).getRouteNo().equals(roads.get(i).getRouteNo())) {
                System.out.println("  Bus " + roads.get(i).getRouteNo() + ": "
                        + name(path.get(from)) + " -> " + name(path.get(i + 1)));
                from = i + 1;
            }
        }

        if (type == CostType.TIME) System.out.println("Total: " + (int) dist[end] + " min");
        else System.out.println("Total: Rs. " + (int) dist[end]);
    }

    // stop IDs start at 1 and the list starts at 0
    private String name(int id) {
        return DataLoader.getStops().get(id - 1).stopName();
    }
}