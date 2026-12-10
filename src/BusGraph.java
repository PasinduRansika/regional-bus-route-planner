import java.util.ArrayList;

public class BusGraph {

    private ArrayList<ArrayList<Road>> adjacencyList;

    public BusGraph(int maxStopId) {
        if (maxStopId < 0) {
            throw new IllegalArgumentException("maxStopId cannot be negative");
        }
        adjacencyList = new ArrayList<>(maxStopId + 1);
        for (int i = 0; i <= maxStopId; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    private void ensureCapacityForStop(int stopId) {
        while (stopId >= adjacencyList.size()) {
            adjacencyList.add(new ArrayList<>());
        }
    }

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

    public ArrayList<Road> getRoadsFrom(int stopId) {
        if (stopId < 0 || stopId >= adjacencyList.size()) {
            return new ArrayList<>();
        }
        return adjacencyList.get(stopId);
    }
}