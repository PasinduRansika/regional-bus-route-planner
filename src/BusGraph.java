import java.util.ArrayList;

// Directed adjacency list: each two-way road becomes two directed edges
public class BusGraph {

    public record Edge(int to, Road road) { }

    private final ArrayList<ArrayList<Edge>> adjacencyList = new ArrayList<>();

    public BusGraph(int maxStopId) {
        for (int i = 0; i <= maxStopId; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    // One road A-B is stored as two edges: A -> B and B -> A
    public void addRoad(Road road) {
        adjacencyList.get(road.getStopA()).add(new Edge(road.getStopB(), road));
        adjacencyList.get(road.getStopB()).add(new Edge(road.getStopA(), road));
    }

    public ArrayList<Edge> getEdgesFrom(int stopId) {
        return adjacencyList.get(stopId);
    }
}