/**
 * HashMapLinearProbing.java
 *
 * Part 4: HashMap implementation using open addressing with linear probing.
 *
 * Unlike separate chaining, this implementation stores all entries directly
 * in a flat array — no linked lists.  When a collision occurs the algorithm
 * steps forward through the array (wrapping around) until it finds an empty
 * slot.
 *
 * Deletion is handled with a "tombstone" sentinel (DELETED) so that probing
 * chains are not broken when a middle element is removed.
 *
 * Performance degrades as the load factor rises above ~0.7; a warning is
 * printed when this threshold is reached.
 *
 * Implements the Map interface.
 */
public class HashMapLinearProbing implements Map {

    private MapNode[] table;      // flat array holding all entries
    private int size;             // number of live key-value pairs
    private int capacity;         // total slots in the array

    /**
     * Sentinel node placed in slots where a key was deleted.
     * Its presence keeps probing chains intact: a search does not stop at
     * a DELETED slot (it might be blocking a key inserted later), but an
     * insertion CAN reuse a DELETED slot.
     */
    private final MapNode DELETED = new MapNode("__DELETED__", null);

    /** Load factor threshold above which a warning is printed. */
    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    /**
     * Constructs an empty linear-probing hash map with the given capacity.
     *
     * @param initialCapacity number of slots to allocate
     */
    public HashMapLinearProbing(int initialCapacity) {
        this.capacity = initialCapacity;
        this.table    = new MapNode[capacity];
        this.size     = 0;
        // Java initialises reference arrays to null, so no explicit init needed
    }

    /**
     * Maps a String key to a slot index in [0, capacity).
     */
    private int hash(String key) {
        return Math.abs(key.hashCode()) % capacity;
    }

    /**
     * Inserts or updates a key-value pair using linear probing.
     *
     * Probing sequence: hash(key), hash(key)+1, hash(key)+2, ... (mod capacity)
     *
     * During the probe we remember the first DELETED slot we encounter so
     * we can reuse it for a new entry even if the probe continues past it
     * (to check whether the key already exists further along the chain).
     *
     * @return the old value if the key already existed, null for a new entry
     */
    @Override
    public Object put(String key, Object data) {
        // Warn if the table is getting too full — performance will degrade
        if ((double) size / capacity >= LOAD_FACTOR_THRESHOLD) {
            System.out.println("Warning: load factor >= " + LOAD_FACTOR_THRESHOLD
                    + " — consider using a larger table.");
        }

        int startIndex    = hash(key);
        int firstDeleted  = -1;   // index of the first tombstone we pass

        for (int i = 0; i < capacity; i++) {
            int index = (startIndex + i) % capacity;   // wrap around

            if (table[index] == null) {
                // Empty slot — key definitely not in the table
                int insertAt = (firstDeleted != -1) ? firstDeleted : index;
                table[insertAt] = new MapNode(key, data);
                size++;
                return null;   // brand-new entry

            } else if (table[index] == DELETED) {
                // Tombstone — remember it but keep probing
                if (firstDeleted == -1) firstDeleted = index;

            } else if (table[index].getKey().equals(key)) {
                // Found the key — update value in place
                Object oldValue = table[index].getData();
                table[index].setData(data);
                return oldValue;
            }
        }

        // Table is full of live or deleted entries but key was not found
        if (firstDeleted != -1) {
            // Reuse a tombstone slot
            table[firstDeleted] = new MapNode(key, data);
            size++;
            return null;
        }

        // Should not reach here if the table is properly sized
        System.out.println("Error: hash table is completely full.");
        return null;
    }

    /**
     * Searches for the given key using the same probing sequence as put().
     * Stops at a null slot (key not present) but steps over DELETED slots.
     *
     * @return the associated value, or null if the key is not in the map
     */
    @Override
    public Object get(String key) {
        int startIndex = hash(key);

        for (int i = 0; i < capacity; i++) {
            int index = (startIndex + i) % capacity;

            if (table[index] == null) {
                // Genuine empty slot — key cannot be further along the chain
                return null;
            } else if (table[index] != DELETED && table[index].getKey().equals(key)) {
                return table[index].getData();
            }
            // DELETED slot: keep probing — the key may be past it
        }
        return null;   // probed every slot without finding the key
    }

    /**
     * Returns true if the map contains the given key.
     */
    @Override
    public boolean containsKey(String key) {
        return get(key) != null;
    }

    /**
     * Removes the entry with the given key by replacing it with the DELETED
     * tombstone, preserving the integrity of any probing chains that run
     * through this slot.
     *
     * @return the removed value, or null if the key was not found
     */
    @Override
    public Object remove(String key) {
        int startIndex = hash(key);

        for (int i = 0; i < capacity; i++) {
            int index = (startIndex + i) % capacity;

            if (table[index] == null) {
                // Key is not in the map
                return null;
            } else if (table[index] != DELETED && table[index].getKey().equals(key)) {
                Object value = table[index].getData();
                table[index] = DELETED;   // place tombstone, do NOT set null
                size--;
                return value;
            }
        }
        return null;
    }

    /** Returns the number of live key-value pairs. */
    @Override
    public int size() {
        return size;
    }

    /**
     * Prints the full contents of the array, showing each slot's index,
     * its state (empty / deleted / occupied), and the stored entry if any.
     * Also prints summary statistics.
     */
    @Override
    public void print() {
        System.out.println("\n=== HashMap Contents (Linear Probing) ===");
        for (int i = 0; i < capacity; i++) {
            if (table[i] == null) {
                System.out.printf("Slot %3d: [empty]%n", i);
            } else if (table[i] == DELETED) {
                System.out.printf("Slot %3d: [deleted]%n", i);
            } else {
                System.out.printf("Slot %3d: %s%n", i, table[i]);
            }
        }
        System.out.println("Total live entries: " + size);
        System.out.printf("Load factor:        %.2f%n", (double) size / capacity);
    }
}
