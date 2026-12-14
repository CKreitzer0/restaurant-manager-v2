package Restaurant_Manager;
//NEW ADDITION
public class HeapItem {
    private String name;
    private double value;

    public HeapItem(String name, double value){
        this.name = name;
        this.value = value;
    }

    public String getName(){
        return name;
    }
    public double getValue(){
        return value;
    }
}
