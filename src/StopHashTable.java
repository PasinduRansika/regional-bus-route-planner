import java.util.ArrayList;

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

        buckets = new ArrayList<>(capacity);

        for (int i = 0; i < capacity; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    // Converts stop names into a consistent format
    private String normalize(String stopName) {
        return stopName.trim().toLowerCase();
    }

    // Calculates the bucket index using a custom hash function
    private int getBucketIndex(String key) {

        int hash = 0;

        for (int i = 0; i < key.length(); i++) {
            hash = (hash * 37 + key.charAt(i)) % buckets.size();
        }

        return hash;
    }

    // Inserts a stop or updates an existing entry
    public void put(String stopName, Stop stop) {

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