package Restaurant_Manager;

public class Ticket implements Comparable<Ticket> {
    // Larger number = more urgent = higher priority in our MAX heap.
    public static final int LOW = 1;
    public static final int NORMAL = 2;
    public static final int HIGH = 3;
    public static final int URGENT = 4;

    private int ticketNumber;
    private int tableNumber;
    private String[] itemNames;
    private int[] quantities;
    private int estimatedWaitMinutes;
    private int priority;

    // The same ticket object is shared by the heap and the Hash Map.
    public static final String PENDING = "Pending";
    public static final String COMPLETED = "Completed";
    public static final String CANCELED = "Canceled";
    private String status;

    public Ticket(int ticketNumber, int tableNumber,
                  Order order, int estimatedWaitMinutes) {
        this(ticketNumber, tableNumber, order, estimatedWaitMinutes, NORMAL);
    }

    public Ticket(int ticketNumber, int tableNumber,
                  Order order, int estimatedWaitMinutes, int priority) {
        if (priority < LOW || priority > URGENT) {
            throw new IllegalArgumentException("Invalid ticket priority");
        }
        this.ticketNumber = ticketNumber;
        this.tableNumber = tableNumber;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
        this.priority = priority;
        this.status = PENDING;

        itemNames = new String[order.size()];
        quantities = new int[order.size()];
        for (int i = 0; i < order.size(); i++) {
            OrderItem current = order.getOrderItem(i);
            itemNames[i] = current.getItem().getName();
            quantities[i] = current.getQuantity();
        }
    }

    public int getTicketNumber() { return ticketNumber; }
    public int getTableNumber() { return tableNumber; }
    public int getEstimatedWaitMinutes() { return estimatedWaitMinutes; }
    public int getPriority() { return priority; }
    public String getStatus() { return status; }

    public void markCompleted() { status = COMPLETED; }
    public void markCanceled() { status = CANCELED; }
    public int getItemCount() { return itemNames.length; }

    public String getPriorityName() {
        if (priority == URGENT) return "Urgent";
        if (priority == HIGH) return "High";
        if (priority == NORMAL) return "Normal";
        return "Low";
    }

    public String getItemName(int index) {
        if (index < 0 || index >= itemNames.length) return null;
        return itemNames[index];
    }

    public int getItemQuantity(int index) {
        if (index < 0 || index >= quantities.length) return 0;
        return quantities[index];
    }

    // Max heap: higher priority wins. If tied, older ticket wins.
    @Override
    public int compareTo(Ticket other) {
        if (priority > other.priority) return 1;
        if (priority < other.priority) return -1;
        if (ticketNumber < other.ticketNumber) return 1;
        if (ticketNumber > other.ticketNumber) return -1;
        return 0;
    }

    // Makes MapEntry.toString() useful in the professor's display() demo.
    @Override
    public String toString() {
        return "Ticket #" + ticketNumber + " (Table " + tableNumber + ", "
                + getPriorityName() + ", " + status + ")";
    }

    public void printTicket() {
        System.out.println("----- KITCHEN TICKET #" + ticketNumber + " -----");
        System.out.println("Table: " + tableNumber);
        System.out.println("Priority: " + getPriorityName());
        System.out.println("Status: " + status);
        for (int i = 0; i < itemNames.length; i++) {
            System.out.println(quantities[i] + " x " + itemNames[i]);
        }
        System.out.println("Estimated wait: " + estimatedWaitMinutes + " minutes");
        System.out.println("------------------------------");
    }
}
