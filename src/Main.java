import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// Menu program for the bus route planner
public class Main {

    static void main() throws IOException {
        System.out.println("\n< < < < Bus Route Planner > > > >");
        System.out.println("Welcome to the Bus Route System!\n");

        Scanner sc = new Scanner(System.in);

        // R = last two digits of my registration number, home stop = (R mod 50) + 1
        int r = askRValue(sc);
        int homeStopId = (r % 50) + 1;
        System.out.println("R = " + r + " | Home Stop ID = " + homeStopId);

        // load the files, apply the R rules and print the Stage 1 changes
        DataLoader.loadStops();
        DataLoader.loadRoads(r);
        DataLoader.printChanges(r);

        ArrayList<Stop> stops = DataLoader.getStops();
        ArrayList<Road> roads = DataLoader.getRoads();
        int maxStopId = findMaxStopId(stops);

        // build the graph
        BusGraph graph = new BusGraph(maxStopId);
        for (Road road : roads) {
            graph.addRoad(road);
        }

        // build the hash table for finding stops by name (53 buckets, a prime)
        StopHashTable stopTable = new StopHashTable(53);
        for (Stop stop : stops) {
            stopTable.put(stop.stopName(), stop);
        }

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
                case "1" -> findRouteMenu(sc, stopTable, planner);
                case "2" -> reachableStopsMenu(sc, homeStopId, stops, planner, sorter);
                case "3" -> searchStopMenu(sc, stopTable);
                default -> System.out.println("\n# Invalid! Please enter a valid menu number. #");
            }
        }
    }

    // menu 1: best route between two stops by time or fare
    private static void findRouteMenu(Scanner sc, StopHashTable stopTable, DijkstraPlanner planner) {
        System.out.println("\n< : : : : Find Best Route : : : : >");
        int startId = askStopId(sc, stopTable, "Enter Start Stop Name or ID: ");
        int endId = askStopId(sc, stopTable, "Enter Destination Stop Name or ID: ");

        if (startId < 0 || endId < 0) {
            System.out.println("\n!!! Stop not found !!!");
            return;
        }

        DijkstraPlanner.CostType mode = askCostType(sc);
        planner.run(startId, mode);
        System.out.println();
        planner.printRoute(endId, mode);
    }

    // menu 2: all stops reachable from home, sorted by cost
    private static void reachableStopsMenu(Scanner sc, int homeStopId, ArrayList<Stop> stops,
                                           DijkstraPlanner planner, ReachableStopSorter sorter) {
        System.out.println("\n< : : : : Reachable Stops from Home Stop " + homeStopId + " Sorted by Cost : : : : >");

        DijkstraPlanner.CostType mode = askCostType(sc);
        ArrayList<ReachableStopSorter.ReachableStop> reachable = new ArrayList<>();

        planner.run(homeStopId, mode); // one Dijkstra run gives the cost to every stop

        for (Stop stop : stops) {
            int id = stop.stopId();
            if (id == homeStopId) continue;
            double cost = planner.getDist(id);
            if (cost != Double.POSITIVE_INFINITY) {
                reachable.add(new ReachableStopSorter.ReachableStop(id, stop.stopName(), cost));
            }
        }

        sorter.sortByCost(reachable);
        System.out.println();
        sorter.printSortedStops(homeStopId, reachable, mode);
    }

    // menu 3: find a stop by name with the hash table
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

    // the user can type a stop name or a stop ID; returns -1 if not valid
    private static int askStopId(Scanner sc, StopHashTable stopTable, String prompt) {
        System.out.print(prompt);
        String input = sc.nextLine().trim();
        if (input.isEmpty()) return -1;

        Stop byName = stopTable.get(input);
        if (byName != null) return byName.stopId();

        try {
            int id = Integer.parseInt(input);
            return (id >= 1 && id <= DataLoader.getStops().size()) ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static DijkstraPlanner.CostType askCostType(Scanner sc) {
        System.out.println("Enter [1] for < TRAVEL TIME (min) >");
        System.out.println("Enter [2] for < FARE (Rs.) >");
        System.out.print("ENTER: ");
        return "2".equals(sc.nextLine().trim())
                ? DijkstraPlanner.CostType.FARE
                : DijkstraPlanner.CostType.TIME;
    }

    // reads R; uses 67 if the input is empty or not a number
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

    // the biggest stop ID, used to size the arrays
    private static int findMaxStopId(ArrayList<Stop> stops) {
        int max = 0;
        for (Stop s : stops) {
            if (s.stopId() > max) max = s.stopId();
        }
        return max;
    }
}