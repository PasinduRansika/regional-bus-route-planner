import java.util.ArrayList;
import java.util.List;

public class ReachableStopSorter {

    // Holds one reachable stop and its shortest travel time or fare from the start stop
    public static class ReachableStop {
        public final int stopId;
        public final String stopName;
        public final double cost;

        public ReachableStop(int stopId, String stopName, double cost) {
            this.stopId = stopId;
            this.stopName = stopName;
            this.cost = cost;
        }
    }

    // Public entry point: sorts a copy of the list by cost in ascending order
    public List<ReachableStop> sortByCost(List<ReachableStop> items) {
        List<ReachableStop> result = new ArrayList<>(items);
        if (result.size() <= 1) {
            return result;
        }
        mergeSort(result, 0, result.size() - 1);
        return result;
    }

    // Recursively splits result[left..right] and merges sorted halves
    private void mergeSort(List<ReachableStop> list, int left, int right) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    // Merges two sorted sub-ranges: list[left..mid] and list[mid+1..right]
    private void merge(List<ReachableStop> list, int left, int mid, int right) {
        List<ReachableStop> merged = new ArrayList<>(right - left + 1);

        int i = left;      // Pointer for left sorted half
        int j = mid + 1;   // Pointer for right sorted half

        while (i <= mid && j <= right) {
            // <= keeps items with equal cost in their original relative order
            if (list.get(i).cost <= list.get(j).cost) {
                merged.add(list.get(i));
                i++;
            } else {
                merged.add(list.get(j));
                j++;
            }
        }

        // Copy any remaining elements from the left half
        while (i <= mid) {
            merged.add(list.get(i));
            i++;
        }

        // Copy any remaining elements from the right half
        while (j <= right) {
            merged.add(list.get(j));
            j++;
        }

        // Write sorted elements back into list[left..right]
        for (int k = 0; k < merged.size(); k++) {
            list.set(left + k, merged.get(k));
        }
    }

    // Prints sorted reachable stops with matching cost units
    public void printSortedStops(int startStopId, List<ReachableStop> sortedStops,
                                 DijkstraPlanner.CostType costType) {
        String unit = (costType == DijkstraPlanner.CostType.TIME) ? " min" : " Rs.";
        String modeLabel = (costType == DijkstraPlanner.CostType.TIME) ? "Travel Time" : "Fare";

        System.out.println("=== Reachable Stops from Stop " + startStopId
                + " Sorted by " + modeLabel + " ===");

        if (sortedStops.isEmpty()) {
            System.out.println("No reachable stops found.");
            return;
        }

        for (ReachableStop entry : sortedStops) {
            System.out.println("Stop " + entry.stopId + " (" + entry.stopName + ") -> "
                    + entry.cost + unit);
        }
    }
}