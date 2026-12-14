package Restaurant_Manager;
//MaxHeapPQ always removes the biggest item, so flip it
//smaller distance = bigger priority
public class PathEntry implements Comparable<PathEntry>{
    private int node;
    private int distance;

    public PathEntry(int node, int distance){
        this.node = node;
        this.distance = distance;
    }

    public int getNode(){
        return node;
    }
    public int getDistance(){
        return distance;
    }

    @Override
    public int compareTo(PathEntry other){
        if(distance < other.distance){
            return 1;
        }
        if(distance > other.distance){
            return -1;
        }
        return 0;
    }
}
