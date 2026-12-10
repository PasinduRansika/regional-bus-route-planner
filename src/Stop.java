public class Stop {

    private final int stopId;
    private final String stopName;
    private final String districtName;

    public Stop(int stopId, String stopName, String districtName) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.districtName = districtName;
    }

    // getters (we only use getters because, once the data is loaded - we don't need to change it)
    public int getStopId() {
        return stopId;
    }

    public String getStopName() {
        return stopName;
    }

    public String getDistrictName() {
        return districtName;
    }

    @Override
    public String toString() {
        return "Stop{" +
                "stopId=" + stopId +
                ", stopName='" + stopName + '\'' +
                ", districtName='" + districtName + '\'' +
                '}';
    }
}
