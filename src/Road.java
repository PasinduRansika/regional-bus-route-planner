public class Road {

    private final int roadId;
    private final int stopA;
    private final int stopB;
    private final String routeNo;
    private final int timeMin;
    private final double fareRs;

    public Road(int roadId, int stopA, int stopB, String routeNo, int timeMin, double fareRs) {
        this.roadId = roadId;
        this.stopA = stopA;
        this.stopB = stopB;
        this.routeNo = routeNo;
        this.timeMin = timeMin;
        this.fareRs = fareRs;
    }

    // getters (we only use getters because, once the data is loaded - we don't need to change it)
    public int getRoadId() {
        return roadId;
    }

    public int getStopA() {
        return stopA;
    }

    public int getStopB() {
        return stopB;
    }

    public String getRouteNo() {
        return routeNo;
    }

    public int getTimeMin() {
        return timeMin;
    }

    public double getFareRs() {
        return fareRs;
    }

    @Override
    public String toString() {
        return "Road{" +
                "roadId=" + roadId +
                ", stopA=" + stopA +
                ", stopB=" + stopB +
                ", routeNo='" + routeNo + '\'' +
                ", timeMin=" + timeMin +
                ", fareRs=" + fareRs +
                '}';
    }
}
