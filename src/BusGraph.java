import java.util.ArrayList;

// Adjacency-list representation of the two-way bus network graph
public class BusGraph {

    // Index = stopId; each bucket holds all Road edges incident to that stop
    private final ArrayList<ArrayList<Road>> adjacencyList;

    public BusGraph(int maxStopId) {
        if (maxStopId < 0) {
            throw new IllegalArgumentException("maxStopId cannot be negative");
        }
        // Pre-allocate slots for stop IDs from 0 to maxStopId
        adjacencyList = new ArrayList<>(maxStopId + 1);
        for (int i = 0; i <= maxStopId; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    // Expands adjacencyList if a road references a stopId beyond current size
    private void ensureCapacityForStop(int stopId) {
        while (stopId >= adjacencyList.size()) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    // Adds a two-way road to both endpoint adjacency lists
    public void addRoad(Road road) {
        if (road == null) {
            return;
        }
        int stopA = road.getStopA();
        int stopB = road.getStopB();

        ensureCapacityForStop(stopA);
        ensureCapacityForStop(stopB);

        adjacencyList.get(stopA).add(road);
        adjacencyList.get(stopB).add(road);
    }

    // Returns incident roads for stopId, or an empty list if out of bounds
    public ArrayList<Road> getRoadsFrom(int stopId) {
        if (stopId < 0 || stopId >= adjacencyList.size()) {
            return new ArrayList<>();
        }
        return adjacencyList.get(stopId);
    }
}