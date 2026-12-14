package Restaurant_Manager;

public class PriorityQueueIntegrationTest {
    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAIL: " + message);
        passed++;
    }

    public static void main(String[] args) {
        testProfessorHeap();
        testArbitraryRemove();
        testHeapStress();
        testRestaurantPriority();
        testUndoAndCheckout();
        testEmptyAndDefault();
        System.out.println("ALL " + passed + " CHECKS PASSED");
    }

    private static void testProfessorHeap() {
        MaxHeapPQ<Integer> pq = new MaxHeapPQ<>();
        check(pq.isEmpty(), "heap starts empty");
        int[] values = {40, 10, 50, 20, 30};
        for (int x : values) pq.insert(x);
        check(pq.size() == 5, "insert five values");
        check(pq.peekMax() == 50, "max at root");
        check(pq.getByPriority(0) == 50, "sorted display max first");
        check(pq.getByPriority(4) == 10, "sorted display min last");
        check(pq.size() == 5, "display did not drain heap");
        check(pq.removeMax() == 50, "removeMax 50");
        check(pq.removeMax() == 40, "removeMax 40");
        pq.insert(60);
        check(pq.peekMax() == 60, "sift up places 60 at root");
        check(pq.removeMax() == 60, "remove 60");
        check(pq.removeMax() == 30, "remove 30");
        check(pq.removeMax() == 20, "remove 20");
        check(pq.removeMax() == 10, "remove 10");
        check(pq.isEmpty(), "heap drained");
        check(pq.getByPriority(0) == null, "empty display safe");
        boolean thrown = false;
        try { pq.removeMax(); } catch (IllegalStateException e) { thrown = true; }
        check(thrown, "remove on empty heap throws as in slides");
    }

    private static void testArbitraryRemove() {
        MaxHeapPQ<Integer> pq = new MaxHeapPQ<>();
        int[] values = {4,10,3,5,8,2,1,6,7,9};
        for(int value : values) pq.insert(value);
        check(pq.remove(pq.get(0)), "delete heap root");
        check(pq.peekMax() == 9, "heap restored after removing root");
        check(pq.remove(Integer.valueOf(1)), "remove value in heap (same boxed 1)");
        check(!pq.remove(Integer.valueOf(30)), "cannot remove missing value");
        int previous = 100;
        while (!pq.isEmpty()) {
            int next = pq.removeMax();
            check(next <= previous, "heap order after delete");
            previous = next;
        }
    }

    private static void testHeapStress() {
        MaxHeapPQ<Integer> pq = new MaxHeapPQ<>();
        java.util.Random random = new java.util.Random(1234);
        // Compare top against a simple array baseline; tests many heap shapes.
        int[] pool = new int[500];
        for(int i = 0; i < pool.length; i++) {
            pool[i] = 1000 + i;
            pq.insert(pool[i]);
        }
        for(int i = 0; i < 250; i++) {
            int index = random.nextInt(pq.size());
            Integer value = pq.get(index);
            check(pq.remove(value), "remove random heap item");
        }
        int prev = Integer.MAX_VALUE;
        while(!pq.isEmpty()) {
            int n = pq.removeMax();
            check(n < prev, "heap restored after many random removals");
            prev=n;
        }
    }

    private static void testRestaurantPriority() {
        Restaurant restaurant = new Restaurant();
        Table a = restaurant.seatGroup(2); // table 1
        Table b = restaurant.seatGroup(3); // table 4
        Table c = restaurant.seatGroup(2); // table 2
        Table d = restaurant.seatGroup(5); // table 5
        Table e = restaurant.seatGroup(3); // table 6
        check(a.getNum()==1 && b.getNum()==4 && c.getNum()==2 && d.getNum()==5 && e.getNum()==6, "seat groups");
        for(Table t:new Table[]{a,b,c,d,e}) check(restaurant.addItem(t.getNum(),1,1), "add pizza");
        Ticket low = restaurant.sendOrder(a.getNum(),Ticket.LOW);
        Ticket high = restaurant.sendOrder(b.getNum(),Ticket.HIGH);
        Ticket urgent = restaurant.sendOrder(c.getNum(),Ticket.URGENT);
        Ticket normal = restaurant.sendOrder(d.getNum(),Ticket.NORMAL);
        Ticket secondHigh = restaurant.sendOrder(e.getNum(),Ticket.HIGH);
        check(low.getPriority()==Ticket.LOW && high.getPriorityName().equals("High"), "priority saved on ticket");
        check(restaurant.getKitchen().size()==5, "all 5 tickets in heap");
        int[] expected={urgent.getTicketNumber(),high.getTicketNumber(),secondHigh.getTicketNumber(),normal.getTicketNumber(),low.getTicketNumber()};
        for(int i=0;i<expected.length;i++) {
            check(restaurant.getKitchen().getTicket(i).getTicketNumber()==expected[i], "priority UI order "+i);
        }
        check(restaurant.getKitchen().size()==5,"display leaves heap untouched");
        check(restaurant.sendOrder(a.getNum(),Ticket.URGENT)==null,"no duplicate ticket");
        check(!restaurant.addItem(a.getNum(),2,1),"cannot edit after send");
        check(!restaurant.changeQuantity(a.getNum(),"Pizza",9),"cannot change quantity after send");
        check(!restaurant.removeItem(a.getNum(),"Pizza"),"cannot remove after send");
        check(restaurant.checkout(a.getNum())==null,"no checkout while kitchen ticket pending");
        check(!restaurant.freeTable(a.getNum()),"cannot leave without paying ordered food");
        for(int id:expected) check(restaurant.getNextTicket().getTicketNumber()==id,"cook priority order "+id);
        check(restaurant.getNextTicket()==null,"empty kitchen returns null");
        check(restaurant.checkout(a.getNum())!=null,"checkout after cooked");
        check(a.getStatus().equals(Status.DIRTY),"table dirty after checkout");
        check(restaurant.cleanTable(a.getNum()),"table can be cleaned");
        check(a.getStatus().equals(Status.EMPTY),"table empty after cleaning");
    }

    private static void testUndoAndCheckout() {
        Restaurant r = new Restaurant();
        Table first = r.seatGroup(2);
        Table second = r.seatGroup(2);
        check(r.addItem(first.getNum(),1,1),"first order");
        check(r.addItem(second.getNum(),2,1),"second order");
        Ticket high = r.sendOrder(first.getNum(),Ticket.HIGH);
        Ticket low = r.sendOrder(second.getNum(),Ticket.LOW);
        check(r.getKitchen().getTicket(0)==high,"higher priority at root");
        check(r.undoLastTicket()==low,"undo most recent, NOT highest priority");
        check(r.getKitchen().size()==1,"undo removes only one");
        check(!first.isOrderSent()==false,"earlier ticket still sent");
        check(!second.isOrderSent(),"undo unlocks second table");
        check(r.addItem(second.getNum(),6,1),"second order editable after undo");
        Ticket urgent = r.sendOrder(second.getNum(),Ticket.URGENT);
        check(urgent.getTicketNumber()>low.getTicketNumber(),"ticket IDs increase");
        check(r.getNextTicket()==urgent,"urgent goes first");
        check(r.checkout(second.getNum())!=null,"checkout completed urgent ticket");
        check(r.getNextTicket()==high,"remaining high cooked");
        check(r.checkout(first.getNum())!=null,"checkout high ticket");
        check(Math.abs(r.getTotalEarnings()-(15.99+10.99+3.99))<0.000001,"earnings not duplicated");
        check(r.checkout(first.getNum())==null,"no double charge");
    }

    private static void testEmptyAndDefault() {
        Restaurant r = new Restaurant();
        Table t=r.seatGroup(2);
        check(r.checkout(t.getNum())==null,"no checkout with empty order");
        check(r.sendOrder(t.getNum())==null,"no send with empty order");
        check(r.addItem(t.getNum(),1,1),"add product for default");
        check(r.sendOrder(t.getNum(),0)==null,"reject invalid priority 0");
        check(r.sendOrder(t.getNum(),5)==null,"reject invalid priority 5");
        Ticket normal = r.sendOrder(t.getNum());
        check(normal.getPriority()==Ticket.NORMAL,"default send normal");
        check(r.getNextTicket()==normal,"default ticket can cook");
        check(r.undoLastTicket()==null,"cannot undo a cooked ticket");
        check(r.checkout(t.getNum())!=null,"completed order can checkout");
        check(r.getTotalEarnings()>0,"revenue updated");
    }
}
