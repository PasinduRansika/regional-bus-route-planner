import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

// Loads the two CSV files and applies the R rules
public class DataLoader {

    private static final ArrayList<Stop> stops = new ArrayList<>();
    private static final ArrayList<Road> roads = new ArrayList<>();

    // reads stops.csv and makes a Stop for each line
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

    // reads roads.csv, makes a Road for each line and applies the closed and congested rules
    public static void loadRoads(int r) throws IOException {
        // R rules, worked out once before the loop
        int closedDigit = r % 10;
        int divisor = (r % 4) + 3;
        int extra = ((r % 5) + 1) * 5;

        try (BufferedReader br = new BufferedReader(new FileReader("data/roads.csv"))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] d = line.split(",");
                int id = Integer.parseInt(d[0]);

                // pass the original time, so it is kept as baseTime
                Road road = new Road(id, Integer.parseInt(d[1]), Integer.parseInt(d[2]), d[3],
                        Integer.parseInt(d[4]), Integer.parseInt(d[5]));

                if (id % 10 == closedDigit) road.setClosed(true);   // closed road
                if (id % divisor == 0) road.addDelay(extra);        // congested road
                roads.add(road);
            }
        }
    }

    // Stage 1 printout: closed roads, changed times and the home stop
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
        // the list starts at 0 but stop IDs start at 1, so use home - 1
        System.out.println("Home stop: " + home + " (" + stops.get(home - 1).stopName() + ")");
    }

    public static ArrayList<Stop> getStops() { return stops; }
    public static ArrayList<Road> getRoads() { return roads; }
}