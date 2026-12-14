package Restaurant_Manager;

public class HashMapIntegrationTest {
    private static int checks = 0;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }

    private static void checkProfessorMap() {
        MapInterface<Integer, String> map = new ArrayListChainingMap<>();
        check(map.isEmpty(), "Map empty on construction");
        check(!map.isFull(), "Chaining map not full");
        check(map.get(1) == null, "Unknown key");
        check(!map.contains(1), "Unknown key not contained");

        check(map.put(1, "one") == null, "Insert first");
        check(map.put(11, "eleven") == null, "Collision with key 1");
        check(map.put(21, "twenty-one") == null, "Third collision");
        check(map.size() == 3, "Three records in same bucket");
        check("one".equals(map.get(1)), "Collision first search");
        check("eleven".equals(map.get(11)), "Collision middle search");
        check("twenty-one".equals(map.get(21)), "Collision last search");
        check("eleven".equals(map.put(11, "updated")), "Put returns old value");
        check("updated".equals(map.get(11)), "Put updates value");
        check(map.size() == 3, "Update does not increment size");
        check("one".equals(map.remove(1)), "Remove first colliding key");
        check(map.get(1) == null, "Removed key gone");
        check("updated".equals(map.get(11)), "Other collision preserved");
        check("twenty-one".equals(map.get(21)), "Remaining collision preserved");
        check(map.remove(777) == null, "Missing remove returns null");
        check(map.size() == 2, "Size after remove");
        check(map.contains(21), "contains works");

        // 120 entries force several rehash() calls; keys collide initially.
        for (int i = 0; i < 120; i++) {
            check(map.put(1000 + i, "item" + i) == null, "Unique insert " + i);
        }
        check(map.size() == 122, "Size after rehash");
        for (int i = 0; i < 120; i++) {
            check(("item" + i).equals(map.get(1000 + i)), "Lookup after rehash " + i);
            check(map.contains(1000+i), "Contains after rehash " + i);
        }
        check("updated".equals(map.get(11)), "Old collision retained after rehash");
        for (int i = 0; i < 120; i++) {
            check(("item" + i).equals(map.remove(1000 + i)), "Remove after rehash " + i);
        }
        check(map.size() == 2, "Correct remaining size");
        check("updated".equals(map.remove(11)), "Remove colliding 11");
        check("twenty-one".equals(map.remove(21)), "Remove colliding 21");
        check(map.isEmpty(), "All removed");
        check(map.size() == 0, "Size returns zero");

        // Same generic implementation also supports keys and values from slides.
        MapInterface<String, Integer> students = new ArrayListChainingMap<>();
        students.put("Trevor", 25);
        students.put("Collin", 22);
        check(students.get("Collin") == 22, "String keys as in class example");
        check(students.get("Zach") == null, "Missing name example");
    }

    private static void checkRestaurantHistory() {
        Restaurant r = new Restaurant();
        check(r.getTicketHistorySize() == 0, "Empty history");
        check(r.getTicketById(1) == null, "Unknown ID not found");
        check(r.getTicketById(0) == null, "Invalid ID not found");
        check(r.getTicketHistoryText().contains("No tickets"), "Empty history UI text");

        Table first = r.seatGroup(2);
        Table second = r.seatGroup(2);
        check(r.addItem(first.getNum(), 1, 2), "First items added");
        check(r.addItem(second.getNum(), 2, 1), "Second items added");
        Ticket low = r.sendOrder(first.getNum(), Ticket.LOW);
        Ticket high = r.sendOrder(second.getNum(), Ticket.HIGH);
        check(low != null && high != null, "Both tickets created");
        check(r.getTicketById(low.getTicketNumber()) == low, "HashMap returns same Ticket object");
        check(r.getTicketById(high.getTicketNumber()) == high, "Find second ticket");
        check(r.getTicketHistorySize() == 2, "Two tickets retained");
        check(low.getStatus().equals(Ticket.PENDING), "Low pending status");
        check(high.getStatus().equals(Ticket.PENDING), "High pending status");
        check(r.getNextTicket() == high, "Heap cooks high first");
        check(high.getStatus().equals(Ticket.COMPLETED), "Cooking updates status");
        check(r.getTicketById(high.getTicketNumber()).getStatus().equals(Ticket.COMPLETED), "Hash lookup updated status");
        check(r.getTicketById(low.getTicketNumber()).getStatus().equals(Ticket.PENDING), "Low still pending");
        check(r.checkout(second.getNum()) != null, "Checkout after high completed");
        check(r.getTicketById(high.getTicketNumber()) == high, "Lookup after checkout/clearing table");

        check(r.undoLastTicket() == low, "Undo low ticket");
        check(low.getStatus().equals(Ticket.CANCELED), "Undo changes status");
        check(r.getTicketById(low.getTicketNumber()).getStatus().equals(Ticket.CANCELED), "Canceled ticket still in HashMap");
        check(!first.isOrderSent(), "Undo unlocks table");
        check(r.addItem(first.getNum(), 6, 1), "Edit order after undo");
        Ticket urgent = r.sendOrder(first.getNum(), Ticket.URGENT);
        check(urgent.getTicketNumber() > low.getTicketNumber(), "Resend creates NEW ID");
        check(r.getTicketHistorySize() == 3, "Canceled ID retained plus new one");
        check(r.getTicketById(urgent.getTicketNumber()) == urgent, "Urgent found");
        check(r.getNextTicket() == urgent, "Urgent cooks");
        check(urgent.getStatus().equals(Ticket.COMPLETED), "Urgent completed");
        check(r.checkout(first.getNum()) != null, "First table checkout");
        check(r.getTicketById(low.getTicketNumber()) == low, "Old canceled ticket remains");
        check(r.getTicketById(high.getTicketNumber()) == high, "Old completed ticket remains");
        check(r.getTicketById(urgent.getTicketNumber()) == urgent, "New completed ticket remains");
        String history = r.getTicketHistoryText();
        check(history.contains("Canceled"), "History displays cancellations");
        check(history.contains("Completed"), "History displays completed tickets");
        check(history.contains("#1") && history.contains("#2") && history.contains("#3"), "History contains 3 ticket IDs");
    }

    private static void checkTicketHistoryRehash() {
        Restaurant r = new Restaurant();
        // Reuse the same table 50 times, requiring map resize multiple times.
        for (int i = 1; i <= 50; i++) {
            Table t = r.seatGroup(1);
            check(t != null, "Table seated iteration " + i);
            check(r.addItem(t.getNum(), 1, 1), "Order created iteration " + i);
            Ticket ticket = r.sendOrder(t.getNum(), Ticket.NORMAL);
            check(ticket != null && ticket.getTicketNumber() == i, "Sequential ticket ID " + i);
            check(r.getTicketById(i) == ticket, "Immediate lookup " + i);
            check(r.getNextTicket() == ticket, "Cook from heap " + i);
            check(r.checkout(t.getNum()) != null, "Checkout " + i);
            check(r.cleanTable(t.getNum()), "Clean " + i);
        }
        check(r.getTicketHistorySize() == 50, "50 preserved in history");
        for (int id = 1; id <= 50; id++) {
            Ticket t = r.getTicketById(id);
            check(t != null && t.getTicketNumber() == id, "Historic lookup after many rehashes " + id);
            check(t.getStatus().equals(Ticket.COMPLETED), "Historic status remains completed " + id);
        }
    }

    public static void main(String[] args) {
        checkProfessorMap();
        checkRestaurantHistory();
        checkTicketHistoryRehash();
        System.out.println("ALL " + checks + " HASH MAP CHECKS PASSED");
    }
}
