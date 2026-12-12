public class Road {

    private int roadId;
    private int stopA;
    private int stopB;
    private String routeNo;
    private int timeMin;
    private double fareRs;
    private boolean isClosed;

    public Road(int roadId, int stopA, int stopB, String routeNo, int timeMin, double fareRs) {
        this.roadId = roadId;
        this.stopA = stopA;
        this.stopB = stopB;
        this.routeNo = routeNo;
        this.timeMin = timeMin;
        this.fareRs = fareRs;
        this.isClosed = false;
    }

    // Getters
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

    public boolean isClosed() {
        return isClosed;
    }

    // Setter for applying the R-based closed-road rule during loading
    public void setClosed(boolean closed) {
        this.isClosed = closed;
    }

    // Friendly display text for road details
    @Override
    public String toString() {
        String status = isClosed ? "CLOSED" : "OPEN";
        return "Road " + roadId + " [Route " + routeNo + ": Stop " + stopA
                + " <-> Stop " + stopB + ", " + timeMin + " min, Rs. " + fareRs + ", " + status + "]";
    }
}