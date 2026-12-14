package Restaurant_Manager;

// Based on CIS-221: MAP ADT2 - Hash Map, slide 7.
public interface MapInterface<K, V> {
    V put(K key, V value);
    V get(K key);
    V remove(K key);
    boolean contains(K key);
    boolean isEmpty();
    boolean isFull();
    int size();
    void display();
}
