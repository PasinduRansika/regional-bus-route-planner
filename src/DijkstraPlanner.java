
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DijkstraPlanner {

    public enum CostType {
        TIME, FARE
    }

    public record RouteResult(
            int startStopId, int endStopId, CostType costType,
            double totalCost, List<Integer> stopIds, List<Road> roadsUsed) {

        public boolean isReachable() {
            return totalCost < Double.POSITIVE_INFINITY && !stopIds.isEmpty();
        }
    }

    private final BusGraph graph;
    private final int maxStopId;

    public DijkstraPlanner(BusGraph graph, int maxStopId) {
        if (graph == null || maxStopId < 0) {
            throw new IllegalArgumentException("Invalid graph or maximum stop ID");
        }

        this.graph = graph;
        this.maxStopId = maxStopId;
    }

    public RouteResult findBestRoute(int startStopId, int endStopId, CostType costType) {

        if (costType == null) {
            throw new IllegalArgumentException("Cost type cannot be null");
        }

        ArrayList<Integer> emptyStops = new ArrayList<>();
        ArrayList<Road> emptyRoads = new ArrayList<>();

        if (startStopId < 0 || startStopId > maxStopId
                || endStopId < 0 || endStopId > maxStopId) {
            return unreachableResult(startStopId, endStopId, costType, emptyStops, emptyRoads);
        }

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

            MinHeap.Node current = heap.extractMin();
            if (current == null) break;

            int u = current.stopId();

            if (u == endStopId) break;

            for (Road road : graph.getRoadsFrom(u)) {

                if (road.isClosed()) continue;

                int v = (road.getStopA() == u)
                        ? road.getStopB() : road.getStopA();

                if (v < 0 || v > maxStopId) continue;

                double weight = (costType == CostType.TIME)
                        ? road.getTimeMin() : road.getFareRs();

                double nextCost = dist[u] + weight;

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

        ArrayList<Integer> path = new ArrayList<>();
        ArrayList<Road> roads = new ArrayList<>();

        for (int at = endStopId; at != -1; at = prevStop[at]) {
            path.addFirst(at);

            if (prevRoad[at] != null) {
                roads.addFirst(prevRoad[at]);
            }
        }

        return new RouteResult(startStopId, endStopId, costType,
                dist[endStopId], path, roads);
    }

    private RouteResult unreachableResult(int startStopId, int endStopId,
                                          CostType costType,
                                          List<Integer> emptyStops,
                                          List<Road> emptyRoads) {
        return new RouteResult(startStopId, endStopId, costType,
                Double.POSITIVE_INFINITY, emptyStops, emptyRoads);
    }

    public void printRoute(RouteResult result, StopHashTable stopTable) {

        String label = (result.costType() == CostType.TIME)
                ? "Travel Time (min)" : "Fare (Rs.)";

        System.out.println("=== Best Route [" + label + "] ===");
        System.out.println("From Stop " + result.startStopId()
                + " to Stop " + result.endStopId());

        if (!result.isReachable()) {
            System.out.println("No open route found.");
            return;
        }

        Stop[] stopsById = new Stop[maxStopId + 1];

        for (Stop stop : DataLoader.getStops()) {
            int id = stop.stopId();

            if (id >= 0 && id <= maxStopId) {
                stopsById[id] = stop;
            }
        }

        StringBuilder route = new StringBuilder("Full Route: ");

        for (int i = 0; i < result.stopIds().size(); i++) {
            int id = result.stopIds().get(i);
            Stop stop = stopsById[id];

            route.append(id).append(" (")
                    .append(stop != null ? stop.stopName() : "Stop " + id)
                    .append(")");

            if (i < result.stopIds().size() - 1) {
                route.append(" -> ");
            }
        }

        System.out.println(route);

        StringBuilder buses = new StringBuilder("Buses to take: ");

        for (int i = 0; i < result.roadsUsed().size(); i++) {
            Road road = result.roadsUsed().get(i);

            buses.append("Route ").append(road.getRouteNo())
                    .append(" (Road ").append(road.getRoadId()).append(")");

            if (i < result.roadsUsed().size() - 1) {
                buses.append(", ");
            }
        }

        System.out.println(buses);

        if (result.costType() == CostType.TIME) {
            System.out.println("Total Cost: " + (int) result.totalCost() + " minutes");
        } else {
            System.out.println("Total Cost: Rs. " + result.totalCost());
        }
    }
}