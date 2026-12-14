package Restaurant_Manager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Restaurant Manager V2 — professional Swing dashboard.
 * All application data and data structures stay in the existing V2 classes.
 * This class handles visual presentation and calls the public Restaurant API.
 * No external dependencies or image files are required.
 */
public class RestaurantUI extends JFrame {

    // ---- Visual theme ---------------------------------------------------
    private static final Color NAVY = new Color(0x101827);
    private static final Color NAVY_2 = new Color(0x19243A);
    private static final Color CANVAS = new Color(0xF4F6FB);
    private static final Color WHITE = Color.WHITE;
    private static final Color INK = new Color(0x202C3F);
    private static final Color MUTED = new Color(0x718096);
    private static final Color BORDER = new Color(0xE4EAF2);
    private static final Color PRIMARY = new Color(0x5565DF);
    private static final Color PURPLE = new Color(0x6B55C8);
    private static final Color GREEN = new Color(0x1A9A78);
    private static final Color RED = new Color(0xDC5665);
    private static final Color AMBER = new Color(0xD58A27);
    private static final Color SKY = new Color(0x3583C9);
    private static final Font TEXT = font(Font.PLAIN, 14);
    private static final Font LABEL = font(Font.BOLD, 13);
    private static final Font HEADING = font(Font.BOLD, 21);

    private final Restaurant restaurant = new Restaurant();
    private final CardLayout pagesLayout = new CardLayout();
    private final JPanel pages = new JPanel(pagesLayout);
    private final ModernButton[] navButtons = new ModernButton[6];
    private final String[] titles = {"Overview", "Kitchen queue", "Ticket history", "Waiting list", "Sales & receipts", "Floor routes"};
    private final String[] subtitles = {
            "Tables, guests, and orders — all in one place",
            "Binary Max Heap · urgent orders are always first",
            "Hash Map · find any ticket using its number",
            "Linked Deques · VIP and regular seating queues",
            "Receipt BST · sales Hash Map · top sellers Heap",
            "Weighted Graph · shortest walking route from kitchen"
    };
    private final JLabel headingLabel = new JLabel();
    private final JLabel subtitleLabel = new JLabel();
    private final JLabel revenueLabel = new JLabel();
    private final JLabel noticeLabel = new JLabel("Welcome to Restaurant Manager V2");

    private JLabel statRevenue, statBusy, statPending, statWaiting;
    private JLabel orderTitle, orderState, orderTotal, kitchenCount, kitchenNext, kitchenNextInfo;
    private JLabel waitVip, waitRegular, waitingMessage;
    private JLabel reportReceipts, reportAverage, reportBiggest, reportHeight;
    private JLabel routeText, routeDistance;
    private final TableTile[] tableTiles = new TableTile[6];
    private final ModernButton[] menuButtons = new ModernButton[6];
    private ModernButton plusQty, minusQty, removeLine, sendButton, checkoutButton, leaveButton, cleanButton;
    private ModernButton cookNextButton, undoNewestButton;
    private final DefaultListModel<OrderItem> orderModel = new DefaultListModel<>();
    private final JList<OrderItem> orderList = new JList<>(orderModel);
    private final DefaultListModel<Ticket> kitchenModel = new DefaultListModel<>();
    private final JList<Ticket> kitchenList = new JList<>(kitchenModel);
    private final DefaultListModel<Party> waitModel = new DefaultListModel<>();
    private final JList<Party> waitList = new JList<>(waitModel);
    private final DefaultTableModel historyModel = noEditTable("Ticket", "Table", "Priority", "Status", "Wait");
    private final DefaultTableModel receiptsModel = noEditTable("Receipt", "Table", "Total");
    private final JTable historyTable = makeTable(historyModel);
    private final JTable receiptsTable = makeTable(receiptsModel);
    private JTextField guestNameField, searchTicketField, rangeLowField, rangeHighField;
    private JSpinner guestSizeSpinner;
    private JCheckBox guestVipCheck;
    private JComboBox<String> prioritySelector, routeTarget;
    private JTextArea ticketDetails;
    private JPanel sellerRows;
    private GraphCanvas graphCanvas;
    private int[] currentRoute;
    private int selectedTable = -1;
    private int activePage = 0;
    private Receipt[] displayedReceipts = new Receipt[0];

    public RestaurantUI() {
        super("Restaurant Manager V2 | Operations Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CANVAS);
        add(makeSidebar(), BorderLayout.WEST);
        add(makeWorkspace(), BorderLayout.CENTER);
        add(makeFooter(), BorderLayout.SOUTH);
        buildAllPages();
        currentRoute = restaurant.getServerRoute(1);
        showPage(0);
        refreshAll();
        setMinimumSize(new Dimension(1150, 750));
        setSize(1490, 920);
        setLocationRelativeTo(null);
    }

    private static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    private static DefaultTableModel noEditTable(String... headers) {
        return new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static JPanel transparent(LayoutManager manager) {
        JPanel p = new JPanel(manager);
        p.setOpaque(false);
        return p;
    }

    private static JLabel text(String value, int style, int size, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    private static RoundedCard card(LayoutManager layout) {
        RoundedCard c = new RoundedCard(layout);
        c.setBorder(new EmptyBorder(20, 22, 20, 22));
        return c;
    }

    private static JLabel section(String title) {
        return text(title, Font.BOLD, 17, INK);
    }

    private static JScrollPane scroll(Component component) {
        JScrollPane sp = new JScrollPane(component);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    private static ModernButton button(String label, Color fill, Color fg) {
        return new ModernButton(label, fill, fg);
    }

    private static JPanel verticalGap(int pixels) {
        JPanel gap = transparent(new BorderLayout());
        gap.setPreferredSize(new Dimension(1, pixels));
        return gap;
    }

    private static JComponent wrapBorder(JComponent element) {
        element.setBorder(new EmptyBorder(8, 8, 8, 8));
        return element;
    }

    private JPanel makeSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(227, 0));
        side.setBorder(new EmptyBorder(27, 16, 20, 16));

        JPanel brand = transparent(new BorderLayout());
        JLabel logo = text("  S  ", Font.BOLD, 23, WHITE);
        logo.setOpaque(true);
        logo.setBackground(PRIMARY);
        logo.setBorder(new EmptyBorder(10, 5, 10, 5));
        brand.add(logo, BorderLayout.WEST);
        JPanel name = transparent(new GridLayout(2, 1));
        JLabel first = text("   SERVE", Font.BOLD, 22, WHITE);
        JLabel second = text("   RESTAURANT OS", Font.BOLD, 10, new Color(0x97A7BD));
        name.add(first);
        name.add(second);
        brand.add(name, BorderLayout.CENTER);
        brand.setBorder(new EmptyBorder(0, 0, 40, 0));
        side.add(brand, BorderLayout.NORTH);

        JPanel nav = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 8, 0);
        String[] names = {"Overview", "Kitchen queue", "Ticket history", "Waiting list", "Sales & receipts", "Floor routes"};
        String[] icons = {"▦", "▰", "⌕", "♧", "▥", "⌁"};
        for (int i = 0; i < names.length; i++) {
            final int page = i;
            ModernButton navBtn = button(icons[i] + "   " + names[i], NAVY, new Color(0xB7C5D9));
            navBtn.setHorizontalAlignment(SwingConstants.LEFT);
            navBtn.setPreferredSize(new Dimension(190, 46));
            navBtn.addActionListener(e -> showPage(page));
            navButtons[i] = navBtn;
            c.gridy = i;
            nav.add(navBtn, c);
        }
        c.gridy = names.length;
        c.weighty = 1;
        nav.add(transparent(new BorderLayout()), c);
        side.add(nav, BorderLayout.CENTER);

        JPanel foot = transparent(new GridLayout(3, 1));
        foot.setBorder(new EmptyBorder(16, 8, 2, 0));
        foot.add(text("VERSION 2.0", Font.BOLD, 11, new Color(0xA3B6D0)));
        foot.add(text("CIS-221 · Java Swing", Font.PLAIN, 12, new Color(0x8A9AB1)));
        foot.add(text("In-memory demonstration", Font.PLAIN, 11, new Color(0x667A96)));
        side.add(foot, BorderLayout.SOUTH);
        return side;
    }

    private JPanel makeWorkspace() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(CANVAS);
        area.add(makeHeader(), BorderLayout.NORTH);
        pages.setOpaque(false);
        area.add(pages, BorderLayout.CENTER);
        return area;
    }

