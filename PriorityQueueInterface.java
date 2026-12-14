package Restaurant_Manager;

// The same ADT methods used in the CIS-221 priority queue slides.
public interface PriorityQueueInterface<T extends Comparable<T>> {
    void insert(T value);
    T removeMax();
    T peekMax();
    boolean isEmpty();
    int size();
}
