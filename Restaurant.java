package Restaurant_Manager;

public class Restaurant {
    private MenuItems[] menu;
    private Floor floor;
    private double totalEarnings;
    private Kitchen kitchen;
    private int nextTicketNumber;
    //key = ticket num, value = the ticket object and status
    private MapInterface<Integer, Ticket> ticketHistory;
    //additions
    private ReceiptTree receipts; //bst
    private MapInterface<String, CountEntry> sales; //dish name -> sold count
    private LinkedDeque<Receipt> recentReceipts; //iused as stack
    private WaitingList waitingList; //queue of parties
    private int nextReceiptNumber;
    private FloorGraph floorGraph;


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
        //additions
        receipts = new ReceiptTree();
        sales = new ArrayListChainingMap<>();
        recentReceipts = new LinkedDeque<Receipt>();
        waitingList = new WaitingList();
        nextReceiptNumber = 1;
        floorGraph = new FloorGraph();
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
        if (t == null || !t.getStatus().equals(Status.BUSY) || t.getOrder() == null || !t.getOrder().isEmpty() || kitchen.hasPendingTicketForTable(tableNum)){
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
        Table table = floor.getTable(tableNum);
        MenuItems item = getMenuItems(menuNum);

        if (order == null || table == null|| table.isOrderSent() || item == null || quantity < 1){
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

        if(order == null || table == null || table.isOrderSent() || !containsItem(order, itemName)){
            return false;
        }
        order.removeItem(itemName);
        return true;
    }

    //Change Quantity of something in the order
    public boolean changeQuantity(int tableNum, String itemName, int newQuantity){
        Order order = getOrder(tableNum);
        Table table = floor.getTable(tableNum);

        if (order == null || table == null || table.isOrderSent() || newQuantity < 1 || !containsItem(order, itemName)){
            return false;
        }
        order.changeQuantity(itemName, newQuantity);
        return true;
    }

    //KITCHEN SECTION

    //wait time is 5 minutes per item type and 2 per ticket waiting
    private Ticket makeTicket(int tableNum, int priority){
        Table table = floor.getTable(tableNum);
        Order order = getOrder(tableNum);
        if (table == null || !table.getStatus().equals(Status.BUSY) || table.isOrderSent() || order == null || order.isEmpty() || priority < Ticket.LOW || priority > Ticket.URGENT){
            return null;
        }
        int wait = order.size() * 5 + kitchen.size() * 2; //wait and size
        Ticket ticket = order.createTicket(nextTicketNumber, tableNum, wait, priority);
        if (ticket!= null){
            nextTicketNumber++;
            table.setOrderSent(true);
        }
        return ticket;
    }

    //Normal order
    public Ticket sendOrder(int tableNum){
        return sendOrder(tableNum, Ticket.NORMAL);
    }

    public Ticket sendOrder(int tableNum, int priority){
        Ticket ticket = makeTicket(tableNum, priority);
        if(ticket != null){
            kitchen.sendTicket(ticket);
            ticketHistory.put(ticket.getTicketNumber(), ticket);
        }
        return ticket;
    }

    //rush order
    public Ticket rushOrder(int tableNum){
        return sendOrder(tableNum, Ticket.URGENT);
    }

    //remove newest ticket
    public Ticket undoLastTicket(){
        Ticket ticket = kitchen.undoNewestTicket();
        if(ticket != null){
            Table table = floor.getTable(ticket.getTableNumber());
            if(table != null && table.getStatus().equals(Status.BUSY)){
                table.setOrderSent(false);
            }
        }
        return ticket;
    }

    // cook takes ticket
    public Ticket getNextTicket(){
        return kitchen.getNextTicket();
    }

    //TICKET HISTORY SECTION
    public Ticket getTicketById(int ticketID){
        if(ticketID < 1){
            return null;
        }
        return ticketHistory.get(ticketID);
    }

    public int getTicketHistorySize(){
        return ticketHistory.size();
    }

    public String getTicketHistoryText(){
        if(ticketHistory.isEmpty()){
            return "No tickets in history yet.";
        }
        StringBuilder text = new StringBuilder();
        for( int id = 1; id < nextTicketNumber; id++){
            Ticket ticket = ticketHistory.get(id);
            if(ticket != null){
                text.append(String.format("#%s | Table %s | %s | %s%n", id, ticket.getTableNumber(), ticket.getPriorityName(), ticket.getStatus()));
            }
        }
        return text.toString();
    }

    // CHECKOUT SECTION
    //adds order to earnings, frees the table, returns finished order
    public Order checkout(int tableNum){
        Table t = floor.getTable(tableNum);
        if (t == null){
            return null;
        }
        Order order = t.getOrder();
        if(order == null || order.isEmpty() || !t.isOrderSent() || kitchen.hasPendingTicketForTable(tableNum)){
            return null;
        }
        totalEarnings = totalEarnings + order.calculateTotal();
        recordSale(order, tableNum);
        t.free();
        return order;
    }

    //RECORDING SALES FOR RECORDS
    private void recordSale(Order order, int tableNum){
        Receipt r = new Receipt(nextReceiptNumber, tableNum, order);
        nextReceiptNumber++;
        receipts.insert(r);
        recentReceipts.addFront(r);
        for(int i = 0; i < order.size(); i++){
            OrderItem line = order.getOrderItem(i);
            String name = line.getItem().getName();
            CountEntry entry = sales.get(name);
            if(entry == null){
                entry = new CountEntry(name);
                sales.put(name, entry);
            }
            entry.add(line.getQuantity(), line.getSubtotal());
        }
    }

    //Top int n dishes by quantity sold (biggest 1st). uses MacHeapPQ
    public HeapItem[] getBestSellers(int n){
        MaxHeapPQ<HeapItem> heap = new MaxHeapPQ<>();
        for(int i = 0; i < menu.length; i++){
            CountEntry entry = sales.get(menu[i].getName());
            if(entry != null){
                heap.insert(new HeapItem(entry.getName(), entry.getCount()));
            }
        }
        if (n > heap.size()){
            n = heap.size();
        }
        HeapItem[] top = new HeapItem[n];
        for(int i = 0; i < n; i++){
            top[i] = heap.removeMax();
        }
        return top;
    }

    //Seat a party or put them on the list
    public Table seatOrWait(String name, int size, boolean vip){
        Table t = seatGroup(size);
        if(t == null){
            waitingList.add(new Party(name, size, vip));
        }
        return t;
    }

    //seat the first waiting party that fits
    public Party seatFromWaitingList(){
        return waitingList.seatNextFit(this);
    }

    //last receipt w/o removing
    public Receipt getLastReceipt(){
        return recentReceipts.get(0);
    }

    public ReceiptTree getReceipts(){
        return receipts;
    }
    public MapInterface<String, CountEntry> getSales(){
        return sales;
    }
    public WaitingList getWaitingList(){
        return waitingList;
    }
    public LinkedDeque<Receipt> getRecentReceipts(){
        return recentReceipts;
    }

    public Party removeWaitingParty(int index){
        return waitingList.removeParty(index);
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

    public int[] getServerRoute(int tableNum){
        return floorGraph.shortestPath(FloorGraph.kitchen, floorGraph.tableNode(tableNum));
    }

    public FloorGraph getFloorGraph(){
        return floorGraph;
    }
}