    private JPanel makeHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(WHITE);
        header.setBorder(new EmptyBorder(23, 32, 21, 32));
        JPanel left = transparent(new GridLayout(2, 1, 0, 3));
        headingLabel.setFont(font(Font.BOLD, 27));
        headingLabel.setForeground(INK);
        subtitleLabel.setFont(font(Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED);
        left.add(headingLabel);
        left.add(subtitleLabel);
        header.add(left, BorderLayout.WEST);

        JPanel right = transparent(new FlowLayout(FlowLayout.RIGHT, 18, 8));
        JLabel date = text(LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")), Font.PLAIN, 13, MUTED);
        JLabel live = text("●  LIVE SESSION", Font.BOLD, 11, GREEN);
        revenueLabel.setFont(font(Font.BOLD, 16));
        revenueLabel.setForeground(INK);
        right.add(date);
        right.add(live);
        right.add(revenueLabel);
        header.add(right, BorderLayout.EAST);
        header.add(new JSeparator(), BorderLayout.SOUTH);
        return header;
    }

    private JPanel makeFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(WHITE);
        footer.setBorder(new EmptyBorder(10, 26, 10, 26));
        noticeLabel.setFont(font(Font.PLAIN, 12));
        noticeLabel.setForeground(MUTED);
        footer.add(noticeLabel, BorderLayout.WEST);
        footer.add(text("Heap  ·  Hash Map  ·  BST  ·  Graph  ·  Deque", Font.PLAIN, 11, MUTED), BorderLayout.EAST);
        return footer;
    }

    private void say(String s) {
        noticeLabel.setForeground(GREEN);
        noticeLabel.setText("●  " + s);
    }
    private void error(String s) {
        noticeLabel.setForeground(RED);
        noticeLabel.setText("●  " + s);
        Toolkit.getDefaultToolkit().beep();
    }

    private void buildAllPages() {
        addPage(overviewPage(), "0");
        addPage(kitchenPage(), "1");
        addPage(historyPage(), "2");
        addPage(waitingPage(), "3");
        addPage(analyticsPage(), "4");
        addPage(routesPage(), "5");
    }

    private void addPage(JPanel content, String key) {
        content.setBorder(new EmptyBorder(22, 30, 25, 30));
        content.setOpaque(false);
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getViewport().setBackground(CANVAS);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        pages.add(sp, key);
    }

