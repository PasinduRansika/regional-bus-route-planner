import java.util.ArrayList;

public class StopHashTable {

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
        buckets = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            buckets.add(new ArrayList<>());
        }
    }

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
        return Math.floorMod(hash, buckets.size());
    }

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