public class Road {

    private final int roadId;
    private final int stopA;
    private final int stopB;
    private final String routeNo;
    private final int baseTime;
    private int time; // time changes due to congestion
    private final int fareRs;
    private boolean isClosed;

    public Road(int roadId, int stopA, int stopB, String routeNo, int baseTime, int fareRs) {

        if (stopA == stopB) {
            throw new IllegalArgumentException("A road must connect two different stops");
        }

        this.roadId = roadId;
        this.stopA = stopA;
        this.stopB = stopB;
        this.routeNo = routeNo.trim();
        this.baseTime = baseTime;
        this.time = baseTime;
        this.fareRs = fareRs;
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

    public int getBaseTime() {
        return baseTime;
    }

    public int getTime() {
        return time;
    }

    public int getFareRs() {
        return fareRs;
    }

    public boolean isClosed() {
        return isClosed;
    }

    // Setter for applying the R-based closed-road rule during loading
    public void setClosed(boolean closed) {
        this.isClosed = closed;
    }

    public void addDelay(int minutes){
        time += minutes;
    }

    public String timeText(){
        if(time != baseTime){
            return time + " min (was " + baseTime + ")";
        }
        else return time + " min";
    }

    // Friendly display text for road details
    @Override
    public String toString() {
        String status = isClosed ? "CLOSED" : "OPEN";

        return "Road " + roadId + " [Route " + routeNo + ": Stop " + stopA
                + " <-> Stop " + stopB + ", " + timeText() + ", Rs. "
                + fareRs + ", " + status + "]";
    }
}