import java.util.ArrayList;
import java.util.Arrays;

// Binary min-heap for Dijkstra: the cheapest stop is always at index 0
public class MinHeap {

    public record Node(int stopId, double cost) { }

    private final ArrayList<Node> heap = new ArrayList<>();
    private final int[] position; // stop ID -> its index in the heap (-1 = not in heap)

    public MinHeap(int maxStopId) {
        position = new int[maxStopId + 1];
        Arrays.fill(position, -1);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public boolean contains(int stopId) {
        return position[stopId] != -1;
    }

    // add at the end, then move it up to its place
    public void insert(int stopId, double cost) {
        if (contains(stopId)) {
            decreaseKey(stopId, cost);
            return;
        }
        heap.add(new Node(stopId, cost));
        int idx = heap.size() - 1;
        position[stopId] = idx;
        siftUp(idx);
    }

    // take the root, put the last node at the root, then move it down
    public Node extractMin() {
        if (heap.isEmpty()) return null;
        Node min = heap.get(0);
        position[min.stopId()] = -1;

        Node last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            position[last.stopId()] = 0;
            siftDown(0);
        }
        return min;
    }

    // give a stop a smaller cost, then move it up
    public void decreaseKey(int stopId, double newCost) {
        if (!contains(stopId)) return;
        int idx = position[stopId];
        if (newCost < heap.get(idx).cost()) {
            heap.set(idx, new Node(stopId, newCost));
            siftUp(idx);
        }
    }

    // swap with the parent while it is cheaper than the parent
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).cost() < heap.get(parent).cost()) {
                swap(i, parent);
                i = parent;
            } else break;
        }
    }

    // swap with the cheaper child while a child is cheaper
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

    // swap two nodes and keep position[] correct
    private void swap(int i, int j) {
        Node a = heap.get(i), b = heap.get(j);
        heap.set(i, b);
        heap.set(j, a);
        position[a.stopId()] = j;
        position[b.stopId()] = i;
    }

    // prints the heap array, used for testing and the hand trace
    public void printHeap() {
        System.out.print("[");
        for (int i = 0; i < heap.size(); i++) {
            Node n = heap.get(i);
            System.out.print(n.stopId() + ":" + n.cost());
            if (i < heap.size() - 1) System.out.print(", ");
        }
        System.out.println("]");
    }
}