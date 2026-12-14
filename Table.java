package Restaurant_Manager;

public class Table {
    //table number
    private int num;
    //capacity of table
    private int capacity;
    //status (empty, busy,dirty)
    private String status;
    private Order order;
    private boolean orderSent;

    //constructor
    public Table(int num, int capacity){
        this.num = num;
        this.capacity = capacity;
        this.status = Status.EMPTY; //start as empty
        this.order = null;
        this.orderSent = false;
    }

    //seat a group. true = table was empty. false = busy
    public boolean seat(){
        if(status.equals(Status.EMPTY)){
            status = Status.BUSY;
            order = new Order();
            orderSent = false;
            return true;
        }
        return false;
    }

    //If a group leaves, this frees the table
    public boolean free(){
        if (status.equals(Status.BUSY)){
            status = Status.DIRTY;
            order = null;
            orderSent = false;
            return true;
        }
        return false;
    }

    //For the busser to clean the table
    public boolean clean(){
        if(status.equals(Status.DIRTY)){
            status = Status.EMPTY;
            return true;
        }
        return false;
    }

    //return the values
    public int getNum(){
        return num;
    }
    public int getCapacity(){
        return capacity;
    }
    public String getStatus(){
        return status;
    }
    public boolean isOrderSent(){
        return orderSent;
    }

    public void setOrderSent(boolean sent){
        orderSent = sent;
    }

    public Order getOrder(){
        return order;
    }
}
