public class Road {

    private final int roadId;
    private final int stopA;
    private final int stopB;
    private final String routeNo;
    private final int timeMin;
    private final double fareRs;
    private boolean isClosed;

    public Road(int roadId, int stopA, int stopB, String routeNo, int timeMin, double fareRs) {

        if (roadId < 0) {
            throw new IllegalArgumentException("roadId cannot be negative");
        }

        if (stopA < 0 || stopB < 0) {
            throw new IllegalArgumentException("Stop IDs cannot be negative");
        }

        if (stopA == stopB) {
            throw new IllegalArgumentException("A road must connect two different stops");
        }

        if (timeMin < 0) {
            throw new IllegalArgumentException("timeMin cannot be negative: " + timeMin);
        }

        if (fareRs < 0 || !Double.isFinite(fareRs)) {
            throw new IllegalArgumentException("fareRs must be a valid non-negative number");
        }

        if (routeNo == null || routeNo.trim().isEmpty()) {
            throw new IllegalArgumentException("routeNo cannot be null or blank");
        }

        this.roadId = roadId;
        this.stopA = stopA;
        this.stopB = stopB;
        this.routeNo = routeNo.trim();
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
                + " <-> Stop " + stopB + ", " + timeMin + " min, Rs. "
                + fareRs + ", " + status + "]";
    }
}