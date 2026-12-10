import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class DataLoader {

    private static ArrayList<Stop> stops = new ArrayList<>();
    private static ArrayList<Road> roads = new ArrayList<>();

    public static void loadStops() throws IOException {

        // clear the list before loading to avoid duplicates
        stops.clear();

        try (FileReader fr = new FileReader("data/stops.csv");
             BufferedReader br = new BufferedReader(fr)) {

            br.readLine(); // Skip the CSV header

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                int stopId = Integer.parseInt(data[0]);
                String stopName = data[1];
                String districtName = data[2];

                Stop stop = new Stop(stopId, stopName, districtName);
                stops.add(stop);
            }
        }
    }

    public static void loadRoads() throws IOException {

        // clear the list before loading to avoid duplicates
        roads.clear();

        try (FileReader fr = new FileReader("data/roads.csv");
             BufferedReader br = new BufferedReader(fr)) {

            br.readLine(); // Skip the CSV header

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                int roadId = Integer.parseInt(data[0]);
                int stopA = Integer.parseInt(data[1]);
                int stopB = Integer.parseInt(data[2]);
                String routeNo = data[3];
                int timeMin = Integer.parseInt(data[4]);
                double fareRs = Double.parseDouble(data[5]);

                Road road = new Road(roadId, stopA, stopB, routeNo, timeMin, fareRs);
                roads.add(road);
            }
        }
    }

    // Getters provide controlled access to stops and roads
    public static ArrayList<Stop> getStops() {
        return stops;
    }

    public static ArrayList<Road> getRoads() {
        return roads;
    }
}
