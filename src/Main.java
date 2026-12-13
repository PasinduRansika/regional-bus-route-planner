import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Interactive command-line interface for querying the regional bus route network
public class Main {

    // Java 25 entry point; avoids redundant 'public' modifier warning in IntelliJ
    static void main() throws IOException {
        System.out.println("\n< < < < Bus Route Planner > > > >");
        System.out.println("Welcome to the Bus Route System!\n");

        Scanner sc = new Scanner(System.in);

        // Read rule number R (defaulting to 67) and compute home stop as (R mod 50) + 1
        int r = askRValue(sc);
        int homeStopId = (r % 50) + 1;
        System.out.println("Rule R = " + r + " | Home Stop ID = " + homeStopId);

        // Load stops and roads from CSV files and apply R-based congestion and closure rules
        DataLoader.loadStops();
        DataLoader.loadRoads(r);
        DataLoader.printChanges(r);

        List<Stop> stops = DataLoader.getStops();
        List<Road> roads = DataLoader.getRoads();
        int maxStopId = findMaxStopId(stops);

        // Populate the bidirectional adjacency-list graph with all loaded road segments
        BusGraph graph = new BusGraph(maxStopId);
        for (Road road : roads) {
            graph.addRoad(road);
        }
        
        // Populate the custom separate-chaining hash table for case-insensitive stop name lookup
        StopHashTable stopTable = new StopHashTable(Math.max(16, stops.size() * 2));
        for (Stop stop : stops) {
            stopTable.put(stop.stopName(), stop);
        }

        // Initialize shortest-path planner and custom Merge Sort helper for reachable stops
        DijkstraPlanner planner = new DijkstraPlanner(graph, maxStopId);
        ReachableStopSorter sorter = new ReachableStopSorter();

        while (true) {
            System.out.println("\n< : : : : MENU : : : : >");
            System.out.println("Enter [1] to < FIND BEST ROUTE >");
            System.out.println("Enter [2] to < VIEW REACHABLE STOPS FROM HOME STOP (SORTED) >");
            System.out.println("Enter [3] to < SEARCH STOP BY NAME >");
            System.out.println("Enter [0] to < EXIT >");
            System.out.print("ENTER: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "0" -> {
                    System.out.println("\n<<< Thank you! Have a safe trip! >>>\n");
                    return;
                }
                case "1" -> findRouteMenu(sc, stopTable, planner); // Find optimal route by TIME or FARE
                case "2" -> reachableStopsMenu(sc, homeStopId, stops, planner, sorter); // Sort reachable stops from home stop
                case "3" -> searchStopMenu(sc, stopTable); // Look up a stop by name in StopHashTable
                default -> System.out.println("\n# Invalid! Please enter a valid menu number. #");
            }
        }
    }

    // Menu [1]: prompts for origin stop, destination stop, and optimization mode, then prints best route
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

    // Menu [2]: computes reachable stops from homeStopId ((R mod 50) + 1) and sorts them via Merge Sort
    private static void reachableStopsMenu(Scanner sc, int homeStopId, List<Stop> stops,
                                           DijkstraPlanner planner, ReachableStopSorter sorter) {
        System.out.println("\n< : : : : Reachable Stops from Home Stop " + homeStopId + " Sorted by Cost : : : : >");

        DijkstraPlanner.CostType mode = askCostType(sc);
        ArrayList<ReachableStopSorter.ReachableStop> reachable = new ArrayList<>();

        for (Stop stop : stops) {
            int id = stop.stopId();
            if (id == homeStopId) continue; // Exclude the home stop itself from destinations
            DijkstraPlanner.RouteResult res = planner.findBestRoute(homeStopId, id, mode);
            if (res.isReachable()) {
                reachable.add(new ReachableStopSorter.ReachableStop(id, stop.stopName(), res.totalCost()));
            }
        }

        List<ReachableStopSorter.ReachableStop> sorted = sorter.sortByCost(reachable);
        System.out.println();
        sorter.printSortedStops(homeStopId, sorted, mode);
    }

    // Menu [3]: looks up a single stop by name using the custom StopHashTable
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

    // Resolves user input as either a stop name (via StopHashTable) or a numeric stop ID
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

    // Prompts the user to select travel time (minutes) or fare (Rs.) optimization
    private static DijkstraPlanner.CostType askCostType(Scanner sc) {
        System.out.println("Enter [1] for < TRAVEL TIME (min) >");
        System.out.println("Enter [2] for < FARE (Rs.) >");
        System.out.print("ENTER: ");
        return "2".equals(sc.nextLine().trim())
                ? DijkstraPlanner.CostType.FARE
                : DijkstraPlanner.CostType.TIME;
    }

    // Reads rule number R safely, defaulting to 67 when left blank or non-numeric
    private static int askRValue(Scanner sc) {
        System.out.print("Reg. no. digits R: ");
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return 67;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("# Invalid number, using 67 #");
            return 67;
        }
    }

    // Finds the maximum stopId so BusGraph, MinHeap, and lookup arrays are properly sized
    private static int findMaxStopId(List<Stop> stops) {
        int max = 0;
        for (Stop s : stops) {
            if (s.stopId() > max) max = s.stopId();
        }
        return max;
    }
}