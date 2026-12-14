package Restaurant_Manager;

import java.util.ArrayList;

// CIS-221 MAP ADT2 - Hash Map: ArrayList-based separate chaining.
// Each table slot is a bucket containing a list of MapEntry<K,V> objects.
public class ArrayListChainingMap<K, V> implements MapInterface<K, V> {
    private ArrayList<MapEntry<K, V>>[] table;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public ArrayListChainingMap() {
        table = (ArrayList<MapEntry<K, V>>[]) new ArrayList[DEFAULT_CAPACITY];
        size = 0;
    }

    private int hash(K key) {
        // Exactly the method introduced in class. Ticket IDs are positive integers.
        return Math.abs(key.hashCode()) % table.length;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        ArrayList<MapEntry<K, V>>[] oldTable = table;
        table = (ArrayList<MapEntry<K, V>>[]) new ArrayList[oldTable.length * 2];
        size = 0;
        for (ArrayList<MapEntry<K, V>> bucket : oldTable) {
            if (bucket != null) {
                for (MapEntry<K, V> entry : bucket) {
                    put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    @Override
    public V put(K key, V value) {
        if (key == null) throw new IllegalArgumentException("Null keys not allowed.");
        int index = hash(key);
        if (table[index] != null) {
            for (MapEntry<K, V> entry : table[index]) {
                if (entry.getKey().equals(key)) {
                    V oldValue = entry.getValue();
                    entry.setValue(value);
                    return oldValue;
                }
            }
        }
        if ((double) (size + 1) / table.length > LOAD_FACTOR) {
            rehash();
            index = hash(key);
        }
        if (table[index] == null) {
            table[index] = new ArrayList<>();
        }
        table[index].add(new MapEntry<>(key, value));
        size++;
        return null;
    }

    @Override
    public V get(K key) {
        if (key == null) throw new IllegalArgumentException("Null keys not allowed.");
        int index = hash(key);
        if (table[index] == null) return null;
        for (MapEntry<K, V> entry : table[index]) {
            if (entry.getKey().equals(key)) return entry.getValue();
        }
        return null;
    }

    @Override
    public V remove(K key) {
        if (key == null) throw new IllegalArgumentException("Null keys not allowed.");
        int index = hash(key);
        if (table[index] == null) return null;
        ArrayList<MapEntry<K, V>> bucket = table[index];
        for (int i = 0; i < bucket.size(); i++) {
            if (bucket.get(i).getKey().equals(key)) {
                V removedValue = bucket.get(i).getValue();
                bucket.remove(i);
                size--;
                return removedValue;
            }
        }
        return null;
    }

    @Override
    public boolean contains(K key) {
        if (key == null) throw new IllegalArgumentException("Null keys not allowed.");
        int index = hash(key);
        if (table[index] == null) return false;
        for (MapEntry<K, V> entry : table[index]) {
            if (entry.getKey().equals(key)) return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean isFull() {
        return false; // Chaining allows new entries and rehash grows the table.
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void display() {
        System.out.println("\n--- HASH TABLE STATE ---");
        for (int i = 0; i < table.length; i++) {
            System.out.print("Bucket " + i + ": ");
            if (table[i] == null || table[i].isEmpty()) {
                System.out.println("empty");
            } else {
                for (MapEntry<K, V> entry : table[i]) {
                    System.out.print(entry + " -> ");
                }
                System.out.println("null");
            }
        }
        System.out.println("Total entries: " + size);
        System.out.println("Number of buckets: " + table.length);
        System.out.printf("Load factor: %.2f%n", (double) size / table.length);
    }
}
