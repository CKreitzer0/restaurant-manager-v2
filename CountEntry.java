package Restaurant_Manager;
//NEW ADDITION
public class CountEntry {
    private String name;
    private int count;
    private double revenue;

    public CountEntry(String name){
        this.name = name;
        count = 0;
        revenue = 0;
    }

    public void add(int quantity, double money){
        count = count + quantity;
        revenue = revenue + money;
    }

    public String getName(){
        return name;
    }
    public int getCount(){
        return count;
    }
    public double getRevenue(){
        return revenue;
    }
}
