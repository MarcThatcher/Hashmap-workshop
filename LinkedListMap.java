import java.util.LinkedList;

/**
 * LinkedListMap.java
 *
 * A simple Map implementation that stores all entries in a single LinkedList.
 * Every operation (put, get, remove, containsKey) performs a linear scan,
 * giving O(n) time complexity for all operations.
 *
 * This class exists purely as a performance baseline so students can compare
 * its O(n) behaviour against the O(1) average-case behaviour of HashMap
 * implementations.
 */
public class LinkedListMap implements Map {

    // All entries live in one flat list — no hashing, no buckets
    private LinkedList<MapNode> list;
    private int size;

    public LinkedListMap() {
        list = new LinkedList<>();
        size = 0;
    }

    /**
     * Inserts a new key-value pair, or updates the value if the key already exists.
     * O(n) — must scan the whole list to check for duplicates.
     *
     * @return the old value if the key existed, null for a new entry
     */
    @Override
    public Object put(String key, Object data) {
        // Scan for an existing node with this key
        for (MapNode node : list) {
            if (node.getKey().equals(key)) {
                Object old = node.getData();
                node.setData(data);   // update in place
                return old;
            }
        }
        // Key not found — add a new node at the end
        list.add(new MapNode(key, data));
        size++;
        return null;
    }

    /**
     * Returns the value associated with the given key, or null if not found.
     * O(n).
     */
    @Override
    public Object get(String key) {
        for (MapNode node : list) {
            if (node.getKey().equals(key)) {
                return node.getData();
            }
        }
        return null;
    }

    /**
     * Returns true if the map contains an entry with the given key.
     * O(n).
     */
    @Override
    public boolean containsKey(String key) {
        return get(key) != null;
    }

    /**
     * Removes the entry with the given key and returns its value.
     * Returns null if the key was not found.
     * O(n).
     */
    @Override
    public Object remove(String key) {
        // Iterator-based removal avoids ConcurrentModificationException
        java.util.Iterator<MapNode> it = list.iterator();
        while (it.hasNext()) {
            MapNode node = it.next();
            if (node.getKey().equals(key)) {
                Object value = node.getData();
                it.remove();
                size--;
                return value;
            }
        }
        return null;
    }

    /** Returns the number of entries currently stored. */
    @Override
    public int size() {
        return size;
    }

    /** Prints every entry in insertion order. */
    @Override
    public void print() {
        System.out.println("\n=== LinkedListMap Contents ===");
        for (MapNode node : list) {
            System.out.println("  " + node);
        }
        System.out.println("Total entries: " + size);
    }
}
