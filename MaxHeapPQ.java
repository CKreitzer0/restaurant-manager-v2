package Restaurant_Manager;

import java.util.ArrayList;

// Based on the max-heap implementation taught in CIS-221.
public class MaxHeapPQ<T extends Comparable<T>> implements PriorityQueueInterface<T> {
    private ArrayList<T> heap;

    public MaxHeapPQ() {
        heap = new ArrayList<>();
    }

    private int parent(int i) { return (i - 1) / 2; }
    private int left(int i) { return 2 * i + 1; }
    private int right(int i) { return 2 * i + 2; }

    @Override
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    @Override
    public int size() {
        return heap.size();
    }

    @Override
    public T peekMax() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }
        return heap.get(0);
    }

    @Override
    public void insert(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Cannot insert null");
        }
        heap.add(value);
        siftUp(heap.size() - 1);
    }

    @Override
    public T removeMax() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }
        T max = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return max;
    }

    private void siftUp(int i) {
        while (i > 0 && heap.get(parent(i)).compareTo(heap.get(i)) < 0) {
            swap(i, parent(i));
            i = parent(i);
        }
    }

    private void siftDown(int i) {
        int maxIndex = i;
        int l = left(i);
        if (l < heap.size() && heap.get(l).compareTo(heap.get(maxIndex)) > 0) {
            maxIndex = l;
        }
        int r = right(i);
        if (r < heap.size() && heap.get(r).compareTo(heap.get(maxIndex)) > 0) {
            maxIndex = r;
        }
        if (i != maxIndex) {
            swap(i, maxIndex);
            siftDown(maxIndex);
        }
    }

    private void swap(int a, int b) {
        T temp = heap.get(a);
        heap.set(a, heap.get(b));
        heap.set(b, temp);
    }

    // Used to scan pending tickets (heap array order, NOT priority order).
    public T get(int index) {
        if (index < 0 || index >= heap.size()) {
            return null;
        }
        return heap.get(index);
    }

    // A display-only copy so the UI shows the actual removal order.
    // The real priority queue is NOT modified.
    public T getByPriority(int index) {
        if (index < 0 || index >= heap.size()) {
            return null;
        }
        MaxHeapPQ<T> copy = new MaxHeapPQ<>();
        for (int i = 0; i < heap.size(); i++) {
            copy.insert(heap.get(i));
        }
        T value = null;
        for (int i = 0; i <= index; i++) {
            value = copy.removeMax();
        }
        return value;
    }

    // Extra operation needed by the old "Undo newest" button.
    // Finding an arbitrary element is O(n), unlike removeMax().
    public boolean remove(T value) {
        int index = -1;
        for (int i = 0; i < heap.size(); i++) {
            if (heap.get(i) == value) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            return false;
        }

        T last = heap.remove(heap.size() - 1);
        if (index < heap.size()) {
            heap.set(index, last);
            if (index > 0 && heap.get(index).compareTo(heap.get(parent(index))) > 0) {
                siftUp(index);
            } else {
                siftDown(index);
            }
        }
        return true;
    }
}