    private void showPage(int page) {
        activePage = page;
        pagesLayout.show(pages, "" + page);
        headingLabel.setText(titles[page]);
        subtitleLabel.setText(subtitles[page]);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setFill(i == page ? NAVY_2 : NAVY);
            navButtons[i].setForeground(i == page ? WHITE : new Color(0xB7C5D9));
        }
        refreshAll();
    }

    // ---- Overview ------------------------------------------------------
    private JPanel overviewPage() {
        JPanel page = transparent(new BorderLayout(0, 18));
        JPanel stats = transparent(new GridLayout(1, 4, 14, 0));
        statRevenue = metric(stats, "TOTAL REVENUE", "$0.00", GREEN);
        statBusy = metric(stats, "OCCUPIED TABLES", "0 / 6", PRIMARY);
        statPending = metric(stats, "KITCHEN TICKETS", "0", AMBER);
        statWaiting = metric(stats, "WAITING PARTIES", "0", PURPLE);
        page.add(stats, BorderLayout.NORTH);

        JPanel body = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridy = 0;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = .48;
        c.insets = new Insets(0, 0, 0, 14);
        body.add(floorOverviewCard(), c);
        c.gridx = 1;
        c.weightx = .52;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(orderOverviewCard(), c);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JLabel metric(JPanel parent, String title, String initial, Color accent) {
        RoundedCard c = card(new BorderLayout());
        c.setPreferredSize(new Dimension(175, 100));
        JLabel top = text(title, Font.BOLD, 11, MUTED);
        top.setBorder(new EmptyBorder(1, 0, 8, 0));
        JLabel number = text(initial, Font.BOLD, 27, INK);
        JLabel dot = text("●", Font.BOLD, 17, accent);
        c.add(top, BorderLayout.NORTH);
        c.add(number, BorderLayout.CENTER);
        c.add(dot, BorderLayout.EAST);
        parent.add(c);
        return number;
    }

    private JPanel floorOverviewCard() {
        RoundedCard panel = card(new BorderLayout(0, 16));
        JPanel top = transparent(new BorderLayout());
        top.add(section("Dining floor"), BorderLayout.WEST);
        top.add(text("Click a table to manage it", Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);
        JPanel floor = transparent(new GridLayout(2, 3, 12, 12));
        for (int i = 0; i < tableTiles.length; i++) {
            final int tableNum = i + 1;
            tableTiles[i] = new TableTile(tableNum);
            tableTiles[i].addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { selectedTable = tableNum; refreshAll(); }
            });
            floor.add(tableTiles[i]);
        }
        JPanel floorHolder = transparent(new BorderLayout());
        floor.setPreferredSize(new Dimension(550, 270));
        floorHolder.add(floor, BorderLayout.NORTH);
        panel.add(floorHolder, BorderLayout.CENTER);

        JPanel seating = transparent(new BorderLayout(0, 10));
        seating.add(text("SEAT GUESTS OR ADD TO WAITLIST", Font.BOLD, 11, MUTED), BorderLayout.NORTH);
        JPanel inputs = transparent(new GridLayout(1, 3, 10, 0));
        guestNameField = styledField("Guest name");
        guestSizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        guestSizeSpinner.setFont(TEXT);
        guestVipCheck = new JCheckBox("VIP");
        guestVipCheck.setOpaque(false);
        guestVipCheck.setFont(LABEL);
        inputs.add(guestNameField);
        inputs.add(guestSizeSpinner);
        inputs.add(guestVipCheck);
        seating.add(inputs, BorderLayout.CENTER);
        ModernButton seat = button("Seat / Add to waitlist", PRIMARY, WHITE);
        seat.addActionListener(e -> seatOrWait());
        seating.add(seat, BorderLayout.SOUTH);
        panel.add(seating, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel orderOverviewCard() {
        RoundedCard panel = card(new BorderLayout(0, 12));
        JPanel head = transparent(new BorderLayout(6, 0));
        orderTitle = section("Select a table");
        orderState = text("No table selected", Font.BOLD, 12, MUTED);
        head.add(orderTitle, BorderLayout.WEST);
        head.add(orderState, BorderLayout.EAST);
        panel.add(head, BorderLayout.NORTH);

        JPanel center = transparent(new BorderLayout(0, 12));
        JPanel menu = transparent(new GridLayout(2, 3, 8, 8));
        MenuItems[] dishes = restaurant.getMenu();
        for (int i = 0; i < dishes.length; i++) {
            final int menuNum = i + 1;
            ModernButton b = button("<html><center>" + dishes[i].getName() + "<br><b>" + money(dishes[i].getPrice()) + "</b></center></html>",
                    new Color(0xEFF2FB), INK);
            b.setPreferredSize(new Dimension(100, 56));
            b.addActionListener(e -> addMenuItem(menuNum));
            menuButtons[i] = b;
            menu.add(b);
        }
        center.add(menu, BorderLayout.NORTH);
        orderList.setCellRenderer(new OrderRenderer());
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.setFixedCellHeight(49);
        orderList.setVisibleRowCount(3);
        orderList.setBackground(WHITE);
        center.add(scroll(orderList), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = transparent(new BorderLayout(0, 10));
        JPanel qty = transparent(new GridLayout(1, 3, 8, 0));
        minusQty = button("−  One", new Color(0xEEF1FA), INK);
        plusQty = button("+  One", new Color(0xEEF1FA), INK);
        removeLine = button("Remove item", new Color(0xFDECEF), RED);
        minusQty.addActionListener(e -> adjustQuantity(-1));
        plusQty.addActionListener(e -> adjustQuantity(1));
        removeLine.addActionListener(e -> adjustQuantity(-999));
        qty.add(minusQty); qty.add(plusQty); qty.add(removeLine);
        bottom.add(qty, BorderLayout.NORTH);

        JPanel controls = transparent(new GridLayout(3, 1, 0, 9));
        JPanel totalRow = transparent(new BorderLayout());
        totalRow.add(text("Order total", Font.BOLD, 14, MUTED), BorderLayout.WEST);
        orderTotal = text("$0.00", Font.BOLD, 23, INK);
        totalRow.add(orderTotal, BorderLayout.EAST);
        controls.add(totalRow);
        JPanel sendRow = transparent(new BorderLayout(8, 0));
        prioritySelector = new JComboBox<>(new String[]{"Normal", "Low", "High", "Urgent"});
        prioritySelector.setFont(LABEL);
        prioritySelector.setPreferredSize(new Dimension(116, 43));
        sendButton = button("Send to kitchen", PRIMARY, WHITE);
        sendButton.addActionListener(e -> sendOrder());
        checkoutButton = button("Check out", GREEN, WHITE);
        checkoutButton.addActionListener(e -> checkout());
        sendRow.add(prioritySelector, BorderLayout.WEST);
        sendRow.add(sendButton, BorderLayout.CENTER);
        sendRow.add(checkoutButton, BorderLayout.EAST);
        controls.add(sendRow);
        JPanel last = transparent(new GridLayout(1, 2, 9, 0));
        leaveButton = button("Leave without order", new Color(0xEEF1F7), INK);
        cleanButton = button("Mark clean", new Color(0xE7F6EF), GREEN);
        leaveButton.addActionListener(e -> freeTable());
        cleanButton.addActionListener(e -> cleanTable());
        last.add(leaveButton); last.add(cleanButton);
        controls.add(last);
        bottom.add(controls, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private static String money(double amount) { return MenuItems.money(amount); }

    private static JTextField styledField(String hint) {
        JTextField field = new JTextField();
        field.setFont(TEXT);
        field.setToolTipText(hint);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1), new EmptyBorder(10, 11, 10, 11)));
        return field;
    }

    private Table chosenTable() {
        return selectedTable < 1 ? null : restaurant.getFloor().getTable(selectedTable);
    }
    private Order chosenOrder() {
        Table t = chosenTable();
        return t == null ? null : t.getOrder();
    }

    private void seatOrWait() {
        int size = (Integer) guestSizeSpinner.getValue();
        String name = guestNameField.getText().trim();
        if (name.isEmpty()) name = "Walk-in";
        boolean vip = guestVipCheck.isSelected();
        Table table = restaurant.seatOrWait(name, size, vip);
        if (table == null) say((vip ? "VIP " : "") + name + " added to waiting list (party of " + size + ").");
        else { selectedTable = table.getNum(); say(name + " seated at Table " + selectedTable + "."); }
        guestNameField.setText("");
        refreshAll();
    }

    private void addMenuItem(int menuNum) {
        if (chosenOrder() == null) { error("Select an occupied table first."); return; }
        MenuItems item = restaurant.getMenuItems(menuNum);
        for (int i = 0; i < chosenOrder().size(); i++) {
            OrderItem oi = chosenOrder().getOrderItem(i);
            if (oi.getItem().getName().equals(item.getName()) && oi.getQuantity() >= 99) {
                error("Maximum 99 units per item."); return;
            }
        }
        if (restaurant.addItem(selectedTable, menuNum, 1)) say("Added " + item.getName() + " to Table " + selectedTable + ".");
        else error("Cannot add items after sending the order.");
        refreshAll();
    }

    private void adjustQuantity(int delta) {
        Order order = chosenOrder();
        int idx = orderList.getSelectedIndex();
        if (order == null || idx < 0 || idx >= order.size()) { error("Select an item from the order first."); return; }
        OrderItem item = order.getOrderItem(idx);
        String name = item.getItem().getName();
        int newQty = item.getQuantity() + delta;
        boolean success;
        if (newQty < 1 || delta == -999) success = restaurant.removeItem(selectedTable, name);
        else if (newQty > 99) { error("Maximum 99 units per item."); return; }
        else success = restaurant.changeQuantity(selectedTable, name, newQty);
        if (success) say("Updated " + name + " for Table " + selectedTable + ".");
        else error("This order is locked after it is sent.");
        refreshAll();
    }

    private int chosenPriority() {
        String p = (String) prioritySelector.getSelectedItem();
        if ("Low".equals(p)) return Ticket.LOW;
        if ("High".equals(p)) return Ticket.HIGH;
        if ("Urgent".equals(p)) return Ticket.URGENT;
        return Ticket.NORMAL;
    }

    private void sendOrder() {
        if (selectedTable < 1) { error("Select an occupied table first."); return; }
        Ticket ticket = restaurant.sendOrder(selectedTable, chosenPriority());
        if (ticket == null) error("Add items before sending, or this order was already sent.");
        else say("Ticket #" + ticket.getTicketNumber() + " sent as " + ticket.getPriorityName().toUpperCase() + ".");
        refreshAll();
    }

    private void checkout() {
        if (selectedTable < 1) { error("Select a table first."); return; }
        int tableNum = selectedTable;
        Order order = restaurant.checkout(tableNum);
        if (order == null) {
            error("Cannot check out: send the order and finish its kitchen ticket first.");
            return;
        }
        Receipt receipt = restaurant.getLastReceipt();
        if (receipt != null) showReceiptDialog(receipt);
        say("Table " + tableNum + " checked out. Receipt saved to BST and sales recorded.");
        refreshAll();
    }

    private void freeTable() {
        if (selectedTable < 1 || !restaurant.freeTable(selectedTable)) {
            error("Only empty-order, occupied tables without pending tickets can leave.");
            return;
        }
        say("Table " + selectedTable + " is dirty. Clean it before seating new guests.");
        refreshAll();
    }

    private void cleanTable() {
        if (selectedTable < 1 || !restaurant.cleanTable(selectedTable)) {
            error("The selected table is not dirty."); return;
        }
        say("Table " + selectedTable + " is ready for the next guests.");
        refreshAll();
    }

    private void showReceiptDialog(Receipt r) {
        StringBuilder sb = new StringBuilder();
        sb.append("RESTAURANT MANAGER V2\n");
        sb.append("Receipt #").append(r.getNumber()).append("  ·  Table ").append(r.getTableNumber()).append("\n");
        sb.append("──────────────────────────────\n\n");
        Order order = r.getOrder();
        for (int i = 0; i < order.size(); i++) {
            OrderItem oi = order.getOrderItem(i);
            sb.append(String.format("%-22s %8s%n", oi.getQuantity() + " × " + oi.getItem().getName(), money(oi.getSubtotal())));
        }
        sb.append("\n──────────────────────────────\n");
        sb.append("TOTAL                         ").append(money(r.getTotal())).append("\n");
        JTextArea content = new JTextArea(sb.toString());
        content.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        content.setEditable(false);
        content.setBackground(new Color(0xFCFCFD));
        content.setBorder(new EmptyBorder(18, 18, 18, 18));
        JOptionPane.showMessageDialog(this, new JScrollPane(content),
                "Receipt #" + r.getNumber(), JOptionPane.PLAIN_MESSAGE);
    }

    // ---- Kitchen -------------------------------------------------------
    private JPanel kitchenPage() {
        JPanel page = transparent(new BorderLayout(0, 16));
        JPanel top = transparent(new GridLayout(1, 3, 16, 0));
        kitchenCount = metric(top, "PENDING IN HEAP", "0", PRIMARY);
        kitchenNext = metric(top, "NEXT TICKET", "—", GREEN);
        kitchenNextInfo = metric(top, "NEXT PRIORITY", "—", AMBER);
        page.add(top, BorderLayout.NORTH);

        JPanel body = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = .68; c.insets = new Insets(0, 0, 0, 15);
        RoundedCard queue = card(new BorderLayout(0, 14));
        JPanel title = transparent(new BorderLayout());
        title.add(section("Preparation order"), BorderLayout.WEST);
        title.add(text("Highest urgency first · oldest breaks ties", Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        queue.add(title, BorderLayout.NORTH);
        kitchenList.setCellRenderer(new KitchenRenderer());
        kitchenList.setFixedCellHeight(108);
        kitchenList.setVisibleRowCount(5);
        kitchenList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        kitchenList.setBackground(WHITE);
        queue.add(scroll(kitchenList), BorderLayout.CENTER);
        body.add(queue, c);

        c.gridx = 1; c.weightx = .32; c.insets = new Insets(0, 0, 0, 0);
        RoundedCard actions = card(new BorderLayout(0, 16));
        JPanel about = transparent(new GridLayout(0, 1, 0, 8));
        about.add(section("Kitchen controls"));
        about.add(text("One click processes the heap root.", Font.PLAIN, 12, MUTED));
        about.add(verticalGap(8));
        about.add(priorityLegend("URGENT", "Priority 4", RED));
        about.add(priorityLegend("HIGH", "Priority 3", AMBER));
        about.add(priorityLegend("NORMAL", "Priority 2", PRIMARY));
        about.add(priorityLegend("LOW", "Priority 1", GREEN));
        actions.add(about, BorderLayout.NORTH);
        JPanel buttons = transparent(new GridLayout(0, 1, 0, 10));
        cookNextButton = button("✓  Complete next ticket", GREEN, WHITE);
        undoNewestButton = button("↶  Undo most recent ticket", new Color(0xFBEDEF), RED);
        cookNextButton.setPreferredSize(new Dimension(210, 48));
        undoNewestButton.setPreferredSize(new Dimension(210, 45));
        cookNextButton.addActionListener(e -> cookNext());
        undoNewestButton.addActionListener(e -> undoNewest());
        buttons.add(cookNextButton);
        buttons.add(undoNewestButton);
        JLabel hint = text("<html><div style='width:220px'>Undo removes the <b>newest pending</b> ticket, even if it is not at the top of the heap. Completed and canceled tickets remain in Hash Map history.</div></html>", Font.PLAIN, 12, MUTED);
        buttons.add(hint);
        actions.add(buttons, BorderLayout.SOUTH);
        body.add(actions, c);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel priorityLegend(String title, String secondary, Color color) {
        JPanel row = transparent(new BorderLayout(8, 0));
        JLabel dot = text("●", Font.BOLD, 19, color);
        row.add(dot, BorderLayout.WEST);
        row.add(text(title, Font.BOLD, 13, INK), BorderLayout.CENTER);
        row.add(text(secondary, Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        return row;
    }

    private void cookNext() {
        Ticket ticket = restaurant.getNextTicket();
        if (ticket == null) error("There are no pending kitchen tickets.");
        else say("Completed ticket #" + ticket.getTicketNumber() + " · Table " + ticket.getTableNumber() +
                ". Status is also updated in Hash Map history.");
        refreshAll();
    }

    private void undoNewest() {
        Ticket ticket = restaurant.undoLastTicket();
        if (ticket == null) error("There is no pending ticket to undo.");
        else say("Canceled newest ticket #" + ticket.getTicketNumber() + ". You can edit and resend its table order.");
        refreshAll();
    }

    // ---- Ticket History / Hash Map -------------------------------------
    private JPanel historyPage() {
        JPanel page = transparent(new BorderLayout(0, 16));
        RoundedCard search = card(new BorderLayout(15, 0));
        JPanel info = transparent(new GridLayout(2, 1, 0, 5));
        info.add(section("Find a ticket by ID"));
        info.add(text("Average O(1) Hash Map lookup · ticket states are preserved", Font.PLAIN, 12, MUTED));
        search.add(info, BorderLayout.WEST);
        JPanel controls = transparent(new BorderLayout(9, 0));
        searchTicketField = styledField("Ticket number");
        searchTicketField.setPreferredSize(new Dimension(165, 43));
        searchTicketField.addActionListener(e -> findTicket());
        ModernButton find = button("Find ticket", PRIMARY, WHITE);
        find.setPreferredSize(new Dimension(135, 42));
        find.addActionListener(e -> findTicket());
        controls.add(searchTicketField, BorderLayout.CENTER);
        controls.add(find, BorderLayout.EAST);
        search.add(controls, BorderLayout.EAST);
        page.add(search, BorderLayout.NORTH);

        JPanel center = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.gridy = 0;
        c.gridx = 0; c.weightx = .65; c.insets = new Insets(0, 0, 0, 14);
        RoundedCard all = card(new BorderLayout(0, 12));
        JPanel title = transparent(new BorderLayout());
        title.add(section("All tickets"), BorderLayout.WEST);
        title.add(text("Includes completed and canceled", Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        all.add(title, BorderLayout.NORTH);
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = historyTable.getSelectedRow();
                if (row >= 0) {
                    int id = (Integer) historyModel.getValueAt(row, 0);
                    showTicketDetails(restaurant.getTicketById(id));
                }
            }
        });
        all.add(scroll(historyTable), BorderLayout.CENTER);
        center.add(all, c);

        c.gridx = 1; c.weightx = .35; c.insets = new Insets(0, 0, 0, 0);
        RoundedCard detail = card(new BorderLayout(0, 14));
        detail.add(section("Ticket details"), BorderLayout.NORTH);
        ticketDetails = new JTextArea("Search for a ticket or select a row to see all items.");
        ticketDetails.setBackground(WHITE);
        ticketDetails.setFont(font(Font.PLAIN, 14));
        ticketDetails.setLineWrap(true);
        ticketDetails.setWrapStyleWord(true);
        ticketDetails.setEditable(false);
        ticketDetails.setForeground(MUTED);
        detail.add(scroll(ticketDetails), BorderLayout.CENTER);
        center.add(detail, c);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void findTicket() {
        int id;
        try {
            id = Integer.parseInt(searchTicketField.getText().trim());
        } catch (NumberFormatException ex) {
            error("Enter a valid ticket number (such as 1 or 12).");
            return;
        }
        Ticket ticket = restaurant.getTicketById(id);
        if (ticket == null) {
            showTicketDetails(null);
            error("Ticket #" + id + " was not found in the Hash Map.");
        } else {
            showTicketDetails(ticket);
            say("Found ticket #" + ticket.getTicketNumber() + " using the Hash Map.");
            for (int row = 0; row < historyModel.getRowCount(); row++) {
                if (((Integer) historyModel.getValueAt(row, 0)) == id) {
                    historyTable.setRowSelectionInterval(row, row);
                    historyTable.scrollRectToVisible(historyTable.getCellRect(row, 0, true));
                    break;
                }
            }
        }
    }

    private void showTicketDetails(Ticket ticket) {
        if (ticket == null) {
            ticketDetails.setText("Ticket not found.\n\nAll tickets in this session remain available after cooking or cancellation.");
            ticketDetails.setForeground(MUTED);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("TICKET #").append(ticket.getTicketNumber()).append("\n\n");
        sb.append("Table:                 ").append(ticket.getTableNumber()).append("\n");
        sb.append("Priority:              ").append(ticket.getPriorityName()).append("\n");
        sb.append("Status:                ").append(ticket.getStatus()).append("\n");
        sb.append("Estimated wait:   ").append(ticket.getEstimatedWaitMinutes()).append(" min\n\n");
        sb.append("ORDER ITEMS\n────────────────────\n");
        for (int i = 0; i < ticket.getItemCount(); i++) {
            sb.append(ticket.getItemQuantity(i)).append(" × ").append(ticket.getItemName(i)).append("\n");
        }
        ticketDetails.setForeground(INK);
        ticketDetails.setText(sb.toString());
        ticketDetails.setCaretPosition(0);
    }

    // ---- Waiting List / Deques -----------------------------------------
    private JPanel waitingPage() {
        JPanel page = transparent(new BorderLayout(0, 16));
        JPanel metrics = transparent(new GridLayout(1, 2, 16, 0));
        waitVip = metric(metrics, "VIP GROUPS WAITING", "0", PURPLE);
        waitRegular = metric(metrics, "REGULAR GROUPS WAITING", "0", SKY);
        page.add(metrics, BorderLayout.NORTH);

        JPanel body = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.gridy = 0;
        c.gridx = 0; c.weightx = .66; c.insets = new Insets(0, 0, 0, 14);
        RoundedCard list = card(new BorderLayout(0, 14));
        list.add(section("Seating queue"), BorderLayout.NORTH);
        waitList.setCellRenderer(new PartyRenderer());
        waitList.setFixedCellHeight(72);
        waitList.setVisibleRowCount(5);
        waitList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        waitList.setBackground(WHITE);
        list.add(scroll(waitList), BorderLayout.CENTER);
        body.add(list, c);

        c.gridx = 1; c.weightx = .34; c.insets = new Insets(0, 0, 0, 0);
        RoundedCard actions = card(new BorderLayout(0, 16));
        JPanel intro = transparent(new GridLayout(0, 1, 0, 8));
        intro.add(section("Manage the queue"));
        intro.add(text("VIP parties are considered first.", Font.PLAIN, 12, MUTED));
        intro.add(text("Each queue keeps arrival order.", Font.PLAIN, 12, MUTED));
        intro.add(verticalGap(14));
        waitingMessage = text("No parties are waiting.", Font.PLAIN, 13, MUTED);
        intro.add(waitingMessage);
        actions.add(intro, BorderLayout.NORTH);
        JPanel buttons = transparent(new GridLayout(0, 1, 0, 12));
        ModernButton seat = button("Seat next fitting party", PRIMARY, WHITE);
        ModernButton remove = button("Remove selected party", new Color(0xFDEDF0), RED);
        seat.setPreferredSize(new Dimension(210, 48));
        remove.setPreferredSize(new Dimension(210, 48));
        seat.addActionListener(e -> seatNextWaiting());
        remove.addActionListener(e -> removeWaiting());
        buttons.add(seat); buttons.add(remove);
        JLabel hint = text("<html><div style='width:215px'>To add a group, use <b>Overview → Seat / Add to waitlist</b>. When no table fits, the party automatically joins the appropriate queue.</div></html>",
                Font.PLAIN, 12, MUTED);
        buttons.add(hint);
        actions.add(buttons, BorderLayout.SOUTH);
        body.add(actions, c);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private void seatNextWaiting() {
        Party party = restaurant.seatFromWaitingList();
        if (party == null) error("No waiting party currently fits an available table.");
        else {
            selectedTable = party.getTableNum();
            say((party.isVIP() ? "VIP " : "") + party.getName() + " seated at Table " + selectedTable + ".");
        }
        refreshAll();
    }

    private void removeWaiting() {
        int index = waitList.getSelectedIndex();
        if (index < 0) { error("Select a party from the waiting list."); return; }
        Party p = restaurant.removeWaitingParty(index);
        if (p == null) error("The selected party could not be removed.");
        else say("Removed " + p.getName() + " from the waiting list.");
        refreshAll();
    }

    // ---- Sales reports / BST / sales Hash Map / best-seller Heap --------
    private JPanel analyticsPage() {
        JPanel page = transparent(new BorderLayout(0, 16));
        JPanel metrics = transparent(new GridLayout(1, 4, 14, 0));
        reportReceipts = metric(metrics, "RECEIPTS (BST)", "0", PRIMARY);
        reportAverage = metric(metrics, "AVERAGE CHECK", "$0.00", GREEN);
        reportBiggest = metric(metrics, "LARGEST SALE", "$0.00", AMBER);
        reportHeight = metric(metrics, "BST HEIGHT", "0", PURPLE);
        page.add(metrics, BorderLayout.NORTH);

        JPanel body = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.gridy = 0;
        c.gridx = 0; c.weightx = .43; c.insets = new Insets(0, 0, 0, 14);
        RoundedCard best = card(new BorderLayout(0, 14));
        best.add(section("Most popular menu items"), BorderLayout.NORTH);
        sellerRows = transparent(new GridLayout(0, 1, 0, 17));
        JPanel bodySeller = transparent(new BorderLayout());
        bodySeller.add(sellerRows, BorderLayout.NORTH);
        best.add(scroll(bodySeller), BorderLayout.CENTER);
        best.add(text("Sales Hash Map → Max Heap → highest quantity sold", Font.PLAIN, 12, MUTED), BorderLayout.SOUTH);
        body.add(best, c);

        c.gridx = 1; c.weightx = .57; c.insets = new Insets(0, 0, 0, 0);
        RoundedCard receiptCard = card(new BorderLayout(0, 14));
        JPanel receiptHeader = transparent(new BorderLayout());
        receiptHeader.add(section("Receipt records"), BorderLayout.WEST);
        receiptHeader.add(text("BST ordered by receipt total", Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        receiptCard.add(receiptHeader, BorderLayout.NORTH);
        receiptsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = receiptsTable.getSelectedRow();
                if (row >= 0 && row < displayedReceipts.length) {
                    // double click opens actual receipt; single click only selects it
                }
            }
        });
        receiptsTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int idx = receiptsTable.getSelectedRow();
                    if (idx >= 0 && idx < displayedReceipts.length) showReceiptDialog(displayedReceipts[idx]);
                }
            }
        });
        receiptCard.add(scroll(receiptsTable), BorderLayout.CENTER);

        JPanel filter = transparent(new GridLayout(2, 1, 0, 10));
        JPanel fields = transparent(new GridLayout(1, 4, 9, 0));
        rangeLowField = styledField("Min amount");
        rangeHighField = styledField("Max amount");
        rangeLowField.setText("0");
        rangeHighField.setText("200");
        ModernButton apply = button("Filter range", PRIMARY, WHITE);
        ModernButton all = button("Show all", new Color(0xEDF1F8), INK);
        apply.addActionListener(e -> filterReceipts());
        all.addActionListener(e -> { rangeFilter = false; refreshReceipts(); say("Showing all receipts in BST total order."); });
        fields.add(rangeLowField);
        fields.add(rangeHighField);
        fields.add(apply);
        fields.add(all);
        filter.add(fields);
        JLabel helper = text("Double-click a receipt to open it · Range lookup is performed on the BST", Font.PLAIN, 12, MUTED);
        filter.add(helper);
        receiptCard.add(filter, BorderLayout.SOUTH);
        body.add(receiptCard, c);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private boolean rangeFilter = false;
    private double rangeLow = 0;
    private double rangeHigh = 0;

    private void filterReceipts() {
        try {
            double low = Double.parseDouble(rangeLowField.getText().trim());
            double high = Double.parseDouble(rangeHighField.getText().trim());
            if (low < 0 || high < low || !Double.isFinite(low) || !Double.isFinite(high)) {
                error("Enter a valid non-negative amount range (min ≤ max).");
                return;
            }
            rangeLow = low;
            rangeHigh = high;
            rangeFilter = true;
            refreshReceipts();
            say("BST range search: " + money(low) + " to " + money(high) + ".");
        } catch (NumberFormatException ex) {
            error("Please enter numeric min and max amounts.");
        }
    }

    private void refreshReceipts() {
        displayedReceipts = rangeFilter ? restaurant.getReceipts().getInRange(rangeLow, rangeHigh)
                : restaurant.getReceipts().toArray();
        receiptsModel.setRowCount(0);
        for (Receipt r : displayedReceipts) {
            receiptsModel.addRow(new Object[]{r.getNumber(), r.getTableNumber(), money(r.getTotal())});
        }
    }

    private void refreshSales() {
        ReceiptTree tree = restaurant.getReceipts();
        reportReceipts.setText("" + tree.size());
        reportAverage.setText(money(tree.getAverage()));
        reportBiggest.setText(tree.isEmpty() ? "$0.00" : money(tree.getBiggest().getTotal()));
        reportHeight.setText("" + tree.getHeight());
        sellerRows.removeAll();
        HeapItem[] top = restaurant.getBestSellers(6);
        if (top.length == 0) {
            sellerRows.add(text("No sales recorded yet. Complete a checkout to see your best sellers.", Font.PLAIN, 13, MUTED));
        } else {
            double max = Math.max(1, top[0].getValue());
            for (int i = 0; i < top.length; i++) {
                HeapItem entry = top[i];
                JPanel group = transparent(new BorderLayout(0, 5));
                JPanel title = transparent(new BorderLayout());
                title.add(text((i + 1) + ".  " + entry.getName(), Font.BOLD, 13, INK), BorderLayout.WEST);
                title.add(text("" + (int) entry.getValue() + " sold", Font.BOLD, 12, PRIMARY), BorderLayout.EAST);
                group.add(title, BorderLayout.NORTH);
                JProgressBar bar = new JProgressBar(0, 1000);
                bar.setValue((int) (1000 * entry.getValue() / max));
                bar.setForeground(i == 0 ? GREEN : PRIMARY);
                bar.setBackground(new Color(0xE9EDF6));
                bar.setBorderPainted(false);
                bar.setPreferredSize(new Dimension(240, 12));
                group.add(bar, BorderLayout.SOUTH);
                sellerRows.add(group);
            }
        }
        sellerRows.revalidate();
        sellerRows.repaint();
        refreshReceipts();
    }

    // ---- Weighted Graph / shortest routes ------------------------------
    private JPanel routesPage() {
        JPanel page = transparent(new BorderLayout(0, 16));
        JPanel banner = transparent(new GridLayout(1, 3, 15, 0));
        metric(banner, "VERTICES", "8", PRIMARY);
        metric(banner, "ROUTE ALGORITHM", "Dijkstra", GREEN);
        metric(banner, "EDGE WEIGHTS", "Walking steps", AMBER);
        page.add(banner, BorderLayout.NORTH);

        JPanel body = transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1; c.gridy = 0;
        c.gridx = 0; c.weightx = .71; c.insets = new Insets(0, 0, 0, 14);
        RoundedCard canvasCard = card(new BorderLayout(0, 10));
        JPanel label = transparent(new BorderLayout());
        label.add(section("Restaurant walkways"), BorderLayout.WEST);
        label.add(text("Purple = shortest route", Font.PLAIN, 12, MUTED), BorderLayout.EAST);
        canvasCard.add(label, BorderLayout.NORTH);
        graphCanvas = new GraphCanvas();
        graphCanvas.setPreferredSize(new Dimension(680, 520));
        canvasCard.add(graphCanvas, BorderLayout.CENTER);
        body.add(canvasCard, c);

        c.gridx = 1; c.weightx = .29; c.insets = new Insets(0, 0, 0, 0);
        RoundedCard chooser = card(new BorderLayout(0, 15));
        JPanel top = transparent(new GridLayout(0, 1, 0, 12));
        top.add(section("Shortest server route"));
        top.add(text("START", Font.BOLD, 11, MUTED));
        top.add(text("Kitchen", Font.BOLD, 17, INK));
        top.add(text("DESTINATION", Font.BOLD, 11, MUTED));
        routeTarget = new JComboBox<>(new String[]{"Table 1", "Table 2", "Table 3", "Table 4", "Table 5", "Table 6"});
        routeTarget.setFont(LABEL);
        routeTarget.setPreferredSize(new Dimension(190, 42));
        top.add(routeTarget);
        ModernButton find = button("Calculate shortest path", PRIMARY, WHITE);
        find.setPreferredSize(new Dimension(180, 46));
        find.addActionListener(e -> calculateRoute());
        top.add(find);
        top.add(verticalGap(10));
        top.add(text("TOTAL DISTANCE", Font.BOLD, 11, MUTED));
        routeDistance = text("—", Font.BOLD, 25, INK);
        top.add(routeDistance);
        top.add(text("PATH", Font.BOLD, 11, MUTED));
        chooser.add(top, BorderLayout.NORTH);
        routeText = text("", Font.PLAIN, 13, INK);
        routeText.setVerticalAlignment(SwingConstants.TOP);
        chooser.add(routeText, BorderLayout.CENTER);
        JLabel hint = text("<html><div style='width:185px'>The Graph uses a weighted adjacency matrix. Dijkstra's algorithm calculates the shortest route using our Max Heap.</div></html>", Font.PLAIN, 12, MUTED);
        chooser.add(hint, BorderLayout.SOUTH);
        body.add(chooser, c);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private void calculateRoute() {
        int tableNumber = routeTarget.getSelectedIndex() + 1;
        currentRoute = restaurant.getServerRoute(tableNumber);
        if (currentRoute == null) error("No walkable path was found.");
        else say("Shortest route to Table " + tableNumber + " calculated using Dijkstra's algorithm.");
        refreshRoute();
    }

    private void refreshRoute() {
        if (graphCanvas != null) graphCanvas.repaint();
        if (routeDistance == null || routeText == null) return;
        FloorGraph graph = restaurant.getFloorGraph();
        if (currentRoute == null) {
            routeDistance.setText("Unreachable");
            routeText.setText("No path exists.");
        } else {
            routeDistance.setText(graph.pathLength(currentRoute) + " steps");
            StringBuilder html = new StringBuilder("<html><div style='width:190px;line-height:1.7'>");
            for (int i = 0; i < currentRoute.length; i++) {
                if (i > 0) html.append("<br><font color='#5565df'>↓</font><br>");
                html.append(graph.getName(currentRoute[i]));
            }
            routeText.setText(html.append("</div></html>").toString());
        }
    }

    // ---- Common refresh methods ----------------------------------------
    private void refreshAll() {
        if (statRevenue == null) return;
        Floor floor = restaurant.getFloor();
        int occupied = floor.countStatus(Status.BUSY);
        int pending = restaurant.getKitchen().size();
        statRevenue.setText(money(restaurant.getTotalEarnings()));
        statBusy.setText(occupied + " / " + floor.size());
        statPending.setText("" + pending);
        statWaiting.setText("" + restaurant.getWaitingList().size());
        revenueLabel.setText(money(restaurant.getTotalEarnings()));
        for (TableTile tile : tableTiles) if (tile != null) tile.repaint();
        refreshOrder();
        refreshKitchen();
        refreshHistory();
        refreshWaiting();
        refreshSales();
        refreshRoute();
    }

    private void refreshOrder() {
        Table t = chosenTable();
        Order order = chosenOrder();
        int keep = orderList.getSelectedIndex();
        orderModel.clear();
        if (t == null) {
            orderTitle.setText("Select a table");
            orderState.setText("No table selected");
            orderState.setForeground(MUTED);
            orderTotal.setText("$0.00");
        } else {
            orderTitle.setText("Table " + t.getNum());
            orderState.setText(t.getStatus() + (t.isOrderSent() ? " · SENT" : ""));
            orderState.setForeground(t.getStatus().equals(Status.BUSY) ? RED : GREEN);
            if (order != null) {
                for (int i = 0; i < order.size(); i++) orderModel.addElement(order.getOrderItem(i));
                orderTotal.setText(money(order.calculateTotal()));
            } else orderTotal.setText("$0.00");
        }
        if (keep >= 0 && orderModel.size() > 0) orderList.setSelectedIndex(Math.min(keep, orderModel.size() - 1));
        boolean busy = t != null && t.getStatus().equals(Status.BUSY);
        boolean editable = busy && !t.isOrderSent();
        for (ModernButton b : menuButtons) b.setEnabled(editable);
        plusQty.setEnabled(editable);
        minusQty.setEnabled(editable);
        removeLine.setEnabled(editable);
        sendButton.setEnabled(editable && order != null && !order.isEmpty());
        prioritySelector.setEnabled(editable);
        checkoutButton.setEnabled(busy && t.isOrderSent() && !restaurant.getKitchen().hasPendingTicketForTable(t.getNum()));
        leaveButton.setEnabled(busy && order != null && order.isEmpty());
        cleanButton.setEnabled(t != null && t.getStatus().equals(Status.DIRTY));
    }

    private void refreshKitchen() {
        Kitchen kitchen = restaurant.getKitchen();
        kitchenCount.setText("" + kitchen.size());
        kitchenNext.setText(kitchen.isEmpty() ? "—" : "#" + kitchen.getTicket(0).getTicketNumber());
        kitchenNextInfo.setText(kitchen.isEmpty() ? "—" : kitchen.getTicket(0).getPriorityName());
        kitchenModel.clear();
        for (int i = 0; i < kitchen.size(); i++) kitchenModel.addElement(kitchen.getTicket(i));
        cookNextButton.setEnabled(!kitchen.isEmpty());
        undoNewestButton.setEnabled(!kitchen.isEmpty());
    }

    private void refreshHistory() {
        int previousId = -1;
        int row = historyTable.getSelectedRow();
        if (row >= 0 && row < historyModel.getRowCount()) previousId = (Integer) historyModel.getValueAt(row, 0);
        historyModel.setRowCount(0);
        int historySize = restaurant.getTicketHistorySize();
        // V2 ticket IDs are created sequentially and never removed from history.
        for (int id = 1; id <= historySize; id++) {
            Ticket t = restaurant.getTicketById(id);
            if (t != null) {
                historyModel.addRow(new Object[]{t.getTicketNumber(), t.getTableNumber(),
                        t.getPriorityName(), t.getStatus(), t.getEstimatedWaitMinutes() + " min"});
            }
        }
        if (previousId != -1) {
            for (int i = 0; i < historyModel.getRowCount(); i++) {
                if ((Integer) historyModel.getValueAt(i, 0) == previousId) {
                    historyTable.setRowSelectionInterval(i, i);
                    showTicketDetails(restaurant.getTicketById(previousId));
                    break;
                }
            }
        }
    }

    private void refreshWaiting() {
        WaitingList waiting = restaurant.getWaitingList();
        int keep = waitList.getSelectedIndex();
        waitVip.setText("" + waiting.VIPlineSize());
        waitRegular.setText("" + waiting.lineSize());
        waitingMessage.setText(waiting.size() == 0 ? "No parties are waiting." : waiting.size() + " parties are waiting.");
        waitModel.clear();
        for (int i = 0; i < waiting.size(); i++) waitModel.addElement(waiting.get(i));
        if (keep >= 0 && waitModel.size() > 0) waitList.setSelectedIndex(Math.min(keep, waitModel.size() - 1));
    }

    private static JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xE9EDFF));
        table.setSelectionForeground(INK);
        table.setBackground(WHITE);
        table.setForeground(INK);
        table.setFont(TEXT);
        table.getTableHeader().setFont(LABEL);
        table.getTableHeader().setBackground(new Color(0xF0F3FA));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(100, 43));
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                                                                       boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 10));
                setFont(TEXT);
                if (!selected) {
                    setBackground(WHITE);
                    if ("Completed".equals(value)) setForeground(GREEN);
                    else if ("Canceled".equals(value)) setForeground(RED);
                    else if ("Pending".equals(value)) setForeground(AMBER);
                    else if ("Urgent".equals(value)) setForeground(RED);
                    else if ("High".equals(value)) setForeground(AMBER);
                    else setForeground(INK);
                }
                return this;
            }
        });
        return table;
    }

    // ---- Reusable painted components -----------------------------------
    private static final class RoundedCard extends JPanel {
        RoundedCard(LayoutManager manager) {
            super(manager);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            smooth(g);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0xE9EDF5));
            g.fillRoundRect(1, 3, w - 2, h - 4, 21, 21);
            g.setColor(WHITE);
            g.fillRoundRect(0, 0, w - 2, h - 4, 21, 21);
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1));
            g.drawRoundRect(0, 0, w - 2, h - 4, 21, 21);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class ModernButton extends JButton {
        private Color fill;
        private boolean hover;
        private Color enabledForeground;
        ModernButton(String label, Color fill, Color foreground) {
            super(label);
            this.fill = fill;
            this.enabledForeground = foreground;
            setForeground(foreground);
            setFont(font(Font.BOLD, 12));
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 13, 12, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }
        void setFill(Color next) { fill = next; repaint(); }
        @Override public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            if (enabledForeground != null) {
                setForeground(enabled ? enabledForeground : new Color(0x8290A3));
            }
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            smooth(g);
            Color draw = fill;
            if (!isEnabled()) draw = new Color(0xEBEEF3);
            else if (getModel().isPressed()) draw = mix(fill, Color.BLACK, .13f);
            else if (hover) draw = mix(fill, Color.WHITE, .13f);
            g.setColor(draw);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static Color mix(Color a, Color b, float part) {
        return new Color(Math.round(a.getRed() * (1 - part) + b.getRed() * part),
                Math.round(a.getGreen() * (1 - part) + b.getGreen() * part),
                Math.round(a.getBlue() * (1 - part) + b.getBlue() * part));
    }

    private final class TableTile extends JPanel {
        private final int number;
        private boolean hovering;
        TableTile(int num) {
            number = num;
            setOpaque(false);
            setPreferredSize(new Dimension(175, 120));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovering = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            smooth(g);
            Table table = restaurant.getFloor().getTable(number);
            String status = table.getStatus();
            Color accent = status.equals(Status.EMPTY) ? GREEN : status.equals(Status.BUSY) ? RED : AMBER;
            boolean selected = number == selectedTable;
            int w = getWidth(), h = getHeight();
            g.setColor(mix(accent, WHITE, hovering ? .82f : .90f));
            g.fillRoundRect(1, 1, w - 3, h - 3, 17, 17);
            g.setColor(selected ? PRIMARY : mix(accent, WHITE, .61f));
            g.setStroke(new BasicStroke(selected ? 2.6f : 1.1f));
            g.drawRoundRect(2, 2, w - 5, h - 5, 17, 17);
            g.setColor(MUTED);
            g.setFont(font(Font.BOLD, 10));
            g.drawString("TABLE", 17, 23);
            g.setColor(INK);
            g.setFont(font(Font.BOLD, 31));
            g.drawString("" + table.getNum(), 16, 59);
            String seats = table.getCapacity() + " seats";
            g.setFont(font(Font.PLAIN, 11));
            g.setColor(MUTED);
            g.drawString(seats, w - 18 - g.getFontMetrics().stringWidth(seats), 23);
            g.setColor(accent);
            g.fillRoundRect(15, h - 38, 83, 24, 12, 12);
            g.setFont(font(Font.BOLD, 10));
            g.setColor(WHITE);
            g.drawString(status, 15 + (83 - g.getFontMetrics().stringWidth(status)) / 2, h - 22);
            Order order = table.getOrder();
            if (order != null && !order.isEmpty()) {
                String total = money(order.calculateTotal());
                g.setFont(font(Font.BOLD, 13));
                g.setColor(INK);
                g.drawString(total, w - 15 - g.getFontMetrics().stringWidth(total), h - 21);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class OrderRenderer extends JLabel implements ListCellRenderer<OrderItem> {
        OrderRenderer() {
            setOpaque(true);
            setBorder(new EmptyBorder(8, 13, 8, 13));
            setFont(TEXT);
        }
        @Override public Component getListCellRendererComponent(JList<? extends OrderItem> list,
                                                                   OrderItem item, int index, boolean selected, boolean focus) {
            if (item == null) return this;
            setText("<html><table width='300'><tr><td><b>" + item.getQuantity() + " ×</b> &nbsp; " +
                    item.getItem().getName() + "</td><td align='right'><b>" + money(item.getSubtotal()) + "</b></td></tr></table></html>");
            setForeground(INK);
            setBackground(selected ? new Color(0xE9EDFF) : WHITE);
            return this;
        }
    }

    private static class KitchenRenderer extends JPanel implements ListCellRenderer<Ticket> {
        private final JLabel main = new JLabel();
        KitchenRenderer() {
            super(new BorderLayout());
            setOpaque(true);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            main.setFont(TEXT);
            add(main, BorderLayout.CENTER);
        }
        @Override public Component getListCellRendererComponent(JList<? extends Ticket> list,
                                                                  Ticket t, int index, boolean selected, boolean focused) {
            if (t == null) return this;
            Color color = t.getPriority() == Ticket.URGENT ? RED :
                    t.getPriority() == Ticket.HIGH ? AMBER : t.getPriority() == Ticket.NORMAL ? PRIMARY : GREEN;
            StringBuilder items = new StringBuilder();
            for (int i = 0; i < t.getItemCount(); i++) {
                if (i > 0) items.append("  ·  ");
                items.append(t.getItemQuantity(i)).append("× ").append(t.getItemName(i));
            }
            String itemLine = items.toString();
            if (itemLine.length() > 90) itemLine = itemLine.substring(0, 87) + "...";
            main.setText("<html><div style='width:420px'><font size='5'><b>Ticket #" + t.getTicketNumber() +
                    " &nbsp; · &nbsp; Table " + t.getTableNumber() + "</b></font> &nbsp; <b><font color='#" +
                    String.format("%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()) + "'>" +
                    t.getPriorityName().toUpperCase() + "</font></b><br><br>" + itemLine +
                    "<br><font color='#718096'>Estimated " + t.getEstimatedWaitMinutes() +
                    " min" + (index == 0 ? " &nbsp; · &nbsp; NEXT TO COOK" : "") + "</font></div></html>");
            setBackground(selected || index == 0 ? new Color(0xEEF1FF) : WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 1, 0, color), new EmptyBorder(10, 12, 10, 12)));
            return this;
        }
    }

    private static class PartyRenderer extends JLabel implements ListCellRenderer<Party> {
        PartyRenderer() {
            setOpaque(true);
            setFont(TEXT);
            setBorder(new EmptyBorder(12, 20, 12, 12));
        }
        @Override public Component getListCellRendererComponent(JList<? extends Party> list,
                                                                  Party p, int index, boolean selected, boolean focus) {
            if (p == null) return this;
            setText("<html><font size='4'><b>" + (p.isVIP() ? "★ " : "") + p.getName() +
                    "</b></font> &nbsp; <font color='#718096'>Party of " + p.getSize() + "</font>" +
                    (p.isVIP() ? " &nbsp; <font color='#6b55c8'><b>VIP</b></font>" : "") + "</html>");
            setForeground(INK);
            setBackground(selected ? new Color(0xECEEFF) : WHITE);
            return this;
        }
    }

    private class GraphCanvas extends JPanel {
        GraphCanvas() {
            setBackground(new Color(0xFCFDFF));
            setOpaque(true);
            setBorder(BorderFactory.createLineBorder(BORDER));
        }
        private int nodeX(FloorGraph graph, int id) { return 55 + (int) Math.round(graph.getX(id) / 100.0 * (getWidth() - 110)); }
        private int nodeY(FloorGraph graph, int id) { return 45 + (int) Math.round(graph.getY(id) / 100.0 * (getHeight() - 100)); }
        private boolean onRoute(int a, int b) {
            if (currentRoute == null) return false;
            for (int i = 0; i < currentRoute.length - 1; i++) {
                if ((currentRoute[i] == a && currentRoute[i + 1] == b) ||
                        (currentRoute[i] == b && currentRoute[i + 1] == a)) return true;
            }
            return false;
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            smooth(g);
            FloorGraph graph = restaurant.getFloorGraph();
            int n = graph.getNodeCount();
            // Every walkway is stored in a symmetric adjacency matrix.
            for (int a = 0; a < n; a++) {
                for (int b = a + 1; b < n; b++) {
                    if (!graph.hasEdge(a, b)) continue;
                    int x1 = nodeX(graph, a), y1 = nodeY(graph, a);
                    int x2 = nodeX(graph, b), y2 = nodeY(graph, b);
                    boolean highlighted = onRoute(a, b);
                    g.setColor(highlighted ? PRIMARY : new Color(0xDCE4F0));
                    g.setStroke(new BasicStroke(highlighted ? 5 : 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(x1, y1, x2, y2);
                    int x = (x1 + x2) / 2, y = (y1 + y2) / 2;
                    g.setColor(WHITE);
                    g.fillRoundRect(x - 10, y - 11, 20, 18, 8, 8);
                    g.setColor(highlighted ? PRIMARY : MUTED);
                    g.setFont(font(Font.BOLD, 10));
                    String weight = "" + graph.getWeight(a, b);
                    g.drawString(weight, x - g.getFontMetrics().stringWidth(weight) / 2, y + 2);
                }
            }
            // Draw vertices on top of the walkways.
            for (int node = 0; node < n; node++) {
                int x = nodeX(graph, node), y = nodeY(graph, node);
                boolean highlighted = false;
                if (currentRoute != null) for (int id : currentRoute) if (id == node) highlighted = true;
                Color fill = node == FloorGraph.kitchen ? NAVY : node == FloorGraph.entrance ? GREEN :
                        highlighted ? PRIMARY : new Color(0xDEE8FF);
                int radius = (node == FloorGraph.kitchen || highlighted) ? 23 : 19;
                g.setColor(WHITE);
                g.fillOval(x - radius - 4, y - radius - 4, (radius + 4) * 2, (radius + 4) * 2);
                g.setColor(fill);
                g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
                g.setFont(font(Font.BOLD, 12));
                g.setColor(fill == NAVY || fill == PRIMARY || fill == GREEN ? WHITE : INK);
                String symbol = node == FloorGraph.kitchen ? "K" : node == FloorGraph.entrance ? "E" : "" + (node - 1);
                g.drawString(symbol, x - g.getFontMetrics().stringWidth(symbol) / 2, y + 4);
                g.setColor(INK);
                g.setFont(font(Font.BOLD, 12));
                String name = graph.getName(node);
                g.drawString(name, x - g.getFontMetrics().stringWidth(name) / 2, y + radius + 18);
            }
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new RestaurantUI().setVisible(true);
        });
    }
}
