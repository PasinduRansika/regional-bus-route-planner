import java.util.ArrayList;

// Hash table to find a stop by name, using separate chaining
public class StopHashTable {

    // one entry: the stop name (key) and the stop
    private static class Entry {
        final String key;
        Stop value;

        Entry(String key, Stop value) {
            this.key = key;
            this.value = value;
        }
    }

    // each bucket is a list, so stops with the same hash can share it
    private final ArrayList<ArrayList<Entry>> buckets = new ArrayList<>();

    public StopHashTable(int capacity) {
        for (int i = 0; i < capacity; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    // ignore spaces and capitals, so "  kADAwatha " finds Kadawatha
    private String normalize(String stopName) {
        return stopName.trim().toLowerCase();
    }

    // my hash function: base 37, and % inside the loop keeps it small and positive
    private int getBucketIndex(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = (hash * 37 + key.charAt(i)) % buckets.size();
        }
        return hash;
    }

    // adds a stop, or updates it if the name is already there
    public void put(String stopName, Stop stop) {
        String key = normalize(stopName);
        ArrayList<Entry> bucket = buckets.get(getBucketIndex(key));
        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                entry.value = stop;
                return;
            }
        }
        bucket.add(new Entry(key, stop));
    }

    // the hash finds the bucket, then equals() finds the right name in it
    public Stop get(String stopName) {
        String key = normalize(stopName);
        ArrayList<Entry> bucket = buckets.get(getBucketIndex(key));
        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
        }
        return null; // not found
    }

    // prints only the buckets that have a collision (2 or more stops)
    public void printBuckets() {
        for (int i = 0; i < buckets.size(); i++) {
            ArrayList<Entry> bucket = buckets.get(i);
            if (bucket.size() >= 2) {
                System.out.print("Bucket " + i + ":");
                for (Entry entry : bucket) System.out.print(" " + entry.key);
                System.out.println();
            }
        }
    }
}