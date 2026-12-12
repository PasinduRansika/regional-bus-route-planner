import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

// Loads stops and roads from CSV and applies R-based road closures and congestion
public class DataLoader {

    private static final ArrayList<Stop> stops = new ArrayList<>();
    private static final ArrayList<Road> roads = new ArrayList<>();

    public static void loadStops() throws IOException {
        // Clear existing entries so reloading does not duplicate stops
        stops.clear();

        try (FileReader fr = new FileReader("data/stops.csv");
             BufferedReader br = new BufferedReader(fr)) {

            br.readLine(); // Skip CSV header

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");

                int stopId = Integer.parseInt(data[0].trim());
                String stopName = data[1].trim();
                String districtName = data[2].trim();

                stops.add(new Stop(stopId, stopName, districtName));
            }
        }
    }

    public static void loadRoads(int r) throws IOException {
        // Clear existing entries so reloading does not duplicate roads
        roads.clear();

        int congestionDivisor = (r % 4) + 3;
        int congestionExtraMinutes = ((r % 5) + 1) * 5;
        int closedLastDigit = r % 10;

        try (FileReader fr = new FileReader("data/roads.csv");
             BufferedReader br = new BufferedReader(fr)) {

            br.readLine(); // Skip CSV header

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",");

                int roadId = Integer.parseInt(data[0].trim());
                int stopA = Integer.parseInt(data[1].trim());
                int stopB = Integer.parseInt(data[2].trim());
                String routeNo = data[3].trim();
                int timeMin = Integer.parseInt(data[4].trim());
                double fareRs = Double.parseDouble(data[5].trim());

                // Apply congestion rule before creating the Road object
                int effectiveTimeMin = timeMin;
                if (roadId % congestionDivisor == 0) {
                    effectiveTimeMin += congestionExtraMinutes;
                }

                Road road = new Road(roadId, stopA, stopB, routeNo, effectiveTimeMin, fareRs);

                // Apply closed-road rule based on the last digit of R
                if (roadId % 10 == closedLastDigit) {
                    road.setClosed(true);
                }

                roads.add(road);
            }
        }
    }

    public static ArrayList<Stop> getStops() {
        return stops;
    }

    public static ArrayList<Road> getRoads() {
        return roads;
    }
}