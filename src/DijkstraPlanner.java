import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Finds shortest route by travel time or fare using the custom MinHeap
public class DijkstraPlanner {

    public enum CostType { TIME, FARE }

    // Immutable result holding the path, roads taken, and total cost
    public record RouteResult(
            int startStopId, int endStopId, CostType costType,
            double totalCost, List<Integer> stopIds, List<Road> roadsUsed
    ) {
        public boolean isReachable() {
            return totalCost < Double.POSITIVE_INFINITY && !stopIds.isEmpty();
        }
    }

    private final BusGraph graph;
    private final int maxStopId;

    public DijkstraPlanner(BusGraph graph, int maxStopId) {
        this.graph = graph;
        this.maxStopId = maxStopId;
    }

    public RouteResult findBestRoute(int startStopId, int endStopId, CostType costType) {
        ArrayList<Integer> emptyStops = new ArrayList<>();
        ArrayList<Road> emptyRoads = new ArrayList<>();

        // Reject out-of-range stop IDs
        if (startStopId < 0 || startStopId > maxStopId || endStopId < 0 || endStopId > maxStopId) {
            return unreachableResult(startStopId, endStopId, costType, emptyStops, emptyRoads);
        }

        // Already at destination stop
        if (startStopId == endStopId) {
            emptyStops.add(startStopId);
            return new RouteResult(startStopId, endStopId, costType, 0.0, emptyStops, emptyRoads);
        }

        double[] dist = new double[maxStopId + 1];
        int[] prevStop = new int[maxStopId + 1];
        Road[] prevRoad = new Road[maxStopId + 1];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(prevStop, -1);

        dist[startStopId] = 0.0;
        MinHeap heap = new MinHeap(maxStopId);
        heap.insert(startStopId, 0.0);

        while (!heap.isEmpty()) {
            // Pop stop with lowest current cost
            MinHeap.Node current = heap.extractMin();
            if (current == null) break;
            int u = current.stopId();
            if (u == endStopId) break; // Found shortest path to target

            for (Road road : graph.getRoadsFrom(u)) {
                if (road.isClosed()) continue; // Skip closed roads for R

                int v = (road.getStopA() == u) ? road.getStopB() : road.getStopA();
                if (v < 0 || v > maxStopId) continue;

                double weight = (costType == CostType.TIME) ? road.getTimeMin() : road.getFareRs();
                double nextCost = dist[u] + weight;

                // Relax edge if a cheaper/faster path is found
                if (nextCost < dist[v]) {
                    dist[v] = nextCost;
                    prevStop[v] = u;
                    prevRoad[v] = road;
                    if (heap.contains(v)) {
                        heap.decreaseKey(v, nextCost);
                    } else {
                        heap.insert(v, nextCost);
                    }
                }
            }
        }

        if (dist[endStopId] == Double.POSITIVE_INFINITY) {
            return unreachableResult(startStopId, endStopId, costType, emptyStops, emptyRoads);
        }

        // Rebuild path and roads from end back to start
        ArrayList<Integer> path = new ArrayList<>();
        ArrayList<Road> roads = new ArrayList<>();
        for (int at = endStopId; at != -1; at = prevStop[at]) {
            path.addFirst(at);
            if (prevRoad[at] != null) {
                roads.addFirst(prevRoad[at]);
            }
        }

        return new RouteResult(startStopId, endStopId, costType, dist[endStopId], path, roads);
    }

    private RouteResult unreachableResult(int startStopId, int endStopId, CostType costType,
                                          List<Integer> emptyStops, List<Road> emptyRoads) {
        return new RouteResult(startStopId, endStopId, costType, Double.POSITIVE_INFINITY, emptyStops, emptyRoads);
    }

    // Prints full route, buses used, and total cost
    public void printRoute(RouteResult result, StopHashTable stopTable) {
        String label = (result.costType() == CostType.TIME) ? "Travel Time (min)" : "Fare (Rs.)";
        System.out.println("=== Best Route [" + label + "] ===");
        System.out.println("From Stop " + result.startStopId() + " to Stop " + result.endStopId());

        if (!result.isReachable()) {
            System.out.println("No open route found.");
            return;
        }

        StringBuilder route = new StringBuilder("Full Route: ");
        List<Integer> stops = result.stopIds();
        for (int i = 0; i < stops.size(); i++) {
            int id = stops.get(i);
            Stop s = findStopById(id, stopTable);
            route.append(id).append(" (").append(s != null ? s.stopName() : "Stop " + id).append(")");
            if (i < stops.size() - 1) route.append(" -> ");
        }
        System.out.println(route);

        StringBuilder buses = new StringBuilder("Buses to take: ");
        List<Road> roads = result.roadsUsed();
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            buses.append("Route ").append(r.getRouteNo()).append(" (Road ").append(r.getRoadId()).append(")");
            if (i < roads.size() - 1) buses.append(", ");
        }
        System.out.println(buses);

        if (result.costType() == CostType.TIME) {
            System.out.println("Total Cost: " + (int) result.totalCost() + " minutes");
        } else {
            System.out.println("Total Cost: Rs. " + result.totalCost());
        }
    }

    // Looks up Stop via StopHashTable using its name
    private Stop findStopById(int stopId, StopHashTable stopTable) {
        if (stopTable == null) return null;
        for (Stop s : DataLoader.getStops()) {
            if (s.stopId() == stopId) {
                return stopTable.get(s.stopName());
            }
        }
        return null;
    }
}