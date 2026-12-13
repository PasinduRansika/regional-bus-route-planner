import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

// Loads the two files and applies the R rules
public class DataLoader {

    private static final ArrayList<Stop> stops = new ArrayList<>();
    private static final ArrayList<Road> roads = new ArrayList<>();

    // Reads the stops.csv file and creates objects from the data
    public static void loadStops() throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader("data/stops.csv"))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] d = line.split(",");
                stops.add(new Stop(Integer.parseInt(d[0]), d[1], d[2]));
            }
        }
    }

    public static void loadRoads(int r) throws IOException {

        // R rules
        int closedDigit = r % 10;
        int divisor     = (r % 4) + 3;
        int extra       = ((r % 5) + 1) * 5;

        try (BufferedReader br = new BufferedReader(new FileReader("data/roads.csv"))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] d = line.split(",");
                int id = Integer.parseInt(d[0]);

                // gets the original time
                Road road = new Road(id, Integer.parseInt(d[1]), Integer.parseInt(d[2]), d[3],  Integer.parseInt(d[4]),  Integer.parseInt(d[5]));

                // marking road as closed
                if (id % 10 == closedDigit) road.setClosed(true);
                // if the road is congestion extra time will add
                if (id % divisor == 0) road.addDelay(extra);
                roads.add(road);
            }
        }
    }

    // print changes like Is Road closed or not, changed time, Home Stop
    public static void printChanges(int r) {
        System.out.print("Closed:");
        for (Road road : roads) {
            if (road.isClosed()) System.out.print(" " + road.getRoadId());
        }
        System.out.println();

        System.out.println("Congested (+" + (((r % 5) + 1) * 5) + " min):");

        for (Road road : roads) {
            if (road.getTime() != road.getBaseTime()) {
                System.out.println("Road " + road.getRoadId() + ": " + road.getBaseTime() + " -> " + road.getTime());
            }
        }

        int home = (r % 50) + 1;
        // The List start from 0 but the stop id starts at 1 - stops.get(home - 1)
        System.out.println("Home stop: " + home + " (" + stops.get(home - 1).stopName() + ")");
    }

    public static ArrayList<Stop> getStops() { return stops; }
    public static ArrayList<Road> getRoads() { return roads; }
}