import java.util.ArrayList;

// Weighted, directed adjacency list: one list of edges for each stop
public class BusGraph {

    // one direction of a road: where it goes, and the road (for time and fare)
    public record Edge(int to, Road road) { }

    private final ArrayList<ArrayList<Edge>> adjacencyList = new ArrayList<>();

    // makes an empty list for every stop ID (index 0 is not used)
    public BusGraph(int maxStopId) {
        for (int i = 0; i <= maxStopId; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    // a two-way road A-B is added as two edges: A -> B and B -> A
    public void addRoad(Road road) {
        adjacencyList.get(road.getStopA()).add(new Edge(road.getStopB(), road));
        adjacencyList.get(road.getStopB()).add(new Edge(road.getStopA(), road));
    }

    // all edges going out of this stop
    public ArrayList<Edge> getEdgesFrom(int stopId) {
        return adjacencyList.get(stopId);
    }
}