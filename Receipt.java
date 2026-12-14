package Restaurant_Manager;

public class Receipt {
    private int number; //key
    private int tableNumber;
    private Order order; // finished order
    private double total;

    public Receipt(int number, int tableNumber, Order order){
        this.number = number;
        this.tableNumber = tableNumber;
        this.order = order;
        this.total = order.calculateTotal();
    }

    public int getNumber(){
        return number;
    }
    public int getTableNumber(){
        return tableNumber;
    }
    public Order getOrder(){
        return order;
    }
    public double getTotal(){
        return total;
    }
}
