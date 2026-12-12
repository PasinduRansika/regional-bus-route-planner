import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Simple interactive CLI program for any user to query the bus network
public class Main {

    static void main() throws IOException {
        System.out.println("\n< < < < Bus Route Planner > > > >");
        System.out.println("Welcome to the Bus Route System!\n");

        Scanner sc = new Scanner(System.in);

        // Ask the user for rule number R (e.g., 67) so any user/test case can run it
        int r = askRValue(sc);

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
            stopTable.put(stop.stopName(), stop);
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

            switch (choice) {
                case "0" -> {
                    System.out.println("\n<<< Thank you! Have a safe trip! >>>\n");
                    return;
                }
                case "1" -> findRouteMenu(sc, stopTable, planner); // Best route by TIME or FARE
                case "2" -> reachableStopsMenu(sc, stops, stopTable, planner, sorter); // Sorted reachable stops
                case "3" -> searchStopMenu(sc, stopTable); // Lookup stop using StopHashTable
                default -> System.out.println("\n# Invalid! Please enter a valid menu number. #");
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
            int id = stop.stopId();
            if (id == startId) continue; // Skip starting stop itself
            DijkstraPlanner.RouteResult res = planner.findBestRoute(startId, id, mode);
            if (res.isReachable()) {
                reachable.add(new ReachableStopSorter.ReachableStop(id, stop.stopName(), res.totalCost()));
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
        if (byName != null) return byName.stopId();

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

    // Reads rule number R safely, defaulting to 67 if blank or invalid
    private static int askRValue(Scanner sc) {
        System.out.print("Enter R value (e.g. 67): ");
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return 67;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("# Invalid number, using 67 #");
            return 67;
        }
    }

    // Finds the largest stop ID so BusGraph and MinHeap are sized properly
    private static int findMaxStopId(List<Stop> stops) {
        int max = 0;
        for (Stop s : stops) {
            if (s.stopId() > max) max = s.stopId();
        }
        return max;
    }
}