// One road from roads.csv (it can be used in both directions)
public class Road {

    private final int roadId;
    private final int stopA;
    private final int stopB;
    private final String routeNo;
    private final int baseTime;   // time from the file, never changes
    private int time;             // time after congestion
    private final int fareRs;     // fares are whole rupees, so int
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
        this.time = baseTime;     // starts the same as the file value
        this.fareRs = fareRs;
    }

    public int getRoadId() { return roadId; }
    public int getStopA() { return stopA; }
    public int getStopB() { return stopB; }
    public String getRouteNo() { return routeNo; }
    public int getBaseTime() { return baseTime; }
    public int getTime() { return time; }
    public int getFareRs() { return fareRs; }
    public boolean isClosed() { return isClosed; }

    // used for the closed-road rule
    public void setClosed(boolean closed) {
        this.isClosed = closed;
    }

    // used for the congestion rule
    public void addDelay(int minutes) {
        time += minutes;
    }

    // shows the old time too if the road is congested
    public String timeText() {
        if (time != baseTime) {
            return time + " min (was " + baseTime + ")";
        }
        return time + " min";
    }

    @Override
    public String toString() {
        String status = isClosed ? "CLOSED" : "OPEN";
        return "Road " + roadId + " [Route " + routeNo + ": Stop " + stopA
                + " <-> Stop " + stopB + ", " + timeText() + ", Rs. "
                + fareRs + ", " + status + "]";
    }
}