/**
 * Map.java
 * Interface that all Map implementations must satisfy.
 * Defines the standard operations for a key-value store with String keys.
 */
public interface Map {
    Object  put(String key, Object data);   // insert or update; returns old value or null
    Object  get(String key);                // retrieve value by key; null if not found
    boolean containsKey(String key);        // true if key exists in the map
    Object  remove(String key);             // delete entry; returns removed value or null
    void    print();                        // display all contents
    int     size();                         // number of key-value pairs currently stored
}
