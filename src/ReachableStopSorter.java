import java.util.ArrayList;

public class ReachableStopSorter {

    public record ReachableStop(int stopId, String stopName, double cost) { }

    public void sortByCost(ArrayList<ReachableStop> list) {
        mergeSort(list, 0, list.size() - 1);
    }

    private void mergeSort(ArrayList<ReachableStop> list, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    private void merge(ArrayList<ReachableStop> list, int left, int mid, int right) {
        ArrayList<ReachableStop> merged = new ArrayList<>();
        int i = left, j = mid + 1;

        while (i <= mid && j <= right) {
            if (list.get(i).cost() <= list.get(j).cost()) merged.add(list.get(i++));
            else merged.add(list.get(j++));
        }
        while (i <= mid) merged.add(list.get(i++));
        while (j <= right) merged.add(list.get(j++));

        for (int k = 0; k < merged.size(); k++) list.set(left + k, merged.get(k));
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