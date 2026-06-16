/**
 * MapNode.java
 * Represents a single key-value entry stored in the hash table.
 * The key is always a String; the value can be any Object.
 */
public class MapNode {
    private String key;
    private Object data;

    public MapNode(String key, Object data) {
        this.key = key;
        this.data = data;
    }

    public String getKey()             { return key; }
    public Object getData()            { return data; }
    public void setData(Object data)   { this.data = data; }

    @Override
    public String toString() {
        return "Key: " + key + ", Value: " + data;
    }
}
