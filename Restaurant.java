package Restaurant;

public class Restaurant {
    private MenuItems[] menu;
    private Floor floor;
    private double totalEarnings;
    private Kitchen kitchen;
    private int nextTicketNumber;
    // Key: ticket number. Value: the Ticket object and its current status.
    private MapInterface<Integer, Ticket> ticketHistory;

    //constructor
    public Restaurant(){
        //set menu
        menu = new MenuItems[]{
                new MenuItems("Pizza", 15.99),
                new MenuItems("Cheese Burger", 10.99),
                new MenuItems("Fries", 5.99),
                new MenuItems("Pasta", 12.99),
                new MenuItems("Salad", 7.99),
                new MenuItems("Soda", 3.99)

        };
        //set floor plan with tables
        floor = new Floor(new int[] {2,2,2,6,6,10});
        kitchen = new Kitchen();
        totalEarnings = 0;
        nextTicketNumber = 1;
        ticketHistory = new ArrayListChainingMap<>();
    }

    //SEATING SECTION
    //find smallest empty table that fits group
    public Table seatGroup(int groupSize){
        if (groupSize < 1){
            return null;
        }
        Table t = floor.findSmallest(groupSize);
        if(t == null){
            return null;
        }
        t.seat();
        return t;
    }

    //if a group leaves
    public boolean freeTable(int tableNum){
        Table t = floor.getTable(tableNum);
        // "Leave without ordering" must not discard an order or a pending ticket.
        if (t == null || !t.getStatus().equals(Status.BUSY) ||
                t.getOrder() == null || !t.getOrder().isEmpty() ||
                kitchen.hasPendingTicketForTable(tableNum)) {
            return false;
        }
        return t.free();
    }

    //busser cleans it
    public boolean cleanTable(int tableNum){
        Table t = floor.getTable(tableNum);
        if (t == null){
            return false;
        }
        return t.clean();
    }

    //MENU SECTION
    // menu numbers start at 1
    public MenuItems getMenuItems(int num){
        if (num < 1 || num > menu.length){
            return null;
        }
        return menu[num - 1];
    }

    public MenuItems[] getMenu(){
        return menu;
    }

    //ORDERS SECTION
    private Order getOrder(int tableNum){
        Table t = floor.getTable(tableNum);
        if (t == null){
            return null;
        }
        return t.getOrder();
    }

    //Returns true if the order contains the item
    private boolean containsItem(Order order, String name){
        for (int i = 0; i < order.size(); i++){
            if(order.getOrderItem(i).getItem().getName().equals(name)){
                return true;
            }
        }
        return false;
    }

    //Add item
    public boolean addItem(int tableNum, int menuNum, int quantity){
        Order order = getOrder(tableNum);
        MenuItems item = getMenuItems(menuNum);

        Table table = floor.getTable(tableNum);
        if (order == null || table == null || table.isOrderSent() ||
                item == null || quantity < 1){
            return false;
        }
        if (!item.getAvailable()){
            return false;
        }
        order.addItem(item, quantity);
        return true;
    }

    //Remove item completely
    public boolean removeItem(int tableNum, String itemName){
        Order order = getOrder(tableNum);

        Table table = floor.getTable(tableNum);
        if(order == null || table == null || table.isOrderSent() ||
                !containsItem(order, itemName)){
            return false;
        }
        order.removeItem(itemName);
        return true;
    }

    //Change Quantity of something in the order
    public boolean changeQuantity(int tableNum, String itemName, int newQuantity){
        Order order = getOrder(tableNum);

        Table table = floor.getTable(tableNum);
        if (order == null || table == null || table.isOrderSent() ||
                newQuantity < 1 || !containsItem(order, itemName)){
            return false;
        }
        order.changeQuantity(itemName, newQuantity);
        return true;
    }

    // KITCHEN SECTION
    // Wait time is an estimate: 5 minutes per item type + 2 per waiting ticket.
    // Priority controls preparation order in the MaxHeapPQ.
    private Ticket makeTicket(int tableNum, int priority){
        Table table = floor.getTable(tableNum);
        Order order = getOrder(tableNum);
        if (table == null || !table.getStatus().equals(Status.BUSY) ||
                table.isOrderSent() || order == null || order.isEmpty() ||
                priority < Ticket.LOW || priority > Ticket.URGENT) {
            return null;
        }
        int wait = order.size() * 5 + kitchen.size() * 2;
        Ticket ticket = order.createTicket(nextTicketNumber, tableNum, wait, priority);
        if (ticket != null) {
            nextTicketNumber++;
            table.setOrderSent(true);
        }
        return ticket;
    }

    // Default priority is Normal, or choose any priority from 1 to 4.
    public Ticket sendOrder(int tableNum){
        return sendOrder(tableNum, Ticket.NORMAL);
    }

    public Ticket sendOrder(int tableNum, int priority){
        Ticket ticket = makeTicket(tableNum, priority);
        if (ticket != null) {
            kitchen.sendTicket(ticket);
            ticketHistory.put(ticket.getTicketNumber(), ticket);
        }
        return ticket;
    }

    // Keep the old method name for compatibility with existing UI/tests.
    public Ticket rushOrder(int tableNum){
        return sendOrder(tableNum, Ticket.URGENT);
    }

    public Ticket undoLastTicket(){
        Ticket ticket = kitchen.undoNewestTicket();
        if (ticket != null) {
            Table table = floor.getTable(ticket.getTableNumber());
            if (table != null && table.getStatus().equals(Status.BUSY)) {
                table.setOrderSent(false);
            }
        }
        return ticket;
    }

    public Ticket getNextTicket(){
        return kitchen.getNextTicket();
    }

    // TICKET HISTORY: O(1) average lookup using the Hash Map from class.
    public Ticket getTicketById(int ticketId) {
        if (ticketId < 1) return null;
        return ticketHistory.get(ticketId);
    }

    public int getTicketHistorySize() {
        return ticketHistory.size();
    }

    // Listing the history is separate from finding one ticket by ID.
    // Ticket numbers are sequential, so we can display them in creation order.
    public String getTicketHistoryText() {
        if (ticketHistory.isEmpty()) return "No tickets in history yet.";
        StringBuilder text = new StringBuilder();
        for (int id = 1; id < nextTicketNumber; id++) {
            Ticket ticket = ticketHistory.get(id);
            if (ticket != null) {
                text.append("#").append(id)
                    .append(" | Table ").append(ticket.getTableNumber())
                    .append(" | ").append(ticket.getPriorityName())
                    .append(" | ").append(ticket.getStatus()).append("\n");
            }
        }
        return text.toString();
    }

    // Optional: see buckets/collisions in the IntelliJ console for class demos.
    public void displayTicketHashMap() {
        ticketHistory.display();
    }

    // CHECKOUT SECTION
    //adds order to earnings, frees the table, returns finished order
    public Order checkout(int tableNum){
        Table t = floor.getTable(tableNum);
        if (t == null){
            return null;
        }
        Order order = t.getOrder();
        if(order == null || order.isEmpty() || !t.isOrderSent() ||
                kitchen.hasPendingTicketForTable(tableNum)) {
            return null;
        }
        totalEarnings = totalEarnings + order.calculateTotal();
        t.free();
        return order;
    }

    //Getters for UI
    public Floor getFloor(){
        return floor;
    }

    public Kitchen getKitchen(){
        return kitchen;
    }

    public double getTotalEarnings(){
        return totalEarnings;
    }
}
