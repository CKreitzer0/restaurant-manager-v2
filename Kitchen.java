package Restaurant_Manager;

public class Kitchen {
    // Replaces the old LinkedDeque<Ticket> with the professor's max-heap PQ.
    private MaxHeapPQ<Ticket> pendingTickets;

    public Kitchen() {
        pendingTickets = new MaxHeapPQ<>();
    }

    public void sendTicket(Ticket ticket) {
        if (ticket == null) {
            System.out.println("Cannot add a null ticket.");
            return;
        }
        pendingTickets.insert(ticket);
    }

    public Ticket getNextTicket() {
        if (pendingTickets.isEmpty()) {
            System.out.println("No pending tickets.");
            return null;
        }
        Ticket ticket = pendingTickets.removeMax();
        ticket.markCompleted();
        return ticket;
    }

    // The most recently created PENDING ticket, even if it is not most urgent.
    public Ticket undoNewestTicket() {
        Ticket newest = null;
        for (int i = 0; i < pendingTickets.size(); i++) {
            Ticket ticket = pendingTickets.get(i);
            if (newest == null || ticket.getTicketNumber() > newest.getTicketNumber()) {
                newest = ticket;
            }
        }
        if (newest == null) {
            System.out.println("No tickets to undo.");
            return null;
        }
        pendingTickets.remove(newest);
        newest.markCanceled();
        return newest;
    }

    public boolean hasPendingTicketForTable(int tableNum) {
        for (int i = 0; i < pendingTickets.size(); i++) {
            if (pendingTickets.get(i).getTableNumber() == tableNum) {
                return true;
            }
        }
        return false;
    }

    public void printPendingTickets() {
        System.out.println("===== PENDING KITCHEN TICKETS =====");
        if (pendingTickets.isEmpty()) {
            System.out.println("No pending tickets.");
            return;
        }
        for (int i = 0; i < pendingTickets.size(); i++) {
            getTicket(i).printTicket();
        }
    }

    // Sorted for screen display; actual heap remains in heap order.
    public Ticket getTicket(int index) {
        return pendingTickets.getByPriority(index);
    }

    public int size() { return pendingTickets.size(); }
    public boolean isEmpty() { return pendingTickets.isEmpty(); }
}
