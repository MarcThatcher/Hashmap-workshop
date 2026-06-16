/**
 * HashExplorer.java
 *
 * Part 1: Exploring hash functions.
 * Implements two hash functions and compares how evenly they distribute
 * a set of String keys across a hash table.
 */
public class HashExplorer {

    /**
     * Simple division method hash function.
     *
     * Converts the key to an integer using Java's built-in hashCode(),
     * takes the absolute value (hashCode can be negative), then applies
     * modulo tableSize to get a valid array index.
     *
     * Weakness: Java's hashCode distribution can produce clustering for
     * certain string patterns, especially with small table sizes.
     *
     * @param key       the String key to hash
     * @param tableSize the number of buckets in the table
     * @return          an index in the range [0, tableSize)
     */
    public static int simpleHash(String key, int tableSize) {
        return Math.abs(key.hashCode()) % tableSize;
    }

    /**
     * Improved hash using the Multiply-Add-Divide (MAD) method.
     *
     * Formula: ((a * hashCode + b) % p) % tableSize
     *   a  — multiplier (must not be 0 mod p)
     *   b  — additive constant
     *   p  — a prime number larger than tableSize
     *
     * The extra multiplication and addition before the final modulo
     * helps break up patterns that cause clustering in the simple method,
     * typically producing a more uniform distribution.
     *
     * @param key       the String key to hash
     * @param tableSize the number of buckets in the table
     * @return          an index in the range [0, tableSize)
     */
    public static int madHash(String key, int tableSize) {
        int a = 7;    // multiplier — chosen to be coprime with p
        int b = 3;    // additive constant
        int p = 101;  // prime number larger than tableSize

        // Use long arithmetic to avoid integer overflow before the modulo
        long hashCode = key.hashCode();
        return (int)(((a * hashCode + b) % p + p) % p % tableSize);
        //                                  ^^^
        // The "+ p" before the second % ensures the result is non-negative
        // even when hashCode is negative (Java's % can return negative values).
    }

    /**
     * Counts how many collisions each hash function produces for a given
     * set of keys and table size, then prints a per-bucket breakdown.
     *
     * A collision is any key that maps to a bucket already occupied by
     * another key — i.e. bucket count > 1 means (count - 1) collisions
     * for that bucket.
     *
     * @param keys      the array of keys to hash
     * @param tableSize the number of buckets
     */
    public static void countCollisions(String[] keys, int tableSize) {
        // One counter array per hash method
        int[] simpleCounts = new int[tableSize];
        int[] madCounts    = new int[tableSize];

        // Tally how many keys land in each bucket
        for (String key : keys) {
            simpleCounts[simpleHash(key, tableSize)]++;
            madCounts[madHash(key, tableSize)]++;
        }

        // --- Simple hash report ---
        System.out.println("\n--- Simple Hash Collision Report ---");
        int simpleCollisions = 0;
        for (int i = 0; i < tableSize; i++) {
            if (simpleCounts[i] > 0) {
                System.out.printf("  Bucket %2d: %d key(s)%s%n",
                        i, simpleCounts[i],
                        simpleCounts[i] > 1 ? "  <-- COLLISION" : "");
            }
            // Each extra key beyond the first in a bucket is a collision
            if (simpleCounts[i] > 1) simpleCollisions += simpleCounts[i] - 1;
        }
        System.out.println("  Total collisions (simple): " + simpleCollisions);

        // --- MAD hash report ---
        System.out.println("\n--- MAD Hash Collision Report ---");
        int madCollisions = 0;
        for (int i = 0; i < tableSize; i++) {
            if (madCounts[i] > 0) {
                System.out.printf("  Bucket %2d: %d key(s)%s%n",
                        i, madCounts[i],
                        madCounts[i] > 1 ? "  <-- COLLISION" : "");
            }
            if (madCounts[i] > 1) madCollisions += madCounts[i] - 1;
        }
        System.out.println("  Total collisions (MAD):    " + madCollisions);
    }

    public static void main(String[] args) {
        String[] testKeys = {
            "alice", "bob", "charlie", "david", "emma",
            "frank", "grace", "henry", "iris", "jack"
        };
        int tableSize = 7;

        // Print per-key hash values for both methods
        System.out.println("Key            Simple Hash    MAD Hash");
        System.out.println("----------     -----------    --------");
        for (String key : testKeys) {
            int simple = simpleHash(key, tableSize);
            int mad    = madHash(key, tableSize);
            System.out.printf("%-14s %d              %d%n", key, simple, mad);
        }

        // Show full collision breakdown for each method
        countCollisions(testKeys, tableSize);
    }
}
