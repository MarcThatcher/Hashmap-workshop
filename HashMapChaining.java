import java.util.LinkedList;

/**
 * HashMapChaining.java
 *
 * Part 2: HashMap implementation using separate chaining.
 *
 * The table is an array of LinkedLists (buckets).  When two keys hash to
 * the same bucket index, their MapNodes are stored in the same list —
 * this is the "chain".  Searching within a chain is O(chain length), so
 * performance depends heavily on keeping the load factor low.
 *
 * Implements the Map interface.
 */
public class HashMapChaining implements Map {

    // Array of buckets; each bucket is a linked list of MapNode entries
    private LinkedList<MapNode>[] buckets;
    private int size;       // total number of key-value pairs currently stored
    private int capacity;   // number of buckets (fixed at construction time)

    /**
     * Constructs a hash map with the given number of buckets.
     * Each bucket is initialised to an empty LinkedList so we never
     * encounter a null bucket during insert or search.
     *
     * @param initialCapacity number of buckets to allocate
     */
    @SuppressWarnings("unchecked")
    // The cast to LinkedList<MapNode>[] is unavoidable with Java's generic
    // arrays; the @SuppressWarnings annotation silences the compiler warning.
    public HashMapChaining(int initialCapacity) {
        this.capacity = initialCapacity;
        this.buckets  = new LinkedList[capacity];
        this.size     = 0;

        // Pre-populate every bucket with an empty list
        for (int i = 0; i < capacity; i++) {
            buckets[i] = new LinkedList<>();
        }
    }

    /**
     * Maps a String key to a bucket index in [0, capacity).
     *
     * Math.abs() is needed because hashCode() can return Integer.MIN_VALUE,
     * whose absolute value overflows back to negative.  The bitwise AND
     * alternative (key.hashCode() & 0x7fffffff) is also common, but
     * Math.abs is easier to read.
     */
    private int hash(String key) {
        return Math.abs(key.hashCode()) % capacity;
    }

    /**
     * Inserts a key-value pair into the map.
     * If the key already exists its value is updated in place.
     *
     * Average case O(1); worst case O(n) if all keys collide.
     *
     * @return the old value if the key existed, null for a brand-new entry
     */
    @Override
    public Object put(String key, Object data) {
        int index = hash(key);                   // which bucket?
        LinkedList<MapNode> chain = buckets[index];

        // Search the chain for an existing entry with the same key
        for (MapNode node : chain) {
            if (node.getKey().equals(key)) {
                // Key already present — update value and return old one
                Object oldValue = node.getData();
                node.setData(data);
                return oldValue;
            }
        }

        // Key not found in this chain — add a new node at the end
        chain.add(new MapNode(key, data));
        size++;
        return null;   // signals that this was a new entry
    }

    /**
     * Retrieves the value associated with the given key.
     *
     * @return the value, or null if the key is not in the map
     */
    @Override
    public Object get(String key) {
        int index = hash(key);

        // Search only the single bucket this key hashes to
        for (MapNode node : buckets[index]) {
            if (node.getKey().equals(key)) {
                return node.getData();
            }
        }
        return null;   // key not found
    }

    /**
     * Returns true if the map contains the given key.
     * Delegates to get() to avoid duplicating the search logic.
     */
    @Override
    public boolean containsKey(String key) {
        return get(key) != null;
    }

    /**
     * Removes the entry with the given key from the map.
     *
     * @return the removed value, or null if the key was not present
     */
    @Override
    public Object remove(String key) {
        int index = hash(key);
        LinkedList<MapNode> chain = buckets[index];

        // Use an iterator so we can safely remove while traversing
        java.util.Iterator<MapNode> it = chain.iterator();
        while (it.hasNext()) {
            MapNode node = it.next();
            if (node.getKey().equals(key)) {
                Object value = node.getData();
                it.remove();   // removes the current node from the chain
                size--;
                return value;
            }
        }
        return null;   // key was not in the map
    }

    /** Returns the total number of key-value pairs stored. */
    @Override
    public int size() {
        return size;
    }

    /**
     * Prints every non-empty bucket, showing all entries in each chain,
     * followed by summary statistics (total entries, current load factor).
     */
    @Override
    public void print() {
        System.out.println("\n=== HashMap Contents (Separate Chaining) ===");
        for (int i = 0; i < capacity; i++) {
            if (!buckets[i].isEmpty()) {
                System.out.print("Bucket " + i + ": ");
                for (MapNode node : buckets[i]) {
                    System.out.print("[" + node.getKey() + ":" + node.getData() + "] ");
                }
                System.out.println();
            }
        }
        System.out.println("Total entries: " + size);
        System.out.printf("Load factor:   %.2f%n", (double) size / capacity);
    }

    /**
     * Prints collision statistics:
     *   - number of empty buckets
     *   - maximum chain length (worst-case search depth)
     *   - total number of collisions (keys that had to share a bucket)
     *   - average chain length across non-empty buckets
     *
     * These figures help students see the practical effect of the load factor.
     */
    public void printCollisionStats() {
        int emptyBuckets    = 0;
        int maxChainLength  = 0;
        int totalCollisions = 0;
        int nonEmptyBuckets = 0;

        for (int i = 0; i < capacity; i++) {
            int chainLength = buckets[i].size();

            if (chainLength == 0) {
                emptyBuckets++;
            } else {
                nonEmptyBuckets++;
                if (chainLength > maxChainLength) {
                    maxChainLength = chainLength;
                }
                // Every key beyond the first in a bucket is a collision
                if (chainLength > 1) {
                    totalCollisions += chainLength - 1;
                }
            }
        }

        double avgChainLength = (nonEmptyBuckets == 0)
                ? 0.0
                : (double) size / nonEmptyBuckets;

        System.out.println("\n--- Collision Statistics ---");
        System.out.println("  Capacity:                 " + capacity);
        System.out.println("  Entries stored:           " + size);
        System.out.printf ("  Load factor:              %.2f%n", (double) size / capacity);
        System.out.println("  Empty buckets:            " + emptyBuckets);
        System.out.println("  Non-empty buckets:        " + nonEmptyBuckets);
        System.out.println("  Max chain length:         " + maxChainLength);
        System.out.println("  Total collisions:         " + totalCollisions);
        System.out.printf ("  Avg chain length (used):  %.2f%n", avgChainLength);
    }
}
