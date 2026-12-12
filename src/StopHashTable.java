import java.util.ArrayList;
import java.util.Locale;

// Custom hash table using separate chaining to look up Stop objects by name
public class StopHashTable {

    // Stores a stop name and its matching Stop object
    private static class Entry {

        final String key;
        Stop value;

        Entry(String key, Stop value) {
            this.key = key;
            this.value = value;
        }
    }

    // ArrayList containing the hash table buckets
    private final ArrayList<ArrayList<Entry>> buckets;

    // Creates the hash table with the given capacity
    public StopHashTable(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }

        buckets = new ArrayList<>(capacity);

        for (int i = 0; i < capacity; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    // Converts stop names into a consistent format
    private String normalize(String stopName) {

        if (stopName == null) {
            return "";
        }

        return stopName.trim().toLowerCase(Locale.ROOT);
    }

    // Calculates the bucket index using a custom hash function
    private int getBucketIndex(String key) {

        int hash = 0;

        for (int i = 0; i < key.length(); i++) {
            hash = hash * 31 + key.charAt(i);
        }

        // Ensures the bucket index is never negative
        return Math.floorMod(hash, buckets.size());
    }

    // Inserts a stop or updates an existing entry
    public void put(String stopName, Stop stop) {

        if (stopName == null || stop == null) {
            return;
        }

        String key = normalize(stopName);
        int index = getBucketIndex(key);

        ArrayList<Entry> bucket = buckets.get(index);

        // Check whether the key already exists
        for (Entry entry : bucket) {

            if (entry.key.equals(key)) {
                entry.value = stop;
                return;
            }
        }

        // Add a new entry if the key does not exist
        bucket.add(new Entry(key, stop));
    }

    // Searches for a stop by name
    public Stop get(String stopName) {

        if (stopName == null) {
            return null;
        }

        String key = normalize(stopName);
        int index = getBucketIndex(key);

        ArrayList<Entry> bucket = buckets.get(index);

        // Search through the bucket
        for (Entry entry : bucket) {

            if (entry.key.equals(key)) {
                return entry.value;
            }
        }

        // Return null if the stop is not found
        return null;
    }
}
