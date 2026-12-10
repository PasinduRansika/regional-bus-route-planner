import java.util.ArrayList;
import java.util.Arrays;

public class MinHeap {

    public static class Node {
        public final int stopId;
        public double cost;

        public Node(int stopId, double cost) {
            this.stopId = stopId;
            this.cost = cost;
        }
    }

    private final ArrayList<Node> heap;
    private final int[] position; // position[stopId] = current index in heap, or -1 if not present

    public MinHeap(int maxStopId) {
        if (maxStopId < 0) {
            throw new IllegalArgumentException("maxStopId cannot be negative");
        }
        this.heap = new ArrayList<>();
        this.position = new int[maxStopId + 1];
        Arrays.fill(this.position, -1);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public boolean contains(int stopId) {
        return stopId >= 0 && stopId < position.length && position[stopId] != -1;
    }

    public void insert(int stopId, double cost) {
        if (contains(stopId)) {
            decreaseKey(stopId, cost);
            return;
        }

        Node node = new Node(stopId, cost);
        heap.add(node);
        int currentIndex = heap.size() - 1;
        position[stopId] = currentIndex;
        siftUp(currentIndex);
    }

    public Node extractMin() {
        if (heap.isEmpty()) {
            return null;
        }

        Node minNode = heap.get(0);
        position[minNode.stopId] = -1;

        int lastIndex = heap.size() - 1;
        Node lastNode = heap.remove(lastIndex);

        if (!heap.isEmpty()) {
            heap.set(0, lastNode);
            position[lastNode.stopId] = 0;
            siftDown(0);
        }

        return minNode;
    }

    public void decreaseKey(int stopId, double newCost) {
        if (!contains(stopId)) {
            return;
        }

        int index = position[stopId];
        Node node = heap.get(index);

        if (newCost < node.cost) {
            node.cost = newCost;
            siftUp(index);
        }
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap.get(index).cost < heap.get(parentIndex).cost) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        int size = heap.size();

        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && heap.get(left).cost < heap.get(smallest).cost) {
                smallest = left;
            }
            if (right < size && heap.get(right).cost < heap.get(smallest).cost) {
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

    private void swap(int i, int j) {
        Node first = heap.get(i);
        Node second = heap.get(j);

        heap.set(i, second);
        heap.set(j, first);

        position[first.stopId] = j;
        position[second.stopId] = i;
    }
}