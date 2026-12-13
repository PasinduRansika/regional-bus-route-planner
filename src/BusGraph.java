import java.util.ArrayList;

// Adjacency-list representation of the two-way bus network graph
public class BusGraph {

    private final ArrayList<ArrayList<Road>> adjacencyList = new ArrayList<>();

    public BusGraph(int maxStopId) {

        for (int i = 0; i <= maxStopId; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    // Adds a two-way road to both endpoint adjacency lists
    public void addRoad(Road road) {

        adjacencyList.get(road.getStopA()).add(road);
        adjacencyList.get(road.getStopB()).add(road);
    }

    // Returns incident roads for stopId
    public ArrayList<Road> getRoadsFrom(int stopId) {
        return adjacencyList.get(stopId);
    }
}