import java.util.ArrayList;

// Adjacency-list representation of the bus network graph
public class BusGraph {

    // Index = stopId; each bucket holds all Road edges connected to that stop
    private ArrayList<ArrayList<Road>> adjacencyList;

    public BusGraph(int maxStopId) {
        if (maxStopId < 0) {
            throw new IllegalArgumentException("maxStopId cannot be negative");
        }
        // Pre-allocate slots for stop IDs 0..maxStopId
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

    // Registers an undirected road in both endpoint adjacency lists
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

    // Returns incident roads for stopId, or an empty list if stopId is out of range
    public ArrayList<Road> getRoadsFrom(int stopId) {
        if (stopId < 0 || stopId >= adjacencyList.size()) {
            return new ArrayList<>();
        }
        return adjacencyList.get(stopId);
    }
}