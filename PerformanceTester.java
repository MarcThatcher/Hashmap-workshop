import java.util.Random;

/**
 * PerformanceTester.java
 *
 * Part 3 & Part 4 extension: Compare the performance of three Map
 * implementations across different data sizes and load factors.
 *
 *   - LinkedListMap        : O(n) for all operations — baseline
 *   - HashMapChaining      : O(1) average using separate chaining
 *   - HashMapLinearProbing : O(1) average using open addressing
 *
 * Times are measured in milliseconds using System.currentTimeMillis().
 * Because the JVM warms up over successive calls, the first run for a
 * given size may appear slower than subsequent ones — this is normal.
 */
public class PerformanceTester {

    // Separator string used in headings (replaces Python's "=" * N syntax)
    private static final String SEP60 = "============================================================";
    private static final String SEP50 = "==================================================";

    /**
     * Generates an array of random lowercase strings of length 5–10.
     * Uses a fixed seed so results are reproducible across runs.
     *
     * @param count number of strings to generate
     * @return      array of random strings
     */
    public static String[] generateTestData(int count) {
        String[] data   = new String[count];
        Random   random = new Random(42);   // fixed seed for reproducibility

        for (int i = 0; i < count; i++) {
            int           length = 5 + random.nextInt(6);   // 5 to 10 characters
            StringBuilder sb     = new StringBuilder();
            for (int j = 0; j < length; j++) {
                sb.append((char)('a' + random.nextInt(26)));
            }
            data[i] = sb.toString();
        }
        return data;
    }

    /**
     * Inserts all key-value pairs into the given map and returns the
     * elapsed wall-clock time in milliseconds.
     *
     * @param map    the Map implementation under test
     * @param keys   array of keys to insert
     * @param values parallel array of values
     * @return       elapsed time in milliseconds
     */
    public static long testInsertions(Map map, String[] keys, String[] values) {
        long start = System.currentTimeMillis();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
        }
        return System.currentTimeMillis() - start;
    }

    /**
     * Retrieves every key from the given map and returns the elapsed
     * wall-clock time in milliseconds.
     *
     * @param map  the Map implementation under test
     * @param keys array of keys to look up
     * @return     elapsed time in milliseconds
     */
    public static long testRetrievals(Map map, String[] keys) {
        long start = System.currentTimeMillis();
        for (String key : keys) {
            map.get(key);
        }
        return System.currentTimeMillis() - start;
    }

    /**
     * Task 3.1 — main performance comparison.
     *
     * Runs insert and retrieval tests for three map implementations across
     * four data sizes, printing timing results and collision statistics for
     * the hash-based implementations.
     */
    public static void main(String[] args) {
        int[] testSizes = {100, 500, 1000, 2000};

        System.out.println("Performance Comparison: LinkedListMap vs HashMapChaining vs HashMapLinearProbing");
        System.out.println(SEP60);

        for (int size : testSizes) {
            System.out.println("\nTesting with " + size + " entries:");
            System.out.println("--------------------------------------------------");

            // Generate the same random keys and values for all implementations
            String[] keys   = generateTestData(size);
            String[] values = new String[size];
            for (int i = 0; i < size; i++) {
                values[i] = "Value_" + i;
            }

            // --- LinkedListMap (O(n) baseline) ---
            LinkedListMap llMap       = new LinkedListMap();
            long llInsertTime         = testInsertions(llMap, keys, values);
            long llRetrievalTime      = testRetrievals(llMap, keys);
            System.out.println("LinkedListMap  Insert Time:   " + llInsertTime    + " ms");
            System.out.println("LinkedListMap  Retrieval Time:" + llRetrievalTime + " ms");

            // --- HashMapChaining (load factor ~2.0 — deliberately high to show collisions) ---
            HashMapChaining hmMap     = new HashMapChaining(size / 2);
            long hmInsertTime         = testInsertions(hmMap, keys, values);
            long hmRetrievalTime      = testRetrievals(hmMap, keys);
            System.out.println("HashMapChaining Insert Time:   " + hmInsertTime    + " ms");
            System.out.println("HashMapChaining Retrieval Time:" + hmRetrievalTime + " ms");
            hmMap.printCollisionStats();

            // --- HashMapLinearProbing (capacity = size so load factor = 1.0) ---
            // Note: linear probing needs load factor < 1 or the table will fill up.
            // We use size * 2 here to keep the load factor around 0.5.
            HashMapLinearProbing lpMap = new HashMapLinearProbing(size * 2);
            long lpInsertTime          = testInsertions(lpMap, keys, values);
            long lpRetrievalTime       = testRetrievals(lpMap, keys);
            System.out.println("LinearProbing  Insert Time:   " + lpInsertTime    + " ms");
            System.out.println("LinearProbing  Retrieval Time:" + lpRetrievalTime + " ms");
        }

        // Also run the load factor experiment defined in Task 3.2
        testLoadFactors();
    }

    /**
     * Task 3.2 — Load factor impact analysis.
     *
     * Inserts 1000 entries into HashMapChaining tables of varying sizes,
     * showing how the load factor affects insert and retrieval performance
     * and collision counts.
     *
     * Table sizes chosen to give load factors of approximately:
     *   500  -> 2.00
     *   750  -> 1.33
     *  1000  -> 1.00
     *  1500  -> 0.67
     *  2000  -> 0.50
     */
    public static void testLoadFactors() {
        System.out.println("\n" + SEP50);
        System.out.println("Load Factor Impact Analysis (HashMapChaining, 1000 entries)");
        System.out.println(SEP50);

        String[] keys   = generateTestData(1000);
        String[] values = new String[1000];
        for (int i = 0; i < 1000; i++) {
            values[i] = "Value_" + i;
        }

        // Different table sizes produce different load factors for the same 1000 keys
        int[] tableSizes = {500, 750, 1000, 1500, 2000};

        for (int tableSize : tableSizes) {
            HashMapChaining map = new HashMapChaining(tableSize);

            long insertTime    = testInsertions(map, keys, values);
            long retrievalTime = testRetrievals(map, keys);
            double loadFactor  = (double) keys.length / tableSize;

            System.out.printf("%nTable size: %d  |  Load factor: %.2f%n", tableSize, loadFactor);
            System.out.printf("Insert time: %d ms  |  Retrieval time: %d ms%n",
                    insertTime, retrievalTime);
            map.printCollisionStats();
        }
    }
}
