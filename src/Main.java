import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Simple interactive CLI program for any user to query the bus network
public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("\n< < < < Bus Route Planner > > > >");
        System.out.println("Welcome to the Bus Route System!\n");

        Scanner sc = new Scanner(System.in);

        // Ask the user for rule number R (e.g., 67) so any user/test case can run it
        int r = askInt(sc, "Enter R value (e.g. 67): ", 67);

        DataLoader.loadStops(); // Load stops from CSV
        DataLoader.loadRoads(r); // Load roads and apply R rules

        List<Stop> stops = DataLoader.getStops();
        List<Road> roads = DataLoader.getRoads();
        int maxStopId = findMaxStopId(stops);

        // Build two-way graph and custom hash table for fast stop lookup by name
        BusGraph graph = new BusGraph(maxStopId);
        for (Road road : roads) {
            graph.addRoad(road);
        }

        StopHashTable stopTable = new StopHashTable(Math.max(16, stops.size() * 2));
        for (Stop stop : stops) {
            stopTable.put(stop.getStopName(), stop);
        }

        DijkstraPlanner planner = new DijkstraPlanner(graph, maxStopId);
        ReachableStopSorter sorter = new ReachableStopSorter();

        while (true) {
            System.out.println("\n< : : : : MENU : : : : >");
            System.out.println("Enter [1] to < FIND BEST ROUTE >");
            System.out.println("Enter [2] to < VIEW REACHABLE STOPS (SORTED) >");
            System.out.println("Enter [3] to < SEARCH STOP BY NAME >");
            System.out.println("Enter [0] to < EXIT >");
            System.out.print("ENTER: ");

            String choice = sc.nextLine().trim();

            if ("0".equals(choice)) {
                System.out.println("\n<<< Thank you! Have a safe trip! >>>\n");
                break;
            } else if ("1".equals(choice)) {
                findRouteMenu(sc, stopTable, planner); // Best route by TIME or FARE
            } else if ("2".equals(choice)) {
                reachableStopsMenu(sc, stops, stopTable, planner, sorter); // Sorted reachable stops
            } else if ("3".equals(choice)) {
                searchStopMenu(sc, stopTable); // Lookup stop using StopHashTable
            } else {
                System.out.println("\n# Invalid! Please enter a valid menu number. #");
            }
        }
    }

    // Menu [1]: asks user for start stop, destination stop, and cost type
    private static void findRouteMenu(Scanner sc, StopHashTable stopTable, DijkstraPlanner planner) {
        System.out.println("\n< : : : : Find Best Route : : : : >");
        int startId = askStopId(sc, stopTable, "Enter Start Stop Name or ID: ");
        int endId = askStopId(sc, stopTable, "Enter Destination Stop Name or ID: ");

        if (startId < 0 || endId < 0) {
            System.out.println("\n!!! Stop not found !!!");
            return;
        }

        DijkstraPlanner.CostType mode = askCostType(sc);
        DijkstraPlanner.RouteResult result = planner.findBestRoute(startId, endId, mode);
        System.out.println();
        planner.printRoute(result, stopTable);
    }

    // Menu [2]: finds reachable stops from a chosen start stop and sorts them by cost
    private static void reachableStopsMenu(Scanner sc, List<Stop> stops, StopHashTable stopTable,
                                           DijkstraPlanner planner, ReachableStopSorter sorter) {
        System.out.println("\n< : : : : Reachable Stops Sorted by Cost : : : : >");
        int startId = askStopId(sc, stopTable, "Enter Start Stop Name or ID: ");

        if (startId < 0) {
            System.out.println("\n!!! Stop not found !!!");
            return;
        }

        DijkstraPlanner.CostType mode = askCostType(sc);
        ArrayList<ReachableStopSorter.ReachableStop> reachable = new ArrayList<>();

        for (Stop stop : stops) {
            int id = stop.getStopId();
            if (id == startId) continue; // Skip starting stop itself
            DijkstraPlanner.RouteResult res = planner.findBestRoute(startId, id, mode);
            if (res.isReachable()) {
                reachable.add(new ReachableStopSorter.ReachableStop(id, stop.getStopName(), res.totalCost()));
            }
        }

        List<ReachableStopSorter.ReachableStop> sorted = sorter.sortByCost(reachable);
        System.out.println();
        sorter.printSortedStops(startId, sorted, mode);
    }

    // Menu [3]: searches for a stop by name using the custom StopHashTable
    private static void searchStopMenu(Scanner sc, StopHashTable stopTable) {
        System.out.println("\n< : : : : Search Stop by Name : : : : >");
        System.out.print("Enter Stop Name: ");
        String name = sc.nextLine().trim();
        Stop stop = stopTable.get(name);
        if (stop != null) {
            System.out.println("|** Found **| " + stop);
        } else {
            System.out.println("\n!!! Stop not found !!!");
        }
    }

    // Accepts either a stop name (via StopHashTable) or a numeric stop ID
    private static int askStopId(Scanner sc, StopHashTable stopTable, String prompt) {
        System.out.print(prompt);
        String input = sc.nextLine().trim();
        if (input.isEmpty()) return -1;

        Stop byName = stopTable.get(input);
        if (byName != null) return byName.getStopId();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Lets user pick TIME or FARE optimization
    private static DijkstraPlanner.CostType askCostType(Scanner sc) {
        System.out.println("Enter [1] for < TRAVEL TIME (min) >");
        System.out.println("Enter [2] for < FARE (Rs.) >");
        System.out.print("ENTER: ");
        return "2".equals(sc.nextLine().trim())
                ? DijkstraPlanner.CostType.FARE
                : DijkstraPlanner.CostType.TIME;
    }

    // Reads an integer safely, falling back to defaultVal if input is blank/invalid
    private static int askInt(Scanner sc, String prompt, int defaultVal) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return defaultVal;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("# Invalid number, using " + defaultVal + " #");
            return defaultVal;
        }
    }

    // Finds the largest stop ID so BusGraph and MinHeap are sized properly
    private static int findMaxStopId(List<Stop> stops) {
        int max = 0;
        for (Stop s : stops) {
            if (s.getStopId() > max) max = s.getStopId();
        }
        return max;
    }
}