import java.util.ArrayList;

// Sorts reachable stops by cost using my own merge sort
public class ReachableStopSorter {

    public record ReachableStop(int stopId, String stopName, double cost) { }

    public void sortByCost(ArrayList<ReachableStop> list) {
        mergeSort(list, 0, list.size() - 1);
    }

    // split in half until one item is left, then merge the halves
    private void mergeSort(ArrayList<ReachableStop> list, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2; // safe from int overflow
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    // join two sorted halves by always taking the smaller front item
    private void merge(ArrayList<ReachableStop> list, int left, int mid, int right) {
        ArrayList<ReachableStop> merged = new ArrayList<>();
        int i = left, j = mid + 1;

        while (i <= mid && j <= right) {
            // <= keeps equal costs in their old order (stable sort)
            if (list.get(i).cost() <= list.get(j).cost()) {
                merged.add(list.get(i));
                i++;
            } else {
                merged.add(list.get(j));
                j++;
            }
        }
        while (i <= mid) {
            merged.add(list.get(i));
            i++;
        }
        while (j <= right) {
            merged.add(list.get(j));
            j++;
        }

        // copy the sorted part back into the list
        for (int k = 0; k < merged.size(); k++) {
            list.set(left + k, merged.get(k));
        }
    }

    public void printSortedStops(int startStopId, ArrayList<ReachableStop> list,
                                 DijkstraPlanner.CostType type) {
        System.out.println("Reachable stops from " + startStopId + " (" + list.size() + "):");
        for (ReachableStop s : list) {
            String cost = (type == DijkstraPlanner.CostType.TIME)
                    ? (int) s.cost() + " min" : "Rs. " + (int) s.cost();
            System.out.println("Stop " + s.stopId() + " (" + s.stopName() + ") -> " + cost);
        }
    }
}