import java.util.ArrayList;
import java.util.Arrays;

// Custom binary min-heap for (stopId, cost) pairs used by Dijkstra's algorithm
public class MinHeap {

    // Immutable record representing a stop and its current shortest cost in the heap
    public record Node(int stopId, double cost) { }

    private final ArrayList<Node> heap;
    private final int[] position; // Maps stopId -> index in heap (-1 if not in heap)

    public MinHeap(int maxStopId) {
        if (maxStopId < 0) {
            throw new IllegalArgumentException("maxStopId cannot be negative");
        }
        this.heap = new ArrayList<>();
        this.position = new int[maxStopId + 1];
        Arrays.fill(this.position, -1); // Start with all stops marked absent
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    // Checks bounds and whether stopId currently sits inside the heap
    public boolean contains(int stopId) {
        return stopId >= 0 && stopId < position.length && position[stopId] != -1;
    }

    // Inserts a new stop or lowers its cost if it is already present
    public void insert(int stopId, double cost) {
        if (contains(stopId)) {
            decreaseKey(stopId, cost);
            return;
        }

        Node node = new Node(stopId, cost);
        heap.add(node); // Place new node at the end to keep tree complete
        int currentIndex = heap.size() - 1;
        position[stopId] = currentIndex;
        siftUp(currentIndex); // Restore min-heap order upward
    }

    // Removes and returns the node with the smallest cost (at index 0)
    public Node extractMin() {
        if (heap.isEmpty()) {
            return null;
        }

        Node minNode = heap.get(0);
        position[minNode.stopId()] = -1; // Mark extracted stop as no longer in heap

        int lastIndex = heap.size() - 1;
        Node lastNode = heap.remove(lastIndex);

        if (!heap.isEmpty()) {
            // Move last element to root and push down to restore heap property
            heap.set(0, lastNode);
            position[lastNode.stopId()] = 0;
            siftDown(0);
        }

        return minNode;
    }

    // Lowers a stop's cost via a new Node record and bubbles it up if improved
    public void decreaseKey(int stopId, double newCost) {
        if (!contains(stopId)) {
            return;
        }

        int index = position[stopId]; // O(1) lookup of current heap index
        Node currentNode = heap.get(index);

        if (newCost < currentNode.cost()) {
            heap.set(index, new Node(stopId, newCost));
            siftUp(index);
        }
    }

    // Swaps node upward while its cost is smaller than its parent's cost
    private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap.get(index).cost() < heap.get(parentIndex).cost()) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    // Swaps node downward with the smaller child until heap order holds
    private void siftDown(int index) {
        int size = heap.size();

        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && heap.get(left).cost() < heap.get(smallest).cost()) {
                smallest = left;
            }
            if (right < size && heap.get(right).cost() < heap.get(smallest).cost()) {
                smallest = right;
            }

            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    // Swaps two heap slots and keeps position[] synchronized
    private void swap(int i, int j) {
        Node first = heap.get(i);
        Node second = heap.get(j);

        heap.set(i, second);
        heap.set(j, first);

        position[first.stopId()] = j;
        position[second.stopId()] = i;
    }
}