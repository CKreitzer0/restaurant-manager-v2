package Restaurant_Manager;

public class Party {
    private String name;
    private int size;
    private boolean vip;
    private int tableNum; //0 means not seated

    public Party(String name, int size, boolean vip){
        this.name = name;
        this.size = size;
        this.vip = vip;
        this.tableNum = 0;
    }

    public String getName(){
        return name;
    }
    public int getSize(){
        return size;
    }
    public boolean isVIP(){
        return vip;
    }
    public int getTableNum(){
        return tableNum;
    }
    public void setTableNum(int n){
        tableNum = n;
    }
}
