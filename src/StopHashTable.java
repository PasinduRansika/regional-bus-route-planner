import java.util.ArrayList;

// Custom hash table using separate chaining to look up Stop objects by name
public class StopHashTable {

    // Stores one normalized stop-name key and its matching Stop object inside a bucket
    private static class Entry {
        final String key;
        Stop value;

        Entry(String key, Stop value) {
            this.key = key;
            this.value = value;
        }
    }

    private final ArrayList<ArrayList<Entry>> buckets;

    public StopHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        // Initialize each bucket list so collisions can chain cleanly
        buckets = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    // Standardizes lookup keys so spacing and letter case do not cause misses
    private String normalize(String stopName) {
        if (stopName == null) {
            return "";
        }
        return stopName.trim().toLowerCase();
    }

    // Custom hash function: rolling prime multiplier (31) mapped safely into 0..size-1
    private int getBucketIndex(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = hash * 31 + key.charAt(i);
        }
        // floorMod avoids negative array indices when int overflow wraps negative
        return Math.floorMod(hash, buckets.size());
    }

    // Inserts a new stop entry or updates value in place if the key already exists
    public void put(String stopName, Stop stop) {
        if (stopName == null || stop == null) {
            return;
        }
        String key = normalize(stopName);
        int index = getBucketIndex(key);
        ArrayList<Entry> bucket = buckets.get(index);

        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                entry.value = stop;
                return;
            }
        }
        bucket.add(new Entry(key, stop));
    }

    // Returns the matching Stop for stopName, or null if not found
    public Stop get(String stopName) {
        if (stopName == null) {
            return null;
        }
        String key = normalize(stopName);
        int index = getBucketIndex(key);
        ArrayList<Entry> bucket = buckets.get(index);

        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
        }
        return null;
    }
}