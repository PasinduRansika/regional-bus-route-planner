// One town (stop) from stops.csv
public record Stop(int stopId, String stopName, String districtName) {

    @Override
    public String toString() {
        return stopName + " (ID: " + stopId + ", District: " + districtName + ")";
    }
}