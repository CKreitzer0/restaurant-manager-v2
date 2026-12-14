package Restaurant_Manager;
//NEW ADDITION
public class HeapItem implements Comparable<HeapItem> {
    private String name;
    private double value;

    public HeapItem(String name, double value){
        this.name = name;
        this.value = value;
    }
    @Override
    public int compareTo(HeapItem other){
        if(value > other.value){
            return 1;
        }
        if(value < other.value){
            return -1;
        }
        return 0;
    }

    public String getName(){
        return name;
    }
    public double getValue(){
        return value;
    }
}
