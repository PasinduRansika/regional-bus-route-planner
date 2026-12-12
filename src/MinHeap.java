import java.util.ArrayList;
import java.util.Arrays;

// Binary min-heap priority queue with O(log V) decreaseKey for Dijkstra
public class MinHeap {

    public record Node(int stopId, double cost) { }

    private final ArrayList<Node> heap = new ArrayList<>();
    private final int[] position; // Maps stopId -> heap index (-1 if not in heap)

    public MinHeap(int maxStopId) {
        if (maxStopId < 0) throw new IllegalArgumentException("maxStopId cannot be negative");
        this.position = new int[maxStopId + 1];
        Arrays.fill(this.position, -1); // Mark all absent
    }

    private boolean validId(int id) {
        return id >= 0 && id < position.length; // Bounds check for stopId
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public boolean contains(int stopId) {
        return validId(stopId) && position[stopId] != -1;
    }

    // Inserts a new stop or lowers its cost if already present
    public void insert(int stopId, double cost) {
        if (!validId(stopId)) return;
        if (contains(stopId)) {
            decreaseKey(stopId, cost);
            return;
        }
        heap.add(new Node(stopId, cost)); // Append at end to keep tree complete
        int idx = heap.size() - 1;
        position[stopId] = idx;
        siftUp(idx);
    }

    // Removes and returns the minimum-cost stop
    public Node extractMin() {
        if (heap.isEmpty()) return null;
        Node min = heap.getFirst();
        if (validId(min.stopId())) position[min.stopId()] = -1;

        Node last = heap.removeLast();
        if (!heap.isEmpty()) {
            heap.set(0, last); // Move last node to root and restore heap order
            if (validId(last.stopId())) position[last.stopId()] = 0;
            siftDown(0);
        }
        return min;
    }

    // Lowers a stop's cost and bubbles it up if smaller
    public void decreaseKey(int stopId, double newCost) {
        if (!contains(stopId)) return;
        int idx = position[stopId];
        if (idx < 0 || idx >= heap.size()) return;
        if (newCost < heap.get(idx).cost()) {
            heap.set(idx, new Node(stopId, newCost));
            siftUp(idx);
        }
    }

    // Moves smaller node up toward root
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).cost() < heap.get(parent).cost()) {
                swap(i, parent);
                i = parent;
            } else break;
        }
    }

    // Moves larger parent down below smaller child
    private void siftDown(int i) {
        int size = heap.size();
        while (true) {
            int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
            if (left < size && heap.get(left).cost() < heap.get(smallest).cost()) smallest = left;
            if (right < size && heap.get(right).cost() < heap.get(smallest).cost()) smallest = right;
            if (smallest != i) {
                swap(i, smallest);
                i = smallest;
            } else break;
        }
    }

    // Swaps two heap nodes and updates their position[] indices
    private void swap(int i, int j) {
        Node a = heap.get(i), b = heap.get(j);
        heap.set(i, b);
        heap.set(j, a);
        if (validId(a.stopId())) position[a.stopId()] = j;
        if (validId(b.stopId())) position[b.stopId()] = i;
    }

    public int size() {
        return heap.size();
    }
}