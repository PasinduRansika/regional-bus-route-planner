import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DijkstraPlanner {

    // Lets the caller optimize either travel time (minutes) or bus fare (Rs.)
    public enum CostType {
        TIME,
        FARE
    }

    // Stores the final path, buses used, and total cost for one query
    public static class RouteResult {
        private final int startStopId;
        private final int endStopId;
        private final CostType costType;
        private final double totalCost;
        private final List<Integer> stopIds;
        private final List<Road> roadsUsed;

        public RouteResult(int startStopId, int endStopId, CostType costType,
                           double totalCost, List<Integer> stopIds, List<Road> roadsUsed) {
            this.startStopId = startStopId;
            this.endStopId = endStopId;
            this.costType = costType;
            this.totalCost = totalCost;
            this.stopIds = stopIds;
            this.roadsUsed = roadsUsed;
        }

        public boolean isReachable() {
            return totalCost < Double.POSITIVE_INFINITY;
        }

        public int getStartStopId() {
            return startStopId;
        }

        public int getEndStopId() {
            return endStopId;
        }

        public CostType getCostType() {
            return costType;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public List<Integer> getStopIds() {
            return stopIds;
        }

        public List<Road> getRoadsUsed() {
            return roadsUsed;
        }
    }

    private final BusGraph graph;
    private final int maxStopId;

    public DijkstraPlanner(BusGraph graph, int maxStopId) {
        this.graph = graph;
        this.maxStopId = maxStopId;
    }

    // Picks timeMin or fareRs as the edge weight depending on the chosen mode
    private double getRoadCost(Road road, CostType costType) {
        if (costType == CostType.TIME) {
            return road.getTimeMin();
        }
        return road.getFareRs();
    }

    public RouteResult findBestRoute(int startStopId, int endStopId, CostType costType) {
        // Shortest known cost from startStopId to each stop
        double[] dist = new double[maxStopId + 1];
        // Previous stop and road used to reach each stop (for rebuilding the path)
        int[] prevStop = new int[maxStopId + 1];
        Road[] prevRoad = new Road[maxStopId + 1];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(prevStop, -1);

        // Cost to reach the starting stop from itself is 0
        dist[startStopId] = 0.0;

        MinHeap heap = new MinHeap(maxStopId);
        heap.insert(startStopId, 0.0);

        while (!heap.isEmpty()) {
            // Always expand the unvisited stop with the smallest cost so far
            MinHeap.Node currentNode = heap.extractMin();
            if (currentNode == null) {
                break;
            }

            int currentStop = currentNode.stopId;
            // Stop early once the destination is popped as the minimum-cost stop
            if (currentStop == endStopId) {
                break;
            }

            for (Road road : graph.getRoadsFrom(currentStop)) {
                // Skip roads closed under the R-based network rule
                if (road.isClosed()) {
                    continue;
                }

                // Since roads are two-way, pick whichever end is not currentStop
                int nextStop = (road.getStopA() == currentStop)
                        ? road.getStopB()
                        : road.getStopA();

                if (nextStop < 0 || nextStop > maxStopId) {
                    continue;
                }

                double edgeCost = getRoadCost(road, costType);
                double newCost = dist[currentStop] + edgeCost;

                // Relax edge if going through currentStop gives a cheaper/faster route
                if (newCost < dist[nextStop]) {
                    dist[nextStop] = newCost;
                    prevStop[nextStop] = currentStop;
                    prevRoad[nextStop] = road;

                    // Update existing heap entry or insert if seen for the first time
                    if (heap.contains(nextStop)) {
                        heap.decreaseKey(nextStop, newCost);
                    } else {
                        heap.insert(nextStop, newCost);
                    }
                }
            }
        }

        // Destination was never reached via open roads
        if (dist[endStopId] == Double.POSITIVE_INFINITY) {
            return new RouteResult(
                    startStopId, endStopId, costType,
                    Double.POSITIVE_INFINITY, Collections.emptyList(), Collections.emptyList()
            );
        }

        // Walk backward from endStopId to startStopId, then reverse to get forward order
        List<Integer> stopIds = new ArrayList<>();
        List<Road> roadsUsed = new ArrayList<>();

        for (int at = endStopId; at != -1; at = prevStop[at]) {
            stopIds.add(at);
            if (prevRoad[at] != null) {
                roadsUsed.add(prevRoad[at]);
            }
        }

        Collections.reverse(stopIds);
        Collections.reverse(roadsUsed);

        return new RouteResult(startStopId, endStopId, costType, dist[endStopId], stopIds, roadsUsed);
    }

    // Prints the stop sequence, bus route numbers, and total cost
    public void printRoute(RouteResult result, StopHashTable stopTable) {
        String label = (result.getCostType() == CostType.TIME)
                ? "Travel Time (min)"
                : "Fare (Rs.)";

        System.out.println("=== Best Route [" + label + "] ===");
        System.out.println("From Stop " + result.getStartStopId() + " to Stop " + result.getEndStopId());

        if (!result.isReachable()) {
            System.out.println("No open route found.");
            return;
        }

        List<Integer> stops = result.getStopIds();
        List<Road> roads = result.getRoadsUsed();

        // Build readable stop chain (ID + town name)
        StringBuilder routeLine = new StringBuilder("Full Route: ");
        for (int i = 0; i < stops.size(); i++) {
            int id = stops.get(i);
            Stop stop = findStopById(id, stopTable);
            String name = (stop != null) ? stop.getStopName() : ("Stop " + id);
            routeLine.append(id).append(" (").append(name).append(")");
            if (i < stops.size() - 1) {
                routeLine.append(" -> ");
            }
        }
        System.out.println(routeLine);

        // List the bus route number and road ID for each hop
        StringBuilder busesLine = new StringBuilder("Buses to take: ");
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            busesLine.append("Route ").append(r.getRouteNo())
                    .append(" (Road ").append(r.getRoadId()).append(")");
            if (i < roads.size() - 1) {
                busesLine.append(", ");
            }
        }
        System.out.println(busesLine);

        if (result.getCostType() == CostType.TIME) {
            System.out.println("Total Cost: " + (int) result.getTotalCost() + " minutes");
        } else {
            System.out.println("Total Cost: Rs. " + result.getTotalCost());
        }
    }

    // Uses StopHashTable to fetch the Stop object by looking up its name
    private Stop findStopById(int stopId, StopHashTable stopTable) {
        if (stopTable == null) {
            return null;
        }
        for (Stop s : DataLoader.getStops()) {
            if (s.getStopId() == stopId) {
                return stopTable.get(s.getStopName());
            }
        }
        return null;
    }
}