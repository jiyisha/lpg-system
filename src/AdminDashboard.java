import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AdminDashboard extends JFrame {

    private JPanel contentArea;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private String activeMenu = "Dashboard";
    private final List<JButton> menuButtons = new ArrayList<>();
    private final DataStore.AdminAccount currentAdmin;
    private final DataStore ds = DataStore.get();
    private String currentPeriod = DataStore.PERIOD_MONTHLY;

    private static final String[][] MENU = {
        {"Dashboard",      "Overview & stats"},
        {"Inventory",      "Stock management"},
        {"Orders",         "Order processing"},
        {"Deliveries",     "Dispatch & tracking"},
        {"Sales",          "Transactions"},
        {"Cylinders",      "Cylinder tracking"},
        {"Returns",        "Issues & damage"},
        {"Customers",      "Customer records"},
        {"Notifications",  "Alerts & updates"}
    };

    public AdminDashboard(DataStore.AdminAccount admin) {
        this.currentAdmin = admin;
        setTitle("LPG Express — Admin Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(true);
        main.setBackground(UIKit.CONTENT_BG);
        main.add(buildTopBar(), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UIKit.CONTENT_BG);
        contentArea.setOpaque(true);
        main.add(contentArea, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        setVisible(true);
        SwingUtilities.invokeLater(() -> { revalidate(); repaint(); loadPage("Dashboard"); });
    }

    // ─── Sidebar ─────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, UIKit.SIDEBAR_BG,
                    0, getHeight(), new Color(0x0A1628));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right border
                g2.setColor(UIKit.SIDEBAR_BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
        };
        sb.setOpaque(false);
        sb.setPreferredSize(new Dimension(256, 0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        // Logo area
        JPanel logoArea = buildLogoArea("ADMIN");
        sb.add(logoArea);

        // User info
        JPanel userInfo = buildUserInfo();
        sb.add(userInfo);

        sb.add(Box.createVerticalStrut(8));
        addSidebarLabel(sb, "MAIN MENU");

        for (String[] item : MENU) {
            JButton btn = createMenuBtn(item[0], item[1]);
            menuButtons.add(btn);
            sb.add(btn);
        }

        sb.add(Box.createVerticalGlue());
        addSidebarLabel(sb, "ACCOUNT");

        JButton logout = createMenuBtn("Logout", "Sign out of system");
        logout.addActionListener(e -> {
            ds.logActivity(currentAdmin.username, "Logout", "");
            dispose();
            new LoginFrame();
        });
        sb.add(logout);
        sb.add(Box.createVerticalStrut(16));
        return sb;
    }

    private JPanel buildLogoArea(String roleLabel) {
        JPanel area = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 6));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        area.setOpaque(false);
        area.setMaximumSize(new Dimension(256, 72));
        area.setPreferredSize(new Dimension(256, 72));
        area.setLayout(new BorderLayout(12, 0));
        area.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Logo icon
        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIKit.ACCENT, 36, 36, UIKit.ACCENT_DARK);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 36, 36, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("LPG", (36 - fm.stringWidth("LPG")) / 2, 22);
                g2.dispose();
            }
            public Dimension getPreferredSize() { return new Dimension(36, 36); }
        };
        logoIcon.setOpaque(false);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel name = new JLabel("LPG Express");
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setForeground(UIKit.TEXT_LIGHT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel role = new JLabel(roleLabel);
        role.setFont(new Font("SansSerif", Font.BOLD, 9));
        role.setForeground(UIKit.ACCENT);
        role.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(name);
        text.add(Box.createVerticalStrut(2));
        text.add(role);

        area.add(logoIcon, BorderLayout.WEST);
        area.add(text, BorderLayout.CENTER);
        return area;
    }

    private JPanel buildUserInfo() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIKit.SIDEBAR_BORDER);
                g2.drawLine(16, 0, getWidth() - 16, 0);
                g2.setColor(new Color(255, 255, 255, 4));
                g2.fillRoundRect(12, 6, getWidth() - 24, getHeight() - 10, 10, 10);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(256, 60));
        panel.setPreferredSize(new Dimension(256, 60));
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        // Avatar
        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIKit.ACCENT2);
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                String initials = currentAdmin.name.length() >= 2
                    ? String.valueOf(currentAdmin.name.charAt(0)).toUpperCase()
                    : "A";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (36 - fm.stringWidth(initials)) / 2, 24);
                g2.dispose();
            }
            public Dimension getPreferredSize() { return new Dimension(36, 36); }
        };
        avatar.setOpaque(false);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        String shortName = currentAdmin.name.length() > 16
            ? currentAdmin.name.substring(0, 14) + ".."
            : currentAdmin.name;

        JLabel nameLbl = new JLabel(shortName);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        nameLbl.setForeground(UIKit.TEXT_LIGHT);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLbl = new JLabel(currentAdmin.role);
        roleLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        roleLbl.setForeground(new Color(0x7FA8C4));
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(nameLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(roleLbl);

        panel.add(avatar, BorderLayout.WEST);
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    private void addSidebarLabel(JPanel sb, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 9));
        lbl.setForeground(new Color(0x4A6A84));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 20, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(256, 28));
        sb.add(lbl);
    }

    // ─────────────────────────────────────────────────────────────
    //  FIXED: createMenuBtn – no lambda in Font constructor, 
    //         no reflection, use simple setHover() method
    // ─────────────────────────────────────────────────────────────
    private JButton createMenuBtn(String label, String tooltip) {
        // Custom button with hover state
        class MenuButton extends JButton {
            private boolean hovered = false;

            public void setHover(boolean h) {
                hovered = h;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = label.equals(activeMenu);

                if (sel) {
                    // Selected: sky blue highlight
                    g2.setColor(UIKit.ACCENT);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 10, 10);
                    // Active indicator
                    g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRoundRect(10, 2, getWidth() - 20, (getHeight() - 4) / 2, 10, 10);
                } else if (hovered) {
                    g2.setColor(UIKit.SIDEBAR_HOVER);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 10, 10);
                }

                // Icon area (colored dot when selected)
                if (sel) {
                    g2.setColor(new Color(255, 255, 255, 180));
                } else {
                    g2.setColor(new Color(0x4A6A84));
                }
                g2.fillRoundRect(22, getHeight()/2 - 3, 6, 6, 3, 3);

                // Label text
                g2.setFont(getFont());
                g2.setColor(sel ? Color.WHITE : new Color(0xB0CCE0));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 38, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }

        MenuButton btn = new MenuButton();
        btn.setText(label);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));   // FIXED: removed wrong lambda line
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(256, 42));
        btn.setMaximumSize(new Dimension(256, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setHover(true); }
            public void mouseExited(MouseEvent e)  { btn.setHover(false); }
        });

        btn.addActionListener(e -> {
            activeMenu = label;
            loadPage(label);
            menuButtons.forEach(Component::repaint);
        });
        return btn;
    }

    // ─── Top bar ─────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UIKit.TOPBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Bottom border
                g2.setColor(UIKit.BORDER_COLOR);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 64));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        pageTitle.setForeground(UIKit.TEXT_DARK);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        pageSubtitle = new JLabel("Overview of your LPG operations");
        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pageSubtitle.setForeground(UIKit.TEXT_MID);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(Box.createVerticalGlue());
        left.add(pageTitle);
        left.add(pageSubtitle);
        left.add(Box.createVerticalGlue());
        bar.add(left, BorderLayout.WEST);

        // Right actions
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.setOpaque(false);

        // Clock
        JLabel clock = new JLabel();
        clock.setFont(new Font("SansSerif", Font.PLAIN, 12));
        clock.setForeground(UIKit.TEXT_MID);
        javax.swing.Timer t = new javax.swing.Timer(1000,
            ev -> clock.setText(new SimpleDateFormat("EEE, MMM d  hh:mm a").format(new Date())));
        t.start();
        t.getActionListeners()[0].actionPerformed(null);
        right.add(clock);

        // Divider
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));
        sep.setForeground(UIKit.BORDER_COLOR);
        right.add(sep);

        // Bell button
        JButton bellBtn = UIKit.bellButton();
        bellBtn.addActionListener(e -> loadPage("Notifications"));
        right.add(bellBtn);

        // Avatar
        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIKit.ACCENT, 32, 32, UIKit.ACCENT_DARK);
                g2.setPaint(gp);
                g2.fillOval(0, 0, 32, 32);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                String init = String.valueOf(currentAdmin.name.charAt(0)).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(init, (32 - fm.stringWidth(init)) / 2, 21);
                g2.dispose();
            }
            public Dimension getPreferredSize() { return new Dimension(32, 32); }
        };
        avatar.setOpaque(false);
        right.add(avatar);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─── Router ──────────────────────────────────────────────────
    private void loadPage(String page) {
        activeMenu = page;
        pageTitle.setText(page);
        // Set contextual subtitle
        String subtitle = getSubtitle(page);
        pageSubtitle.setText(subtitle);

        contentArea.removeAll();
        JComponent pc;
        switch (page) {
            case "Dashboard":     pc = pageDashboard();     break;
            case "Inventory":     pc = pageInventory();     break;
            case "Orders":        pc = pageOrders();        break;
            case "Deliveries":    pc = pageDeliveries();    break;
            case "Sales":         pc = pageSales();         break;
            case "Cylinders":     pc = pageCylinders();     break;
            case "Returns":       pc = pageReturns();       break;
            case "Customers":     pc = pageCustomers();     break;
            case "Notifications": pc = pageNotifications(); break;
            default:              pc = new JPanel();
        }
        contentArea.add(pc, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
        SwingUtilities.invokeLater(() -> {
            contentArea.repaint();
            menuButtons.forEach(Component::repaint);
        });
    }

    private String getSubtitle(String page) {
        switch (page) {
            case "Dashboard":     return "Overview of your LPG operations";
            case "Inventory":     return "Manage product stock levels";
            case "Orders":        return "Process and track customer orders";
            case "Deliveries":    return "Assign riders and track deliveries";
            case "Sales":         return "Transaction records and revenue";
            case "Cylinders":     return "Track cylinder lifecycle";
            case "Returns":       return "Handle issues and damage requests";
            case "Customers":     return "Customer directory and history";
            case "Notifications": return "System alerts and updates";
            default: return "";
        }
    }

    // ─── Dashboard ───────────────────────────────────────────────
    private JScrollPane pageDashboard() {
        JPanel p = UIKit.padded();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        // ── KPI Cards row ──
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        cards.setPreferredSize(new Dimension(100, 110));
        cards.add(UIKit.statCard("Total Stock",      String.valueOf(ds.getTotalStock()),          UIKit.ACCENT));
        cards.add(UIKit.statCard("Pending Orders",   String.valueOf(ds.getPendingOrderCount()),   UIKit.ACCENT3));
        cards.add(UIKit.statCard("Out for Delivery", String.valueOf(ds.getOutForDeliveryCount()), UIKit.ACCENT2));
        cards.add(UIKit.statCard("Low Stock SKUs",   String.valueOf(ds.getLowStockCount()),       UIKit.ACCENT4));
        p.add(cards);
        p.add(Box.createVerticalStrut(18));

        // ── Revenue chart ──
        JPanel revenueCard = buildChartCard("Revenue Trend", false);
        p.add(revenueCard);
        p.add(Box.createVerticalStrut(14));

        // ── Status + Units row ──
        JPanel statusRow = new JPanel(new GridLayout(1, 2, 14, 0));
        statusRow.setOpaque(false);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        statusRow.setPreferredSize(new Dimension(100, 230));
        statusRow.add(buildOrderStatusCard());

        JPanel unitsCard = UIKit.card();
        unitsCard.setLayout(new BorderLayout());
        unitsCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel unitsTop = new JPanel(new BorderLayout());
        unitsTop.setOpaque(false);
        unitsTop.add(UIKit.sectionTitle("Units Sold"), BorderLayout.WEST);
        unitsTop.add(buildPeriodToggle(unitsCard, true), BorderLayout.EAST);
        unitsCard.add(unitsTop, BorderLayout.NORTH);
        unitsCard.add(new ChartComponents.LineBarChart(
            ds.getUnitsForPeriod(currentPeriod), null,
            ds.getLabelsForPeriod(currentPeriod),
            "Units", null, false, UIKit.ACCENT2, null), BorderLayout.CENTER);
        statusRow.add(unitsCard);
        p.add(statusRow);
        p.add(Box.createVerticalStrut(14));

        // ── Recent Orders table ──
        JPanel tableCard = UIKit.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        tableCard.setPreferredSize(new Dimension(100, 280));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        tableTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableTop.add(UIKit.sectionTitle("Recent Orders"), BorderLayout.WEST);
        JButton viewAllBtn = UIKit.outlineBtn("View All");
        viewAllBtn.setPreferredSize(new Dimension(90, 30));
        viewAllBtn.addActionListener(e -> loadPage("Orders"));
        JPanel viewAllPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        viewAllPanel.setOpaque(false);
        viewAllPanel.add(viewAllBtn);
        tableTop.add(viewAllPanel, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        String[] cols = {"Order #", "Customer", "Brand", "Qty", "Total", "Status"};
        List<DataStore.Order> orders = ds.getOrders();
        int rowCount = Math.min(orders.size(), 7);
        Object[][] rows = new Object[rowCount][6];
        for (int i = 0; i < rowCount; i++) {
            DataStore.Order o = orders.get(orders.size() - 1 - i);
            rows[i] = new Object[]{o.id, o.customerName, o.brand, o.qty, UIKit.peso(o.total), o.status};
        }
        JTable tbl = new JTable(rows, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.statusRenderer());
        tableCard.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(tableCard);

        return UIKit.scrollWrap(p);
    }

    private JPanel buildChartCard(String title, boolean isUnits) {
        JPanel card = UIKit.card();
        card.setLayout(new BorderLayout());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        card.setPreferredSize(new Dimension(100, 270));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        top.add(UIKit.sectionTitle(title), BorderLayout.WEST);
        top.add(buildPeriodToggle(card, isUnits), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        card.add(new ChartComponents.LineBarChart(
            isUnits ? ds.getUnitsForPeriod(currentPeriod) : ds.getRevenueForPeriod(currentPeriod),
            null, ds.getLabelsForPeriod(currentPeriod),
            isUnits ? "Units" : "Revenue", null,
            !isUnits, isUnits ? UIKit.ACCENT2 : UIKit.ACCENT, null), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPeriodToggle(JPanel parentCard, boolean isUnits) {
        String[] opts = {DataStore.PERIOD_DAILY, DataStore.PERIOD_MONTHLY, DataStore.PERIOD_YEARLY};
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        bar.setOpaque(false);
        ButtonGroup grp = new ButtonGroup();
        for (String opt : opts) {
            JToggleButton tb = UIKit.styledToggleBtn(opt, opt.equals(currentPeriod));
            grp.add(tb);
            tb.addActionListener(e -> {
                currentPeriod = opt;
                Component old = null;
                for (Component c : parentCard.getComponents())
                    if (c instanceof ChartComponents.LineBarChart) { old = c; break; }
                if (old != null) parentCard.remove(old);
                double[] data = isUnits ? ds.getUnitsForPeriod(opt) : ds.getRevenueForPeriod(opt);
                parentCard.add(new ChartComponents.LineBarChart(data, null,
                    ds.getLabelsForPeriod(opt),
                    isUnits ? "Units" : "Revenue", null,
                    !isUnits, isUnits ? UIKit.ACCENT2 : UIKit.ACCENT, null), BorderLayout.CENTER);
                parentCard.revalidate();
                parentCard.repaint();
            });
            bar.add(tb);
        }
        return bar;
    }

    private JPanel buildOrderStatusCard() {
        JPanel c = UIKit.card();
        c.setLayout(new BorderLayout());
        c.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        c.add(UIKit.sectionTitle("Order Status Overview"), BorderLayout.NORTH);

        String[] labels = {"Delivered", "Out for Delivery", "Pending", "Cancelled"};
        Color[] colors  = {UIKit.ACCENT2, UIKit.ACCENT, UIKit.ACCENT3, UIKit.ACCENT4};
        int[] vals = new int[4];
        for (DataStore.Order o : ds.getOrders()) {
            if      ("Delivered".equals(o.status))        vals[0] += o.qty;
            else if ("Out for Delivery".equals(o.status)) vals[1] += o.qty;
            else if ("Pending".equals(o.status))          vals[2] += o.qty;
            else if ("Cancelled".equals(o.status))        vals[3] += o.qty;
        }
        int total = 0; for (int v : vals) total += v; if (total == 0) total = 1;

        JPanel body = new JPanel(new GridLayout(4, 1, 0, 12));
        body.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);

            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lbl.setForeground(UIKit.TEXT_MID);
            lbl.setPreferredSize(new Dimension(130, 0));

            JProgressBar bar = new JProgressBar(0, total);
            bar.setValue(vals[i]);
            bar.setBackground(UIKit.CONTENT_BG);
            bar.setForeground(colors[i]);
            bar.setBorder(null);
            bar.setStringPainted(false);
            bar.setPreferredSize(new Dimension(0, 8));

            JLabel cnt = new JLabel(String.valueOf(vals[i]));
            cnt.setFont(new Font("SansSerif", Font.BOLD, 13));
            cnt.setForeground(UIKit.TEXT_DARK);
            cnt.setPreferredSize(new Dimension(36, 0));
            cnt.setHorizontalAlignment(SwingConstants.RIGHT);

            row.add(lbl, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.add(cnt, BorderLayout.EAST);
            body.add(row);
        }
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    // ─── Inventory ───────────────────────────────────────────────
    private JScrollPane pageInventory() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 16));

        List<DataStore.Product> products = ds.getProducts();

        // Mini stock cards
        JPanel top = new JPanel(new GridLayout(1, Math.max(1, products.size()), 12, 0));
        top.setOpaque(false);
        top.setPreferredSize(new Dimension(0, 96));
        for (DataStore.Product pr : products) {
            JPanel card = UIKit.card();
            card.setLayout(new BorderLayout());
            card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

            JLabel brand = new JLabel(pr.brand);
            brand.setFont(new Font("SansSerif", Font.BOLD, 11));
            brand.setForeground(UIKit.TEXT_MID);

            boolean isLow = pr.filled <= ds.getLowStockAlert();
            JLabel stock = new JLabel(pr.filled + " cyl.");
            stock.setFont(new Font("SansSerif", Font.BOLD, 20));
            stock.setForeground(isLow ? UIKit.ACCENT4 : UIKit.TEXT_DARK);

            card.add(brand, BorderLayout.NORTH);
            card.add(stock, BorderLayout.CENTER);
            if (isLow) {
                JLabel warn = new JLabel("⚠ Low Stock");
                warn.setFont(new Font("SansSerif", Font.BOLD, 9));
                warn.setForeground(UIKit.ACCENT4);
                card.add(warn, BorderLayout.SOUTH);
            }
            top.add(card);
        }
        p.add(top, BorderLayout.NORTH);

        // Main table
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setPreferredSize(new Dimension(0, 46));

        JTextField search = UIKit.searchField("Search product...");
        toolbar.add(search, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnPanel.setOpaque(false);
        JButton restockBtn = UIKit.accentBtn("+ Restock Product");
        btnPanel.add(restockBtn);
        toolbar.add(btnPanel, BorderLayout.EAST);
        center.add(toolbar, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"#", "Brand", "Size", "Filled", "Empty", "Total", "Price/cyl", "Action"}, 0) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        refreshInventoryModel(model);

        JTable tbl = new JTable(model);
        tbl.setRowHeight(42);
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(7).setCellRenderer(new RestockOnlyRenderer());
        tbl.getColumnModel().getColumn(7).setCellEditor(new RestockOnlyEditor(new JCheckBox(), model, p));

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterInventory(search, model); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterInventory(search, model); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterInventory(search, model); }
        });

        restockBtn.addActionListener(e -> {
            List<DataStore.Product> prods = ds.getProducts();
            String[] brands = prods.stream().map(pr -> pr.brand).toArray(String[]::new);
            if (brands.length == 0) return;
            JComboBox<String> brandCombo = UIKit.combo(brands);
            int res = JOptionPane.showConfirmDialog(this,
                new Object[]{"Select brand to restock:", brandCombo},
                "Restock Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                String chosen = brandCombo.getSelectedItem().toString();
                DataStore.Product pr = ds.getProduct(chosen);
                if (pr != null) showRestockDialog(pr, model, p);
            }
        });

        JPanel tableWrapper = UIKit.card();
        tableWrapper.setLayout(new BorderLayout());
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tableWrapper.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        center.add(tableWrapper, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private void refreshInventoryModel(DefaultTableModel model) {
        model.setRowCount(0);
        int i = 1;
        Map<String, Double> prices = ds.getPrices();
        for (DataStore.Product pr : ds.getProducts())
            model.addRow(new Object[]{i++, pr.brand, pr.size, pr.filled, pr.empty,
                pr.total(), UIKit.peso(prices.getOrDefault(pr.brand, 0.0)), "Restock"});
    }

    private void filterInventory(JTextField search, DefaultTableModel model) {
        String q = UIKit.searchVal(search, "Search product...").toLowerCase();
        model.setRowCount(0);
        int i = 1;
        Map<String, Double> prices = ds.getPrices();
        for (DataStore.Product pr : ds.getProducts())
            if (q.isEmpty() || pr.brand.toLowerCase().contains(q))
                model.addRow(new Object[]{i++, pr.brand, pr.size, pr.filled, pr.empty,
                    pr.total(), UIKit.peso(prices.getOrDefault(pr.brand, 0.0)), "Restock"});
    }

    class RestockOnlyRenderer extends JPanel implements TableCellRenderer {
        private final JButton btn;
        RestockOnlyRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 7));
            setOpaque(true);
            btn = UIKit.smallBtn("Restock", UIKit.ACCENT);
            add(btn);
        }
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() :
                (row % 2 == 0 ? UIKit.CARD_BG : new Color(0xF8FAFC)));
            return this;
        }
    }

    class RestockOnlyEditor extends DefaultCellEditor {
        private final JPanel panel;
        private final JButton btn;
        private int currentRow;
        private final DefaultTableModel model;
        private final JPanel pagePanel;

        RestockOnlyEditor(JCheckBox cb, DefaultTableModel model, JPanel pagePanel) {
            super(cb);
            this.model = model;
            this.pagePanel = pagePanel;
            setClickCountToStart(1);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 7));
            panel.setOpaque(true);
            btn = UIKit.smallBtn("Restock", UIKit.ACCENT);
            panel.add(btn);
            btn.addActionListener(e -> {
                fireEditingStopped();
                List<DataStore.Product> prods = ds.getProducts();
                if (currentRow >= 0 && currentRow < prods.size())
                    showRestockDialog(prods.get(currentRow), model, pagePanel);
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.currentRow = row;
            panel.setBackground(UIKit.CARD_BG);
            return panel;
        }

        public Object getCellEditorValue() { return "Restock"; }
    }

    private void showRestockDialog(DataStore.Product pr, DefaultTableModel model, JPanel page) {
        JDialog d = new JDialog(this, "Restock — " + pr.brand, true);
        d.setSize(380, 220);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JTextField addFilled = UIKit.formField("0");
        JTextField addEmpty  = UIKit.formField("0");
        form.add(UIKit.formRow("Add Filled Cylinders:", addFilled));
        form.add(Box.createVerticalStrut(12));
        form.add(UIKit.formRow("Add Empty Cylinders:", addEmpty));

        JButton confirm = UIKit.accentBtn("Confirm Restock");
        confirm.addActionListener(ev -> {
            try { pr.filled += Integer.parseInt(addFilled.getText().trim()); } catch (Exception ignored) {}
            try { pr.empty  += Integer.parseInt(addEmpty.getText().trim());  } catch (Exception ignored) {}
            ds.updateProduct(pr);
            ds.logActivity(currentAdmin.username, "Restock", pr.brand + " +" + addFilled.getText());
            d.dispose();
            SwingUtilities.invokeLater(() -> loadPage("Inventory"));
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancel = UIKit.outlineBtn("Cancel");
        cancel.addActionListener(ev -> d.dispose());
        btns.add(cancel);
        btns.add(confirm);

        d.add(form, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Orders ──────────────────────────────────────────────────
    private JScrollPane pageOrders() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setPreferredSize(new Dimension(0, 50));

        JTextField search   = UIKit.searchField("Search orders...");
        JComboBox<String> statusFilter = UIKit.combo("All", "Pending", "Out for Delivery", "Delivered", "Cancelled");
        JButton newOrderBtn = UIKit.accentBtn("+ New Order");

        toolbar.add(search);
        JLabel statusLbl = new JLabel("Status:");
        statusLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLbl.setForeground(UIKit.TEXT_MID);
        toolbar.add(statusLbl);
        toolbar.add(statusFilter);
        toolbar.add(newOrderBtn);
        p.add(toolbar, BorderLayout.NORTH);

        DefaultTableModel model = buildOrderModel("All", "");
        JTable tbl = new JTable(model) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(7).setCellRenderer(UIKit.statusRenderer());
        tbl.getColumnModel().getColumn(8).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(8).setCellRenderer(
            UIKit.actionRenderer("Edit", UIKit.ACCENT, "Cancel", UIKit.ACCENT4));

        tbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != 8) return;
                String orderId = model.getValueAt(row, 0).toString();
                DataStore.Order order = findOrderById(orderId);
                if (order == null) return;
                java.awt.Rectangle cellRect = tbl.getCellRect(row, col, false);
                boolean leftHalf = (e.getX() - cellRect.x) < (cellRect.width / 2);
                if (leftHalf) {
                    showOrderDialog(order, model, tbl);
                } else {
                    if (order.status.equals("Delivered") || order.status.equals("Cancelled")) {
                        JOptionPane.showMessageDialog(AdminDashboard.this,
                            "Cannot cancel a " + order.status + " order.", "Info", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                        "Cancel order " + order.id + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (order.riderId > 0) ds.freeRider(order.riderId);
                        order.status = "Cancelled";
                        order.riderId = 0;
                        ds.updateOrder(order);
                        ds.logActivity(currentAdmin.username, "Cancel Order", order.id);
                        refreshOrderTable(model, "All", "");
                    }
                }
            }
        });

        ActionListener filter = e -> refreshOrderTable(model,
            statusFilter.getSelectedItem().toString(), UIKit.searchVal(search, "Search orders..."));
        statusFilter.addActionListener(filter);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filter.actionPerformed(null); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filter.actionPerformed(null); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter.actionPerformed(null); }
        });
        newOrderBtn.addActionListener(e -> showOrderDialog(null, model, tbl));

        JPanel tableWrapper = UIKit.card();
        tableWrapper.setLayout(new BorderLayout());
        tableWrapper.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(tableWrapper, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private DataStore.Order findOrderById(String id) {
        for (DataStore.Order o : ds.getOrders()) if (o.id.equals(id)) return o;
        return null;
    }

    private DefaultTableModel buildOrderModel(String statusFilter, String search) {
        String[] cols = {"Order #", "Customer", "Address", "Brand", "Size", "Qty", "Total", "Status", "Actions"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshOrderRows(m, statusFilter, search);
        return m;
    }

    private void refreshOrderRows(DefaultTableModel m, String statusFilter, String search) {
        m.setRowCount(0);
        List<DataStore.Order> all = ds.getOrders();
        for (int i = all.size() - 1; i >= 0; i--) {
            DataStore.Order o = all.get(i);
            boolean statusOk = statusFilter.equals("All") || o.status.equals(statusFilter);
            boolean searchOk = search.isEmpty()
                || o.id.toLowerCase().contains(search.toLowerCase())
                || o.customerName.toLowerCase().contains(search.toLowerCase());
            if (statusOk && searchOk)
                m.addRow(new Object[]{o.id, o.customerName, o.address, o.brand, o.size, o.qty,
                    UIKit.peso(o.total), o.status, ""});
        }
    }

    private void refreshOrderTable(DefaultTableModel m, String sf, String q) { refreshOrderRows(m, sf, q); }

    private void showOrderDialog(DataStore.Order existing, DefaultTableModel model, JTable tbl) {
        boolean isNew = (existing == null);
        JDialog d = new JDialog(this, isNew ? "New Order" : "Edit Order — " + existing.id, true);
        d.setSize(520, 620);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        List<DataStore.RegularCustomer> allCustomers = ds.getCustomers();
        String placeholder = "-- Select Saved Customer (optional) --";
        String[] custNames = new String[allCustomers.size() + 1];
        custNames[0] = placeholder;
        for (int i = 0; i < allCustomers.size(); i++) custNames[i + 1] = allCustomers.get(i).name;

        JComboBox<String> custDropdown = UIKit.combo(custNames);
        JTextField nameF = UIKit.formField(isNew ? "" : existing.customerName);
        JTextField addrF = UIKit.formField(isNew ? "" : existing.address);

        if (!isNew) {
            for (int i = 1; i < custNames.length; i++) {
                if (custNames[i].equals(existing.customerName)) { custDropdown.setSelectedIndex(i); break; }
            }
        }

        custDropdown.addActionListener(ev -> {
            int sel = custDropdown.getSelectedIndex();
            if (sel <= 0) return;
            DataStore.RegularCustomer rc = allCustomers.get(sel - 1);
            nameF.setText(rc.name);
            addrF.setText(rc.address);
        });

        JComboBox<String> brandC  = UIKit.combo(DataStore.BRANDS);
        JComboBox<String> sizeC   = UIKit.combo(DataStore.SIZES);
        JTextField qtyF           = UIKit.formField(isNew ? "1" : String.valueOf(existing.qty));
        JComboBox<String> statusC = UIKit.combo(DataStore.ORDER_STATUSES);
        JComboBox<String> payC    = UIKit.combo(DataStore.PAYMENT_METHODS);
        JComboBox<String> typeC   = UIKit.combo(DataStore.DELIVERY_TYPES);

        JLabel totalLbl = new JLabel(isNew ? UIKit.peso(0) : UIKit.peso(existing.total));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        totalLbl.setForeground(UIKit.ACCENT);

        JLabel feeLbl = new JLabel(isNew ? UIKit.peso(ds.getDeliveryFee()) : UIKit.peso(existing.deliveryFee));
        feeLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        feeLbl.setForeground(UIKit.TEXT_MID);

        if (!isNew) {
            brandC.setSelectedItem(existing.brand);
            sizeC.setSelectedItem(existing.size);
            statusC.setSelectedItem(existing.status);
            payC.setSelectedItem(existing.paymentMethod);
            typeC.setSelectedItem(existing.deliveryType);
        }

        Runnable updateTotal = () -> {
            try {
                boolean selfPickup = typeC.getSelectedItem().toString().equals("Self-Pickup");
                double fee = selfPickup ? 0.0 : ds.getDeliveryFee();
                feeLbl.setText(selfPickup ? "PHP 0 (Self-Pickup)" : UIKit.peso(fee));
                String brand = brandC.getSelectedItem().toString();
                double price = ds.getPrices().getOrDefault(brand, 0.0);
                int qty = Integer.parseInt(qtyF.getText().trim());
                totalLbl.setText(UIKit.peso(qty * price + fee));
            } catch (Exception ignored) {}
        };

        typeC.addActionListener(ev -> updateTotal.run());
        brandC.addActionListener(ev -> updateTotal.run());
        qtyF.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateTotal.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateTotal.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotal.run(); }
        });
        updateTotal.run();

        // Customer section header
        JLabel custSectionLbl = new JLabel("CUSTOMER INFORMATION");
        custSectionLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        custSectionLbl.setForeground(UIKit.ACCENT);
        custSectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel custDropRow = buildLabeledRow("Saved Customer:", custDropdown);
        JLabel hintLbl = new JLabel("Or enter a new customer name and address:");
        hintLbl.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hintLbl.setForeground(UIKit.TEXT_MID);

        form.add(custSectionLbl);            form.add(Box.createVerticalStrut(8));
        form.add(custDropRow);               form.add(Box.createVerticalStrut(4));
        form.add(hintLbl);                   form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Customer Name:", nameF));   form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Address:", addrF));         form.add(Box.createVerticalStrut(14));

        JLabel orderSectionLbl = new JLabel("ORDER DETAILS");
        orderSectionLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        orderSectionLbl.setForeground(UIKit.ACCENT);
        orderSectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(orderSectionLbl);           form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("LPG Brand:", brandC));      form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Size:", sizeC));            form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Quantity:", qtyF));         form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Order Type:", typeC));      form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Status:", statusC));        form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Payment Method:", payC));   form.add(Box.createVerticalStrut(14));

        JLabel priceSectionLbl = new JLabel("PRICING");
        priceSectionLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        priceSectionLbl.setForeground(UIKit.ACCENT);
        priceSectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(priceSectionLbl);           form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Delivery Fee:", feeLbl));   form.add(Box.createVerticalStrut(4));
        form.add(UIKit.formRow("Computed Total:", totalLbl));

        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton save = UIKit.accentBtn(isNew ? "Create Order" : "Save Changes");
        save.addActionListener(ev -> {
            String name = nameF.getText().trim();
            String addr = addrF.getText().trim();
            String brand = brandC.getSelectedItem().toString();
            String size  = sizeC.getSelectedItem().toString();
            String status = statusC.getSelectedItem().toString();
            String pay  = payC.getSelectedItem().toString();
            String type = typeC.getSelectedItem().toString();
            boolean selfPickup = type.equals("Self-Pickup");
            double fee = selfPickup ? 0.0 : ds.getDeliveryFee();

            if (name.isEmpty() || addr.isEmpty()) { errLbl.setText("Name and address required."); return; }
            int qty;
            try { qty = Integer.parseInt(qtyF.getText().trim()); if (qty <= 0) throw new Exception(); }
            catch (Exception ex) { errLbl.setText("Invalid quantity."); return; }

            DataStore.Product pr = ds.getProduct(brand);
            if (pr != null && pr.filled < qty) { errLbl.setText("Not enough stock. Available: " + pr.filled); return; }

            double price = ds.getPrices().getOrDefault(brand, 0.0);
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

            if (!ds.customerExists(name)) {
                DataStore.RegularCustomer newCust = new DataStore.RegularCustomer(name, addr);
                ds.addCustomer(newCust);
                ds.logActivity(currentAdmin.username, "Auto-Add Customer", name);
            }

            if (isNew) {
                String oid = ds.nextOrderId();
                DataStore.Order o = new DataStore.Order(oid, name, addr, brand, size, qty, price, fee, status, today);
                o.paymentMethod = pay;
                o.deliveryType  = type;
                if (status.equals("Delivered") && selfPickup) {
                    o.paymentStatus = "Paid";
                    ds.insertOrder(o, currentAdmin.userId);
                    d.dispose();
                    showSelfPickupPaymentDialog(o, pr, true);
                    return;
                }
                o.paymentStatus = "Unpaid";
                ds.insertOrder(o, currentAdmin.userId);
                if (status.equals("Delivered")) {
                    DataStore.Transaction txn = new DataStore.Transaction(ds.nextTxnId(), oid, name, o.total, pay, today);
                    txn.amountPaid = o.total; txn.changeAmount = 0;
                    ds.insertTransaction(txn, currentAdmin.userId);
                    if (pr != null) ds.insertTransactionItem(txn.dbId, pr.productId, qty, price);
                    ds.autoReleaseCylinders(o, qty);
                    showReceiptDialog(o, pay, o.total, 0);
                }
                ds.logActivity(currentAdmin.username, "Create Order", oid + " — " + brand);
            } else {
                boolean wasDelivered = existing.status.equals("Delivered");
                if (existing.status.equals("Out for Delivery") && !status.equals("Out for Delivery") && existing.riderId > 0)
                    ds.freeRider(existing.riderId);
                existing.customerName = name; existing.address = addr;
                existing.brand = brand; existing.size = size; existing.qty = qty;
                existing.pricePerUnit = price; existing.deliveryFee = fee;
                existing.total = qty * price + fee;
                existing.status = status; existing.paymentMethod = pay; existing.deliveryType = type;
                ds.updateOrder(existing);
                if (!wasDelivered && status.equals("Delivered")) {
                    if (selfPickup) { d.dispose(); showSelfPickupPaymentDialog(existing, pr, false); return; }
                    DataStore.Transaction txn = new DataStore.Transaction(ds.nextTxnId(), existing.id, name, existing.total, pay, today);
                    txn.amountPaid = existing.total; txn.changeAmount = 0;
                    ds.insertTransaction(txn, currentAdmin.userId);
                    if (pr != null) {
                        ds.insertTransactionItem(txn.dbId, pr.productId, qty, price);
                        ds.autoReleaseCylinders(existing, qty);
                    }
                    if (existing.riderId > 0) ds.freeRider(existing.riderId);
                    showReceiptDialog(existing, pay, existing.total, 0);
                }
                ds.logActivity(currentAdmin.username, "Edit Order", existing.id);
            }
            refreshOrderTable(model, "All", "");
            d.dispose();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancel = UIKit.outlineBtn("Cancel");
        cancel.addActionListener(ev -> d.dispose());
        btns.add(cancel);
        btns.add(save);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(UIKit.CARD_BG);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(UIKit.CARD_BG);
        errLbl.setBorder(BorderFactory.createEmptyBorder(4, 24, 0, 0));
        south.add(errLbl, BorderLayout.NORTH);
        south.add(btns, BorderLayout.SOUTH);

        d.add(formScroll, BorderLayout.CENTER);
        d.add(south, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private JPanel buildLabeledRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(UIKit.TEXT_MID);
        lbl.setPreferredSize(new Dimension(170, 0));
        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    // ─── Self-Pickup Payment Dialog ───────────────────────────────
    private void showSelfPickupPaymentDialog(DataStore.Order order, DataStore.Product pr, boolean isNewlyInserted) {
        JDialog d = new JDialog(this, "Self-Pickup Payment — " + order.id, true);
        d.setSize(450, 360);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JLabel totalLbl = new JLabel(UIKit.peso(order.total));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLbl.setForeground(UIKit.ACCENT);

        JComboBox<String> payC = UIKit.combo(DataStore.PAYMENT_METHODS);
        payC.setSelectedItem(order.paymentMethod != null ? order.paymentMethod : "Cash");

        JTextField amountPaidF = UIKit.formField(String.valueOf((long) order.total));
        JLabel changeLabel = new JLabel(UIKit.peso(0));
        changeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        changeLabel.setForeground(UIKit.ACCENT2);

        JPanel amountRow = UIKit.formRow("Amount Paid (PHP):", amountPaidF);
        JPanel changeRow = UIKit.formRow("Change:", changeLabel);
        boolean initCash = payC.getSelectedItem().toString().equals("Cash");
        amountRow.setVisible(initCash);
        changeRow.setVisible(initCash);

        Runnable updateChange = () -> {
            boolean cash = payC.getSelectedItem().toString().equals("Cash");
            amountRow.setVisible(cash);
            changeRow.setVisible(cash);
            if (cash) {
                try {
                    double paid = Double.parseDouble(amountPaidF.getText().trim());
                    double chg  = paid - order.total;
                    if (chg >= 0) { changeLabel.setForeground(UIKit.ACCENT2); changeLabel.setText(UIKit.peso(chg)); }
                    else           { changeLabel.setForeground(UIKit.ACCENT4); changeLabel.setText("⚠ Insufficient amount"); }
                } catch (Exception ex) { changeLabel.setText("—"); }
            }
            d.revalidate(); d.repaint();
        };
        payC.addActionListener(ev -> updateChange.run());
        amountPaidF.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateChange.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateChange.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateChange.run(); }
        });

        JComboBox<String> payStatusC = UIKit.combo(DataStore.PAYMENT_STATUSES);
        payStatusC.setSelectedItem("Paid");
        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));

        form.add(UIKit.formRow("Order Total:", totalLbl));       form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Payment Method:", payC));        form.add(Box.createVerticalStrut(10));
        form.add(amountRow);                                     form.add(Box.createVerticalStrut(6));
        form.add(changeRow);                                     form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Payment Status:", payStatusC));  form.add(Box.createVerticalStrut(10));
        form.add(errLbl);

        JButton confirmBtn = UIKit.accentBtn("Confirm & Complete");
        confirmBtn.addActionListener(ev -> {
            String pay  = payC.getSelectedItem().toString();
            String pSt  = payStatusC.getSelectedItem().toString();
            boolean cash = pay.equals("Cash");
            double paid = order.total, change = 0;
            if (cash) {
                try { paid = Double.parseDouble(amountPaidF.getText().trim()); }
                catch (Exception ex) { errLbl.setText("Enter a valid amount paid."); return; }
                if (paid < order.total) { errLbl.setText("Amount paid cannot be less than the total."); return; }
                change = paid - order.total;
            }
            if (cash && change > 0)
                JOptionPane.showMessageDialog(d, "Change to return: " + UIKit.peso(change), "Change", JOptionPane.INFORMATION_MESSAGE);

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            order.status = "Delivered"; order.paymentMethod = pay; order.paymentStatus = pSt; order.deliveryFee = 0;
            ds.updateOrder(order);
            DataStore.Transaction txn = new DataStore.Transaction(ds.nextTxnId(), order.id, order.customerName, order.total, pay, today);
            txn.amountPaid = paid; txn.changeAmount = change;
            ds.insertTransaction(txn, currentAdmin.userId);
            if (pr != null) ds.insertTransactionItem(txn.dbId, pr.productId, order.qty, order.pricePerUnit);
            if (isNewlyInserted) ds.autoReleaseCylinders(order, order.qty);
            ds.logActivity(currentAdmin.username, "Self-Pickup Complete", order.id + " — " + pay);
            d.dispose();
            showReceiptDialog(order, pay, paid, change);
            SwingUtilities.invokeLater(() -> loadPage("Orders"));
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancelBtn = UIKit.outlineBtn("Cancel");
        cancelBtn.addActionListener(ev -> {
            if (isNewlyInserted) { order.status = "Pending"; order.paymentStatus = "Unpaid"; ds.updateOrder(order); }
            d.dispose();
            SwingUtilities.invokeLater(() -> loadPage("Orders"));
        });
        btns.add(cancelBtn);
        btns.add(confirmBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Receipt dialog ───────────────────────────────────────────
    private void showReceiptDialog(DataStore.Order o, String paymentMethod, double amountPaid, double change) {
        JDialog d = new JDialog(this, "Receipt — " + o.id, true);
        d.setSize(440, 580);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel receipt = new JPanel();
        receipt.setLayout(new BoxLayout(receipt, BoxLayout.Y_AXIS));
        receipt.setBackground(Color.WHITE);
        receipt.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));

        // Header
        JLabel bizName = new JLabel(ds.getBusinessName(), SwingConstants.CENTER);
        bizName.setFont(new Font("SansSerif", Font.BOLD, 20));
        bizName.setForeground(UIKit.ACCENT);
        bizName.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(bizName);

        JLabel bizAddr = new JLabel(ds.getBusinessAddress(), SwingConstants.CENTER);
        bizAddr.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bizAddr.setForeground(UIKit.TEXT_MID);
        bizAddr.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(bizAddr);

        JLabel bizTel = new JLabel(ds.getContactNo(), SwingConstants.CENTER);
        bizTel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bizTel.setForeground(UIKit.TEXT_MID);
        bizTel.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(bizTel);

        receipt.add(Box.createVerticalStrut(14));
        receipt.add(receiptDivider());
        receipt.add(Box.createVerticalStrut(14));

        receipt.add(receiptRow("Order #:", o.id));
        receipt.add(receiptRow("Date:", o.date));
        receipt.add(receiptRow("Customer:", o.customerName));
        receipt.add(receiptRow("Address:", o.address));
        receipt.add(receiptRow("Type:", o.deliveryType));
        if (o.deliveryType.equals("Delivery"))
            receipt.add(receiptRow("Rider:", o.riderName.isEmpty() ? "—" : o.riderName));

        receipt.add(Box.createVerticalStrut(14));
        receipt.add(receiptDivider());
        receipt.add(Box.createVerticalStrut(14));

        receipt.add(receiptRow("Product:", o.brand + " (" + o.size + ")"));
        receipt.add(receiptRow("Quantity:", String.valueOf(o.qty)));
        receipt.add(receiptRow("Price/cyl:", UIKit.peso(o.pricePerUnit)));
        receipt.add(receiptRow("Delivery Fee:", o.deliveryFee == 0 ? "₱ 0 (Self-Pickup)" : UIKit.peso(o.deliveryFee)));

        receipt.add(Box.createVerticalStrut(14));
        receipt.add(receiptDivider());
        receipt.add(Box.createVerticalStrut(10));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel totLbl = new JLabel("TOTAL:");
        totLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        totLbl.setForeground(UIKit.TEXT_DARK);
        JLabel totVal = new JLabel(UIKit.peso(o.total));
        totVal.setFont(new Font("SansSerif", Font.BOLD, 16));
        totVal.setForeground(UIKit.ACCENT);
        totalRow.add(totLbl, BorderLayout.WEST);
        totalRow.add(totVal, BorderLayout.EAST);
        receipt.add(totalRow);

        receipt.add(receiptRow("Payment:", paymentMethod));
        if (paymentMethod.equals("Cash")) {
            receipt.add(receiptRow("Amount Paid:", UIKit.peso(amountPaid)));
            receipt.add(receiptRow("Change:", UIKit.peso(change)));
        }
        receipt.add(Box.createVerticalStrut(20));

        JLabel thanks = new JLabel("Thank you for your purchase!", SwingConstants.CENTER);
        thanks.setFont(new Font("SansSerif", Font.ITALIC, 13));
        thanks.setForeground(UIKit.TEXT_MID);
        thanks.setAlignmentX(Component.CENTER_ALIGNMENT);
        receipt.add(thanks);

        JScrollPane scroll = new JScrollPane(receipt);
        scroll.setBorder(null);
        d.add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        btns.setBackground(UIKit.CARD_BG);
        JButton printBtn = UIKit.accentBtn("Print");
        JButton closeBtn = UIKit.outlineBtn("Close");
        printBtn.addActionListener(ev -> {
            java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
            job.setPrintable((graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) return java.awt.print.Printable.NO_SUCH_PAGE;
                receipt.print(graphics);
                return java.awt.print.Printable.PAGE_EXISTS;
            });
            if (job.printDialog()) try { job.print(); } catch (Exception ex) { ex.printStackTrace(); }
        });
        closeBtn.addActionListener(ev -> d.dispose());
        btns.add(printBtn);
        btns.add(closeBtn);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private JSeparator receiptDivider() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(UIKit.BORDER_COLOR);
        return sep;
    }

    private JPanel receiptRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(UIKit.TEXT_MID);
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.PLAIN, 12));
        val.setForeground(UIKit.TEXT_DARK);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        return row;
    }

    // ─── Deliveries ───────────────────────────────────────────────
    private JScrollPane pageDeliveries() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 16));

        // Stat cards
        JPanel sc = new JPanel(new GridLayout(1, 3, 14, 0));
        sc.setOpaque(false);
        sc.setPreferredSize(new Dimension(0, 96));
        sc.add(UIKit.statCard("Out for Delivery", String.valueOf(ds.getOutForDeliveryCount()), UIKit.ACCENT));
        long deliveredToday = ds.getOrders().stream()
            .filter(o -> o.status.equals("Delivered") && o.date.equals(new SimpleDateFormat("yyyy-MM-dd").format(new Date())))
            .count();
        sc.add(UIKit.statCard("Delivered Today", String.valueOf(deliveredToday), UIKit.ACCENT2));
        sc.add(UIKit.statCard("Pending Orders", String.valueOf(ds.getPendingOrderCount()), UIKit.ACCENT3));
        p.add(sc, BorderLayout.NORTH);

        JPanel mainStack = new JPanel();
        mainStack.setLayout(new BoxLayout(mainStack, BoxLayout.Y_AXIS));
        mainStack.setOpaque(false);

        // Section 1: Assign Rider to Normal Order
        JPanel assignCard = buildDeliveryAssignSection();
        mainStack.add(assignCard);
        mainStack.add(Box.createVerticalStrut(14));

        // Section 2: Return Request Assignments
        JPanel assignRetCard = buildReturnAssignSection();
        mainStack.add(assignRetCard);
        mainStack.add(Box.createVerticalStrut(14));

        // Section 3: Active Deliveries Table
        JPanel delivCard = buildActiveDeliveriesTable();
        mainStack.add(delivCard);
        mainStack.add(Box.createVerticalStrut(14));

        // Section 4: Active Return Deliveries Table
        JPanel retDelivCard = buildReturnDeliveryTable();
        mainStack.add(retDelivCard);

        p.add(UIKit.scrollWrap(mainStack), BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private JPanel buildDeliveryAssignSection() {
        JPanel card = UIKit.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setPreferredSize(new Dimension(0, 160));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = UIKit.sectionTitle("Assign Rider — Normal Delivery");
        JLabel subtitle = new JLabel("Select a pending order and dispatch an available rider");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitle.setForeground(UIKit.TEXT_MID);
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        headerText.add(title);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.WEST);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        List<DataStore.Order> pendingDeliveries = ds.getOrders().stream()
            .filter(o -> o.status.equals("Pending") && o.deliveryType.equals("Delivery"))
            .collect(Collectors.toList());
        String[] orderChoices = pendingDeliveries.stream()
            .map(o -> o.id + " — " + o.customerName + " (" + o.address + ")")
            .toArray(String[]::new);
        JComboBox<String> orderCombo = UIKit.combo(orderChoices.length > 0 ? orderChoices : new String[]{"No pending deliveries"});

        List<DataStore.Rider> availRiders = ds.getAvailableRiders();
        String[] riderChoices = availRiders.stream().map(r -> r.name).toArray(String[]::new);
        JComboBox<String> riderCombo = UIKit.combo(riderChoices.length > 0 ? riderChoices : new String[]{"No available riders"});

        JLabel orderLbl = new JLabel("Pending Order:");
        orderLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        orderLbl.setForeground(UIKit.TEXT_DARK);
        JLabel riderLbl = new JLabel("Rider:");
        riderLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        riderLbl.setForeground(UIKit.TEXT_DARK);
        JButton assignBtn = UIKit.accentBtn("Assign & Dispatch");
        JLabel assignErr = new JLabel(" ");
        assignErr.setForeground(UIKit.ACCENT4);
        assignErr.setFont(new Font("SansSerif", Font.PLAIN, 11));

        gbc.gridx = 0; gbc.weightx = 0;   form.add(orderLbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; form.add(orderCombo, gbc);
        gbc.gridx = 2; gbc.weightx = 0;   form.add(riderLbl, gbc);
        gbc.gridx = 3; gbc.weightx = 0.4; form.add(riderCombo, gbc);
        gbc.gridx = 4; gbc.weightx = 0;   form.add(assignBtn, gbc);
        gbc.gridy = 1; gbc.gridx = 0; gbc.gridwidth = 5; gbc.weightx = 1.0;
        form.add(assignErr, gbc);

        assignBtn.addActionListener(e -> {
            if (pendingDeliveries.isEmpty() || availRiders.isEmpty()) {
                assignErr.setText("No pending deliveries or available riders.");
                return;
            }
            int oIdx = orderCombo.getSelectedIndex();
            int rIdx = riderCombo.getSelectedIndex();
            if (oIdx < 0 || rIdx < 0) { assignErr.setText("Please select an order and a rider."); return; }
            DataStore.Order selOrder = pendingDeliveries.get(oIdx);
            DataStore.Rider selRider = availRiders.get(rIdx);
            ds.assignRider(selOrder.id, selRider.riderId);
            ds.logActivity(currentAdmin.username, "Assign Rider", selRider.name + " → " + selOrder.id);
            JOptionPane.showMessageDialog(this,
                selRider.name + " assigned to order " + selOrder.id + ".\nStatus: Out for Delivery.",
                "Dispatched", JOptionPane.INFORMATION_MESSAGE);
            SwingUtilities.invokeLater(() -> loadPage("Deliveries"));
        });

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildReturnAssignSection() {
        List<DataStore.ReturnRequest> approvedRequests = ds.getReturnRequests().stream()
            .filter(r -> r.requestStatus.equals("Approved"))
            .collect(Collectors.toList());

        JPanel card = UIKit.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setPreferredSize(new Dimension(0, 160));
        card.add(UIKit.sectionTitle("Assign Rider — Issue/Damage Replacement"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 6, 4, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.gridy = 0;

        String[] retChoices = approvedRequests.stream()
            .map(r -> "Req #" + r.requestId + " — " + r.customerName + " (" + r.brand + ") [" + r.returnReason + "]")
            .toArray(String[]::new);
        JComboBox<String> retOrderCombo = UIKit.combo(retChoices.length > 0 ? retChoices : new String[]{"No approved requests"});

        List<DataStore.Rider> availRiders2 = ds.getAvailableRiders();
        String[] riderChoices2 = availRiders2.stream().map(r -> r.name).toArray(String[]::new);
        JComboBox<String> retRiderCombo = UIKit.combo(riderChoices2.length > 0 ? riderChoices2 : new String[]{"No available riders"});

        JLabel retOrderLbl = new JLabel("Approved Request:");
        retOrderLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        retOrderLbl.setForeground(UIKit.TEXT_DARK);
        JLabel retRiderLbl = new JLabel("Rider:");
        retRiderLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        retRiderLbl.setForeground(UIKit.TEXT_DARK);
        JButton assignRetBtn = UIKit.accentBtn("Assign & Dispatch");
        JLabel assignRetErr = new JLabel(" ");
        assignRetErr.setForeground(UIKit.ACCENT4);
        assignRetErr.setFont(new Font("SansSerif", Font.PLAIN, 11));

        gbc2.gridx = 0; gbc2.weightx = 0;   form.add(retOrderLbl, gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0; form.add(retOrderCombo, gbc2);
        gbc2.gridx = 2; gbc2.weightx = 0;   form.add(retRiderLbl, gbc2);
        gbc2.gridx = 3; gbc2.weightx = 0.4; form.add(retRiderCombo, gbc2);
        gbc2.gridx = 4; gbc2.weightx = 0;   form.add(assignRetBtn, gbc2);
        gbc2.gridy = 1; gbc2.gridx = 0; gbc2.gridwidth = 5; gbc2.weightx = 1.0;
        form.add(assignRetErr, gbc2);

        assignRetBtn.addActionListener(e -> {
            if (approvedRequests.isEmpty() || availRiders2.isEmpty()) {
                assignRetErr.setText("No approved requests or available riders.");
                return;
            }
            int rqIdx = retOrderCombo.getSelectedIndex();
            int rdIdx = retRiderCombo.getSelectedIndex();
            if (rqIdx < 0 || rdIdx < 0) { assignRetErr.setText("Please select a request and a rider."); return; }
            DataStore.ReturnRequest selReq = approvedRequests.get(rqIdx);
            DataStore.Rider selRider = availRiders2.get(rdIdx);
            ds.assignRiderToReturnRequest(selReq.requestId, selRider.riderId);
            ds.logActivity(currentAdmin.username, "Assign Rider (Return)", selRider.name + " → Req #" + selReq.requestId);
            JOptionPane.showMessageDialog(this,
                selRider.name + " assigned to Request #" + selReq.requestId + ".\n"
              + "Rider must: (1) Pick up affected cylinder, then (2) Deliver replacement.",
                "Rider Assigned", JOptionPane.INFORMATION_MESSAGE);
            SwingUtilities.invokeLater(() -> loadPage("Deliveries"));
        });

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActiveDeliveriesTable() {
        JPanel card = UIKit.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(0, 280));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        card.add(UIKit.sectionTitle("Active Normal Deliveries"), BorderLayout.NORTH);

        DefaultTableModel delivModel = buildDeliveryModel();
        JTable delivTbl = new JTable(delivModel) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(delivTbl);
        delivTbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.statusRenderer());
        delivTbl.getColumnModel().getColumn(6).setCellRenderer(UIKit.actionRenderer1("Mark Delivered", UIKit.ACCENT2));

        delivTbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = delivTbl.rowAtPoint(e.getPoint());
                int col = delivTbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != 6) return;
                String oid = delivModel.getValueAt(row, 0).toString();
                DataStore.Order order = findOrderById(oid);
                if (order == null) return;
                if (!order.status.equals("Out for Delivery")) {
                    JOptionPane.showMessageDialog(AdminDashboard.this,
                        "Only 'Out for Delivery' orders can be completed here.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                showCompleteDeliveryDialog(order);
            }
        });

        card.add(UIKit.tableScroll(delivTbl), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildReturnDeliveryTable() {
        JPanel card = UIKit.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(0, 280));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        card.add(UIKit.sectionTitle("Active Issue/Damage Replacement Deliveries"), BorderLayout.NORTH);

        DefaultTableModel retDelivModel = buildReturnDeliveryModel();
        JTable retDelivTbl = new JTable(retDelivModel) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(retDelivTbl);
        retDelivTbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.statusRenderer());
        retDelivTbl.getColumnModel().getColumn(6).setCellRenderer(new TableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String status = retDelivModel.getValueAt(row, 5).toString();
                String label = status.equals("Assigned") ? "Confirm Pickup"
                             : status.equals("PickedUp") ? "Confirm Delivered" : "—";
                Color color  = status.equals("Assigned") ? UIKit.ACCENT3
                             : status.equals("PickedUp") ? UIKit.ACCENT2 : UIKit.TEXT_MID;
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 7));
                panel.setOpaque(true);
                panel.setBackground(sel ? retDelivTbl.getSelectionBackground() :
                    (row % 2 == 0 ? UIKit.CARD_BG : new Color(0xF8FAFC)));
                if (!label.equals("—")) panel.add(UIKit.smallBtn(label, color));
                else { JLabel l = new JLabel("—"); l.setForeground(UIKit.TEXT_MID); panel.add(l); }
                return panel;
            }
        });

        retDelivTbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = retDelivTbl.rowAtPoint(e.getPoint());
                int col = retDelivTbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != 6) return;
                int reqId = (int) retDelivModel.getValueAt(row, 0);
                DataStore.ReturnRequest req = null;
                for (DataStore.ReturnRequest r : ds.getReturnRequests())
                    if (r.requestId == reqId) { req = r; break; }
                if (req == null) return;

                if (req.requestStatus.equals("Assigned")) {
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                        "Confirm that the rider has picked up the affected cylinder from " + req.customerName + "?",
                        "Confirm Pickup", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                    String err = ds.confirmPickup(req.requestId);
                    if (err != null) { JOptionPane.showMessageDialog(AdminDashboard.this, err, "Error", JOptionPane.ERROR_MESSAGE); return; }
                    ds.logActivity(currentAdmin.username, "Pickup Confirmed", "Request #" + req.requestId);
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Pickup confirmed. Next: confirm replacement delivery.", "Done", JOptionPane.INFORMATION_MESSAGE);
                    SwingUtilities.invokeLater(() -> loadPage("Deliveries"));

                } else if (req.requestStatus.equals("PickedUp")) {
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                        "Confirm replacement cylinder delivered to " + req.customerName + "?",
                        "Confirm Delivery", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                    String err = ds.confirmReplacementDelivery(req.requestId, currentAdmin.userId);
                    if (err != null) { JOptionPane.showMessageDialog(AdminDashboard.this, err, "Error", JOptionPane.ERROR_MESSAGE); return; }
                    ds.logActivity(currentAdmin.username, "Replacement Delivered", "Request #" + req.requestId);
                    JOptionPane.showMessageDialog(AdminDashboard.this,
                        "Replacement delivered. Stock updated.\nInspect retrieved cylinder in Cylinders module.", "Done", JOptionPane.INFORMATION_MESSAGE);
                    SwingUtilities.invokeLater(() -> loadPage("Deliveries"));
                }
            }
        });

        card.add(UIKit.tableScroll(retDelivTbl), BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel buildDeliveryModel() {
        String[] cols = {"Order #", "Customer", "Address", "Brand", "Rider", "Status", "Action"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.Order o : ds.getOrders())
            if ((o.status.equals("Pending") || o.status.equals("Out for Delivery")) && o.deliveryType.equals("Delivery"))
                m.addRow(new Object[]{o.id, o.customerName, o.address, o.brand,
                    o.riderName.isEmpty() ? "—" : o.riderName, o.status, ""});
        return m;
    }

    private DefaultTableModel buildReturnDeliveryModel() {
        String[] cols = {"Req #", "Customer", "Brand", "Rider", "Return Reason", "Status", "Action"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.ReturnRequest r : ds.getReturnRequests()) {
            String s = r.requestStatus;
            if (s.equals("Assigned") || s.equals("PickedUp")) {
                String displayReason = "Other".equals(r.returnReason) && r.otherReason != null && !r.otherReason.isEmpty()
                    ? "Other: " + r.otherReason : r.returnReason;
                m.addRow(new Object[]{r.requestId, r.customerName, r.brand,
                    r.riderName.isEmpty() ? "—" : r.riderName, displayReason, s, ""});
            }
        }
        return m;
    }

    private void showCompleteDeliveryDialog(DataStore.Order order) {
        JDialog d = new JDialog(this, "Complete Delivery — " + order.id, true);
        d.setSize(450, 360);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JLabel totalLbl = new JLabel(UIKit.peso(order.total));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLbl.setForeground(UIKit.ACCENT);

        JComboBox<String> payC = UIKit.combo(DataStore.PAYMENT_METHODS);
        payC.setSelectedItem(order.paymentMethod != null ? order.paymentMethod : "Cash");

        JTextField amountPaidF = UIKit.formField(String.valueOf((long) order.total));
        JLabel changeLabel = new JLabel(UIKit.peso(0));
        changeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        changeLabel.setForeground(UIKit.ACCENT2);

        JPanel amountRow = UIKit.formRow("Amount Paid (PHP):", amountPaidF);
        JPanel changeRow = UIKit.formRow("Change:", changeLabel);
        amountRow.setVisible(payC.getSelectedItem().toString().equals("Cash"));
        changeRow.setVisible(payC.getSelectedItem().toString().equals("Cash"));

        Runnable updateChange = () -> {
            boolean cash = payC.getSelectedItem().toString().equals("Cash");
            amountRow.setVisible(cash);
            changeRow.setVisible(cash);
            if (cash) {
                try {
                    double paid = Double.parseDouble(amountPaidF.getText().trim());
                    double chg  = paid - order.total;
                    if (chg >= 0) { changeLabel.setForeground(UIKit.ACCENT2); changeLabel.setText(UIKit.peso(chg)); }
                    else           { changeLabel.setForeground(UIKit.ACCENT4); changeLabel.setText("⚠ Insufficient amount"); }
                } catch (Exception ex) { changeLabel.setText("—"); }
            }
            d.revalidate(); d.repaint();
        };
        payC.addActionListener(ev -> updateChange.run());
        amountPaidF.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateChange.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateChange.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateChange.run(); }
        });

        JComboBox<String> payStatusC = UIKit.combo(DataStore.PAYMENT_STATUSES);
        payStatusC.setSelectedItem("Paid");
        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));

        form.add(UIKit.formRow("Order Total:", totalLbl));       form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Payment Method:", payC));        form.add(Box.createVerticalStrut(10));
        form.add(amountRow);                                     form.add(Box.createVerticalStrut(6));
        form.add(changeRow);                                     form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Payment Status:", payStatusC));  form.add(Box.createVerticalStrut(10));
        form.add(errLbl);

        JButton confirmBtn = UIKit.accentBtn("Confirm Delivery");
        confirmBtn.addActionListener(ev -> {
            String pay  = payC.getSelectedItem().toString();
            String pSt  = payStatusC.getSelectedItem().toString();
            boolean cash = pay.equals("Cash");
            double paid = order.total, change = 0;
            if (cash) {
                try { paid = Double.parseDouble(amountPaidF.getText().trim()); }
                catch (Exception ex) { errLbl.setText("Enter a valid amount paid."); return; }
                if (paid < order.total) { errLbl.setText("Amount paid cannot be less than the total."); return; }
                change = paid - order.total;
            }
            if (cash && change > 0)
                JOptionPane.showMessageDialog(d, "Change to return: " + UIKit.peso(change), "Change", JOptionPane.INFORMATION_MESSAGE);

            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            order.status = "Delivered"; order.paymentMethod = pay; order.paymentStatus = pSt;
            ds.updateOrder(order);

            DataStore.Transaction txn = new DataStore.Transaction(ds.nextTxnId(), order.id, order.customerName, order.total, pay, today);
            txn.amountPaid = paid; txn.changeAmount = change;
            ds.insertTransaction(txn, currentAdmin.userId);

            DataStore.Product pr = ds.getProduct(order.brand);
            if (pr != null) {
                ds.insertTransactionItem(txn.dbId, pr.productId, order.qty, order.pricePerUnit);
                ds.autoReleaseCylinders(order, order.qty);
            }
            if (order.riderId > 0) ds.freeRider(order.riderId);
            ds.logActivity(currentAdmin.username, "Delivery Completed", order.id + " — " + pay);
            d.dispose();
            showReceiptDialog(order, pay, paid, change);
            SwingUtilities.invokeLater(() -> loadPage("Deliveries"));
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancelBtn = UIKit.outlineBtn("Cancel");
        cancelBtn.addActionListener(ev -> d.dispose());
        btns.add(cancelBtn);
        btns.add(confirmBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Sales ───────────────────────────────────────────────────
    private JScrollPane pageSales() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 18));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        JPanel sc = new JPanel(new GridLayout(1, 3, 14, 0));
        sc.setOpaque(false);
        sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        sc.setPreferredSize(new Dimension(100, 110));
        sc.add(UIKit.statCard("Today's Revenue",     UIKit.peso(ds.getTodayRevenue()),        UIKit.ACCENT));
        sc.add(UIKit.statCard("Units Sold Today",     String.valueOf(ds.getTodayUnitsSold()), UIKit.ACCENT2));
        sc.add(UIKit.statCard("Transactions Today",   String.valueOf(ds.getTodayTransactionCount()), UIKit.ACCENT3));
        topSection.add(sc);
        topSection.add(Box.createVerticalStrut(16));

        JPanel chartCard = buildChartCard("Revenue Trend", false);
        chartCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        chartCard.setPreferredSize(new Dimension(100, 250));
        topSection.add(chartCard);
        topSection.add(Box.createVerticalStrut(16));
        p.add(topSection, BorderLayout.NORTH);

        // Transactions table
        JPanel tableCard = UIKit.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        tableTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableTop.add(UIKit.sectionTitle("All Transactions"), BorderLayout.WEST);

        JButton exportPDF = UIKit.accentBtn("Export PDF");
        exportPDF.setPreferredSize(new Dimension(120, 34));
        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        exportRow.setOpaque(false);
        exportRow.add(exportPDF);
        tableTop.add(exportRow, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        String[] cols = {"Txn #", "Order #", "Customer", "Amount", "Payment", "Date"};
        List<DataStore.Transaction> txns = ds.getTransactions();
        Object[][] rows = new Object[txns.size()][6];
        for (int i = 0; i < txns.size(); i++) {
            DataStore.Transaction t = txns.get(txns.size() - 1 - i);
            rows[i] = new Object[]{t.id, t.orderId, t.customerName, UIKit.peso(t.amount), t.paymentMethod, t.date};
        }
        JTable tbl = new JTable(rows, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tableCard.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);

        exportPDF.addActionListener(e -> {
            ds.logActivity(currentAdmin.username, "Export PDF", "Daily sales report");
            ExportHelper.exportPDF(this, ds.getTransactionsBetween(
                new SimpleDateFormat("yyyy-MM-dd").format(new Date()),
                new SimpleDateFormat("yyyy-MM-dd").format(new Date())),
                "Daily Sales Report — " + new SimpleDateFormat("MMM dd, yyyy").format(new Date()));
        });

        p.add(tableCard, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    // ─── Cylinders ───────────────────────────────────────────────
    private JScrollPane pageCylinders() {
        JPanel p = UIKit.padded();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        List<DataStore.CylinderLog> cyls = ds.getCylinders();
        long withCustomer    = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_WITH_CUSTOMER)).count();
        long successReturned = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_AVAILABLE)).count();
        long underInspection = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_UNDER_INSPECTION)).count();
        long forRepair       = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_FOR_REPAIR)).count();

        JPanel sc = new JPanel(new GridLayout(1, 4, 14, 0));
        sc.setOpaque(false);
        sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        sc.setPreferredSize(new Dimension(100, 110));
        sc.add(UIKit.statCard("With Customers",        String.valueOf(withCustomer),    UIKit.ACCENT));
        sc.add(UIKit.statCard("Successfully Returned", String.valueOf(successReturned), UIKit.ACCENT2));
        sc.add(UIKit.statCard("Under Inspection",      String.valueOf(underInspection), UIKit.ACCENT3));
        sc.add(UIKit.statCard("For Repair",            String.valueOf(forRepair),       UIKit.ACCENT4));
        p.add(sc);
        p.add(Box.createVerticalStrut(16));

        JPanel tableCard = UIKit.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 520));
        tableCard.setPreferredSize(new Dimension(100, 520));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel tableTop = new JPanel(new BorderLayout(10, 0));
        tableTop.setOpaque(false);
        tableTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableTop.add(UIKit.sectionTitle("Cylinder Tracking"), BorderLayout.WEST);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRight.setOpaque(false);
        JTextField cylSearch = UIKit.searchField("Search cylinder / customer...");
        cylSearch.setPreferredSize(new Dimension(240, 36));
        JButton logReturnBtn = UIKit.accentBtn("Log Empty Return");
        topRight.add(cylSearch);
        topRight.add(logReturnBtn);
        tableTop.add(topRight, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        DefaultTableModel model = buildCylModel();
        JTable tbl = new JTable(model) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
            private final TableCellRenderer defaultRenderer = UIKit.statusRenderer();
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                String display = DataStore.CYL_AVAILABLE.equals(value) ? "Successfully Returned" : String.valueOf(value);
                return defaultRenderer.getTableCellRendererComponent(table, display, isSelected, hasFocus, row, column);
            }
        });

        cylSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterCylinders(cylSearch, model); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterCylinders(cylSearch, model); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterCylinders(cylSearch, model); }
        });

        logReturnBtn.addActionListener(e -> showLogEmptyReturnDialog(model));
        tableCard.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(tableCard);

        // Inspection panel
        List<DataStore.CylinderLog> pendingInspection = cyls.stream()
            .filter(c -> c.status.equals(DataStore.CYL_UNDER_INSPECTION))
            .collect(Collectors.toList());

        if (!pendingInspection.isEmpty()) {
            p.add(Box.createVerticalStrut(16));
            JPanel inspCard = UIKit.card();
            inspCard.setLayout(new BorderLayout());
            inspCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
            inspCard.setPreferredSize(new Dimension(100, 300));
            inspCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

            JLabel inspTitle = UIKit.sectionTitle("⚠  Cylinders Awaiting Inspection (" + pendingInspection.size() + ")");
            inspTitle.setForeground(UIKit.ACCENT3);
            inspCard.add(inspTitle, BorderLayout.NORTH);

            String[] iCols = {"Cylinder ID", "Brand", "Released To", "Date Retrieved", "Action"};
            DefaultTableModel inspModel = new DefaultTableModel(iCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
            for (DataStore.CylinderLog cl : pendingInspection)
                inspModel.addRow(new Object[]{cl.cylinderId, cl.brand, cl.releasedTo, cl.dateReturned, "Inspect"});

            JTable inspTbl = new JTable(inspModel) { public boolean isCellEditable(int r, int c) { return false; } };
            UIKit.styleTable(inspTbl);
            inspTbl.getColumnModel().getColumn(4).setCellRenderer(UIKit.actionRenderer1("Inspect", UIKit.ACCENT5));

            inspTbl.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int row = inspTbl.rowAtPoint(e.getPoint());
                    int col = inspTbl.columnAtPoint(e.getPoint());
                    if (row < 0 || col != 4) return;
                    String cylId = inspModel.getValueAt(row, 0).toString();
                    showInspectCylinderDialog(cylId, inspModel, model);
                }
            });
            inspCard.add(UIKit.tableScroll(inspTbl), BorderLayout.CENTER);
            p.add(inspCard);
        }

        return UIKit.scrollWrap(p);
    }

    private DefaultTableModel buildCylModel() {
        String[] cols = {"Cylinder ID", "Brand", "Released To", "Date Released", "Date Returned", "Status"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.CylinderLog c : ds.getCylinders())
            m.addRow(new Object[]{c.cylinderId, c.brand, c.releasedTo, c.dateReleased, c.dateReturned, c.status});
        return m;
    }

    private void filterCylinders(JTextField search, DefaultTableModel model) {
        String q = UIKit.searchVal(search, "Search cylinder / customer...").toLowerCase();
        model.setRowCount(0);
        for (DataStore.CylinderLog c : ds.getCylinders())
            if (q.isEmpty() || c.cylinderId.toLowerCase().contains(q)
                    || c.releasedTo.toLowerCase().contains(q) || c.brand.toLowerCase().contains(q))
                model.addRow(new Object[]{c.cylinderId, c.brand, c.releasedTo, c.dateReleased, c.dateReturned, c.status});
    }

    private void showLogEmptyReturnDialog(DefaultTableModel cylModel) {
        List<DataStore.CylinderLog> eligible = ds.getCylinders().stream()
            .filter(c -> c.status.equals(DataStore.CYL_WITH_CUSTOMER))
            .collect(Collectors.toList());
        if (eligible.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No outstanding cylinders to return.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] ids = eligible.stream()
            .map(c -> c.cylinderId + " (" + c.brand + " — " + c.releasedTo + ")")
            .toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(this,
            "Select empty cylinder being returned:", "Log Empty Return",
            JOptionPane.PLAIN_MESSAGE, null, ids, ids[0]);
        if (chosen == null) return;
        String cylId = chosen.split(" ")[0];
        boolean ok = ds.markCylinderReturned(cylId);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "This cylinder cannot be returned — already back or under inspection.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ds.logActivity(currentAdmin.username, "Empty Cylinder Return", cylId);
        JOptionPane.showMessageDialog(this, "Cylinder " + cylId + " marked as Available.\nEmpty stock count updated.", "Return Logged", JOptionPane.INFORMATION_MESSAGE);
        SwingUtilities.invokeLater(() -> loadPage("Cylinders"));
    }

    private void showInspectCylinderDialog(String cylinderId, DefaultTableModel inspModel, DefaultTableModel cylModel) {
        int relatedRequestId = -1;
        for (DataStore.ReturnRequest rr : ds.getReturnRequests()) {
            if (cylinderId.equals(rr.originalCylinderId) && rr.requestStatus.equals("Delivered"))
                { relatedRequestId = rr.requestId; break; }
        }
        final int reqId = relatedRequestId;

        JDialog d = new JDialog(this, "Inspect Cylinder — " + cylinderId, true);
        d.setSize(480, 340);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JLabel idLbl = new JLabel("Cylinder: " + cylinderId);
        idLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        idLbl.setForeground(UIKit.TEXT_DARK);
        form.add(idLbl);
        form.add(Box.createVerticalStrut(14));

        JLabel infoLbl = new JLabel("Select the inspection outcome:");
        infoLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoLbl.setForeground(UIKit.TEXT_MID);
        form.add(infoLbl);
        form.add(Box.createVerticalStrut(12));

        ButtonGroup outcomeGroup = new ButtonGroup();
        JRadioButton rbAvailable = new JRadioButton("Available — Safe to refill and reuse");
        JRadioButton rbForRepair = new JRadioButton("For Repair — Needs servicing before reuse");
        JRadioButton rbDiscarded = new JRadioButton("Discarded — Permanently unusable");
        for (JRadioButton rb : new JRadioButton[]{rbAvailable, rbForRepair, rbDiscarded}) {
            rb.setFont(new Font("SansSerif", Font.PLAIN, 13));
            rb.setOpaque(false);
            rb.setForeground(UIKit.TEXT_DARK);
            rb.setFocusPainted(false);
        }
        rbAvailable.setSelected(true);
        outcomeGroup.add(rbAvailable);
        outcomeGroup.add(rbForRepair);
        outcomeGroup.add(rbDiscarded);
        form.add(rbAvailable); form.add(Box.createVerticalStrut(6));
        form.add(rbForRepair); form.add(Box.createVerticalStrut(6));
        form.add(rbDiscarded); form.add(Box.createVerticalStrut(14));

        JTextField notesF = UIKit.formField("");
        form.add(UIKit.formRow("Notes (optional):", notesF));
        form.add(Box.createVerticalStrut(10));

        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        form.add(errLbl);

        JButton confirmBtn = UIKit.accentBtn("Save Inspection");
        confirmBtn.addActionListener(ev -> {
            String outcome = rbAvailable.isSelected() ? DataStore.CYL_AVAILABLE
                           : rbForRepair.isSelected() ? DataStore.CYL_FOR_REPAIR
                           : DataStore.CYL_DISCARDED;
            String err = ds.inspectCylinder(cylinderId, outcome, notesF.getText().trim(), currentAdmin.userId, reqId);
            if (err != null) { errLbl.setText(err); return; }
            if (reqId > 0) ds.completeReturnRequest(reqId);
            ds.logActivity(currentAdmin.username, "Cylinder Inspection", cylinderId + " → " + outcome);
            d.dispose();
            JOptionPane.showMessageDialog(this,
                "Inspection recorded.\nCylinder " + cylinderId + " marked as: " + outcome
                + (DataStore.CYL_AVAILABLE.equals(outcome) ? "\nEmpty stock updated." : ""),
                "Inspection Complete", JOptionPane.INFORMATION_MESSAGE);
            SwingUtilities.invokeLater(() -> loadPage("Cylinders"));
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancelBtn = UIKit.outlineBtn("Cancel");
        cancelBtn.addActionListener(ev -> d.dispose());
        btns.add(cancelBtn);
        btns.add(confirmBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Returns ─────────────────────────────────────────────────
    private JScrollPane pageReturns() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        List<DataStore.ReturnRequest> activeRequests = ds.getActiveReturnRequests();
        long pendingRequests  = activeRequests.stream().filter(r -> r.requestStatus.equals("Pending")).count();
        long assignedRequests = activeRequests.stream()
            .filter(r -> r.requestStatus.equals("Assigned") || r.requestStatus.equals("PickedUp") || r.requestStatus.equals("Delivered"))
            .count();

        JPanel sc = new JPanel(new GridLayout(1, 3, 14, 0));
        sc.setOpaque(false);
        sc.setPreferredSize(new Dimension(0, 96));
        sc.add(UIKit.statCard("Total Issue Requests", String.valueOf(ds.getReturnRequests().size()), UIKit.ACCENT2));
        sc.add(UIKit.statCard("Pending Approval",     String.valueOf(pendingRequests),               UIKit.ACCENT3));
        sc.add(UIKit.statCard("In Progress",          String.valueOf(assignedRequests),              UIKit.ACCENT4));
        p.add(sc, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.setBackground(UIKit.CONTENT_BG);

        // Tab 1: Issue/Damage Requests
        JPanel reqTab = new JPanel(new BorderLayout(0, 10));
        reqTab.setOpaque(false);
        reqTab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel reqToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        reqToolbar.setOpaque(false);
        JButton newReqBtn = UIKit.accentBtn("+ New Issue/Damage Request");
        newReqBtn.setPreferredSize(new Dimension(240, 38));
        reqToolbar.add(newReqBtn);
        reqTab.add(reqToolbar, BorderLayout.NORTH);

        String[] reqCols = {"ID", "Order #", "Customer", "Cylinder", "Brand", "Return Reason", "Status", "Rider", "Replacement", "Date"};
        DefaultTableModel reqModel = new DefaultTableModel(reqCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshReturnRequestModel(reqModel);

        JTable reqTbl = new JTable(reqModel);
        UIKit.styleTable(reqTbl);
        reqTbl.getColumnModel().getColumn(0).setMaxWidth(50);
        reqTbl.getColumnModel().getColumn(5).setPreferredWidth(140);
        reqTbl.getColumnModel().getColumn(6).setPreferredWidth(120);
        reqTbl.getColumnModel().getColumn(6).setCellRenderer(UIKit.statusRenderer());
        reqTbl.getColumnModel().getColumn(8).setCellRenderer((table, val, sel, foc, row2, col2) -> {
            boolean issued = Boolean.TRUE.equals(val);
            JLabel lbl = new JLabel(issued ? "Yes" : "No", SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            lbl.setBackground(issued ? new Color(0xD1FAE5) : new Color(0xFEE2E2));
            lbl.setForeground(issued ? new Color(0x065F46) : new Color(0x991B1B));
            return lbl;
        });

        reqTbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() < 2) return;
                int row = reqTbl.rowAtPoint(e.getPoint());
                if (row < 0) return;
                int reqId = (int) reqModel.getValueAt(row, 0);
                DataStore.ReturnRequest req = null;
                for (DataStore.ReturnRequest r : ds.getReturnRequests())
                    if (r.requestId == reqId) { req = r; break; }
                if (req != null) showManageReturnRequestDialog(req, reqModel);
            }
        });
        newReqBtn.addActionListener(e -> showNewReturnRequestDialog(reqModel));

        JLabel reqHint = new JLabel("  Double-click a request to manage — approve, assign rider, confirm pickup/delivery, or complete.");
        reqHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        reqHint.setForeground(UIKit.TEXT_MID);

        reqTab.add(UIKit.tableScroll(reqTbl), BorderLayout.CENTER);
        reqTab.add(reqHint, BorderLayout.SOUTH);
        tabs.addTab("Issue / Damage Requests", reqTab);

        // Tab 2: Inspection Records
        tabs.addTab("Inspection Records", buildInspectionTab());

        p.add(tabs, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private JPanel buildInspectionTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        String[] cols = {"#", "Cylinder ID", "Return Req #", "Outcome", "Inspected By", "Notes", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        int i = 1;
        for (DataStore.CylinderInspection ci : ds.getInspections())
            model.addRow(new Object[]{i++, ci.cylinderId,
                ci.returnRequestId > 0 ? String.valueOf(ci.returnRequestId) : "—",
                ci.outcome, ci.inspectedBy, ci.notes != null ? ci.notes : "", ci.inspectedAt});

        JTable tbl = new JTable(model);
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setMaxWidth(40);
        tbl.getColumnModel().getColumn(3).setCellRenderer(UIKit.statusRenderer());
        tab.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        return tab;
    }

    private void refreshReturnRequestModel(DefaultTableModel model) {
        model.setRowCount(0);
        for (DataStore.ReturnRequest r : ds.getReturnRequests()) {
            String displayReason = "Other".equals(r.returnReason) && r.otherReason != null && !r.otherReason.isEmpty()
                ? "Other: " + r.otherReason : r.returnReason;
            model.addRow(new Object[]{
                r.requestId,
                r.orderId != null ? r.orderId : "—",
                r.customerName,
                r.originalCylinderId != null ? r.originalCylinderId : "—",
                r.brand, displayReason, r.requestStatus,
                r.riderName.isEmpty() ? "—" : r.riderName,
                r.replacementIssued,
                r.requestDate
            });
        }
    }

    private void showNewReturnRequestDialog(DefaultTableModel reqModel) {
        JDialog d = new JDialog(this, "New Issue / Damage Replacement Request", true);
        d.setSize(580, 580);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        List<DataStore.Order> deliveredOrders = ds.getOrders().stream()
            .filter(o -> o.status.equals("Delivered")).collect(Collectors.toList());
        String[] orderOpts = new String[deliveredOrders.size() + 1];
        orderOpts[0] = "— None / Walk-in —";
        for (int i = 0; i < deliveredOrders.size(); i++)
            orderOpts[i + 1] = deliveredOrders.get(i).id + " — " + deliveredOrders.get(i).customerName;
        JComboBox<String> orderCombo = UIKit.combo(orderOpts);
        JTextField customerF = UIKit.formField("");

        List<DataStore.CylinderLog> eligibleCylinders = ds.getCylinders().stream()
            .filter(c -> c.status.equals(DataStore.CYL_WITH_CUSTOMER))
            .collect(Collectors.toList());
        String[] cylOpts = new String[eligibleCylinders.size() + 1];
        cylOpts[0] = "— Unknown / Not tracked —";
        for (int i = 0; i < eligibleCylinders.size(); i++)
            cylOpts[i + 1] = eligibleCylinders.get(i).cylinderId
                + " (" + eligibleCylinders.get(i).brand + " — " + eligibleCylinders.get(i).releasedTo + ")";
        JComboBox<String> cylCombo = UIKit.combo(cylOpts);

        JComboBox<String> brandC  = UIKit.combo(DataStore.BRANDS);
        JComboBox<String> reasonC = UIKit.combo(DataStore.RETURN_REASONS);

        JTextField otherReasonF = UIKit.formField("");
        JPanel otherRow = UIKit.formRow("Specify Reason:", otherReasonF);
        otherRow.setVisible(false);
        reasonC.addActionListener(ev -> {
            boolean isOther = "Other".equals(reasonC.getSelectedItem());
            otherRow.setVisible(isOther);
            d.revalidate(); d.repaint();
        });

        JTextField notesF = UIKit.formField("");

        orderCombo.addActionListener(ev -> {
            int sel = orderCombo.getSelectedIndex();
            if (sel <= 0) return;
            DataStore.Order o = deliveredOrders.get(sel - 1);
            customerF.setText(o.customerName);
            brandC.setSelectedItem(o.brand);
            for (int i2 = 1; i2 < cylOpts.length; i2++) {
                if (cylOpts[i2].contains(o.customerName) && cylOpts[i2].contains(o.brand)) {
                    cylCombo.setSelectedIndex(i2); break;
                }
            }
        });

        cylCombo.addActionListener(ev -> {
            int sel = cylCombo.getSelectedIndex();
            if (sel <= 0) return;
            DataStore.CylinderLog cl = eligibleCylinders.get(sel - 1);
            if (customerF.getText().trim().isEmpty()) customerF.setText(cl.releasedTo);
            brandC.setSelectedItem(cl.brand);
        });

        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));

        form.add(buildLabeledRow("Linked Order:", orderCombo));       form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Customer Name:", customerF));         form.add(Box.createVerticalStrut(8));
        form.add(buildLabeledRow("Affected Cylinder:", cylCombo));    form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Brand:", brandC));                    form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Return Reason:", reasonC));           form.add(Box.createVerticalStrut(4));
        form.add(otherRow);                                           form.add(Box.createVerticalStrut(8));
        form.add(UIKit.formRow("Notes:", notesF));                    form.add(Box.createVerticalStrut(10));
        form.add(errLbl);

        JButton saveBtn = UIKit.accentBtn("Submit Request");
        saveBtn.addActionListener(ev -> {
            String cust   = customerF.getText().trim();
            String reason = reasonC.getSelectedItem().toString();
            String other  = otherReasonF.getText().trim();
            if (cust.isEmpty()) { errLbl.setText("Customer name is required."); return; }
            if ("Other".equals(reason) && other.isEmpty()) { errLbl.setText("Please specify the reason."); return; }

            int cSel = cylCombo.getSelectedIndex();
            int oSel = orderCombo.getSelectedIndex();

            DataStore.ReturnRequest req = new DataStore.ReturnRequest();
            req.orderId            = (oSel > 0) ? deliveredOrders.get(oSel - 1).id : null;
            req.customerName       = cust;
            req.originalCylinderId = (cSel > 0) ? eligibleCylinders.get(cSel - 1).cylinderId : null;
            req.brand              = brandC.getSelectedItem().toString();
            req.returnReason       = reason;
            req.otherReason        = "Other".equals(reason) ? other : "";
            req.requestDate        = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            req.notes              = notesF.getText().trim();

            int id = ds.insertReturnRequest(req, currentAdmin.userId);
            if (id == -2) { errLbl.setText("This cylinder already has an active issue/damage request."); return; }
            if (id < 0)   { errLbl.setText("Failed to save request. Check database connection."); return; }

            ds.logActivity(currentAdmin.username, "New Issue Request",
                "Request #" + id + " — " + req.brand + " — " + req.customerName);
            refreshReturnRequestModel(reqModel);
            d.dispose();
            JOptionPane.showMessageDialog(this,
                "Issue/damage request submitted (Request #" + id + ").\n"
              + "Next: Approve the request, then assign a rider.",
                "Request Submitted", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancelBtn = UIKit.outlineBtn("Cancel");
        cancelBtn.addActionListener(ev -> d.dispose());
        btns.add(cancelBtn);
        btns.add(saveBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void showManageReturnRequestDialog(DataStore.ReturnRequest req, DefaultTableModel reqModel) {
        JDialog d = new JDialog(this, "Manage Request #" + req.requestId + " — " + req.requestStatus, true);
        d.setSize(560, 540);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        info.setBackground(UIKit.CARD_BG);

        String displayReason = "Other".equals(req.returnReason) && req.otherReason != null && !req.otherReason.isEmpty()
            ? "Other: " + req.otherReason : req.returnReason;

        JLabel reqTitle = UIKit.sectionTitle("Request #" + req.requestId);
        reqTitle.setForeground(UIKit.ACCENT);
        info.add(reqTitle);
        info.add(Box.createVerticalStrut(10));

        info.add(infoRow("Customer:", req.customerName));
        info.add(infoRow("Brand:", req.brand));
        info.add(infoRow("Return Reason:", displayReason));
        info.add(infoRow("Linked Order:", req.orderId != null ? req.orderId : "—"));
        info.add(infoRow("Affected Cylinder:", req.originalCylinderId != null ? req.originalCylinderId : "Not tracked"));
        info.add(infoRow("Replacement Cylinder:", req.replacementCylinderId != null ? req.replacementCylinderId : "Not yet issued"));
        info.add(infoRow("Assigned Rider:", req.riderName.isEmpty() ? "—" : req.riderName));
        info.add(infoRow("Request Date:", req.requestDate));
        info.add(infoRow("Current Status:", req.requestStatus));
        info.add(Box.createVerticalStrut(20));

        // Status badge
        JLabel statusBadge = new JLabel(req.requestStatus, SwingConstants.CENTER);
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        UIKit.applyStatusColor(statusBadge, req.requestStatus);
        statusBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(statusBadge);
        info.add(Box.createVerticalStrut(16));

        // Action panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);
        String status = req.requestStatus;

        if (status.equals("Pending")) {
            JButton approveBtn = UIKit.successBtn("✓ Approve");
            approveBtn.addActionListener(ev -> {
                ds.approveReturnRequest(req.requestId);
                ds.logActivity(currentAdmin.username, "Approve Request", "Request #" + req.requestId);
                refreshReturnRequestModel(reqModel);
                d.dispose();
                JOptionPane.showMessageDialog(this, "Request approved.\nNext: assign a rider in Deliveries.", "Approved", JOptionPane.INFORMATION_MESSAGE);
            });
            JButton rejectBtn = UIKit.dangerBtn("✗ Reject");
            rejectBtn.addActionListener(ev -> {
                int c = JOptionPane.showConfirmDialog(d, "Reject this request?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) {
                    ds.rejectReturnRequest(req.requestId);
                    ds.logActivity(currentAdmin.username, "Reject Request", "Request #" + req.requestId);
                    refreshReturnRequestModel(reqModel);
                    d.dispose();
                }
            });
            actionPanel.add(approveBtn);
            actionPanel.add(rejectBtn);

        } else if (status.equals("Approved")) {
            List<DataStore.Rider> riders = ds.getAvailableRiders();
            String[] riderNames = riders.stream().map(r -> r.name).toArray(String[]::new);
            JComboBox<String> riderCombo = riders.isEmpty() ? UIKit.combo("No available riders") : UIKit.combo(riderNames);
            JLabel assignLbl = new JLabel("Assign Rider:");
            assignLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            assignLbl.setForeground(UIKit.TEXT_DARK);
            JButton assignBtn = UIKit.accentBtn("Assign & Dispatch");
            assignBtn.addActionListener(ev -> {
                if (riders.isEmpty()) { JOptionPane.showMessageDialog(d, "No available riders.", "Info", JOptionPane.WARNING_MESSAGE); return; }
                DataStore.Rider rider = riders.get(riderCombo.getSelectedIndex());
                ds.assignRiderToReturnRequest(req.requestId, rider.riderId);
                ds.logActivity(currentAdmin.username, "Assign Rider to Request", rider.name + " → #" + req.requestId);
                refreshReturnRequestModel(reqModel);
                d.dispose();
            });
            actionPanel.add(assignLbl);
            actionPanel.add(riderCombo);
            actionPanel.add(assignBtn);

        } else if (status.equals("Assigned")) {
            JButton pickupBtn = UIKit.accentBtn("✓ Confirm Pickup");
            pickupBtn.setPreferredSize(new Dimension(200, 38));
            pickupBtn.addActionListener(ev -> {
                String err = ds.confirmPickup(req.requestId);
                if (err != null) { JOptionPane.showMessageDialog(d, err, "Error", JOptionPane.ERROR_MESSAGE); return; }
                ds.logActivity(currentAdmin.username, "Pickup Confirmed", "Request #" + req.requestId);
                refreshReturnRequestModel(reqModel);
                d.dispose();
            });
            actionPanel.add(pickupBtn);

        } else if (status.equals("PickedUp")) {
            JButton deliverBtn = UIKit.accentBtn("✓ Confirm Replacement Delivered");
            deliverBtn.setPreferredSize(new Dimension(260, 38));
            deliverBtn.addActionListener(ev -> {
                String err = ds.confirmReplacementDelivery(req.requestId, currentAdmin.userId);
                if (err != null) { JOptionPane.showMessageDialog(d, err, "Error", JOptionPane.ERROR_MESSAGE); return; }
                ds.logActivity(currentAdmin.username, "Replacement Delivered", "Request #" + req.requestId);
                refreshReturnRequestModel(reqModel);
                d.dispose();
            });
            actionPanel.add(deliverBtn);

        } else if (status.equals("Delivered")) {
            JButton completeBtn = UIKit.successBtn("✓ Mark Completed");
            completeBtn.addActionListener(ev -> {
                ds.completeReturnRequest(req.requestId);
                ds.logActivity(currentAdmin.username, "Complete Request", "Request #" + req.requestId);
                refreshReturnRequestModel(reqModel);
                d.dispose();
            });
            JLabel inspHint = new JLabel("  Inspect the retrieved cylinder in Cylinders module first.");
            inspHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
            inspHint.setForeground(UIKit.TEXT_MID);
            actionPanel.add(completeBtn);
            actionPanel.add(inspHint);

        } else {
            JLabel doneLbl = new JLabel("This request is " + status + " — no further action needed.");
            doneLbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
            doneLbl.setForeground(UIKit.TEXT_MID);
            actionPanel.add(doneLbl);
        }

        info.add(actionPanel);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton closeBtn = UIKit.outlineBtn("Close");
        closeBtn.addActionListener(ev -> d.dispose());
        btns.add(closeBtn);

        JScrollPane scroll = new JScrollPane(info);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private JPanel infoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(UIKit.TEXT_MID);
        lbl.setPreferredSize(new Dimension(200, 0));
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.PLAIN, 12));
        val.setForeground(UIKit.TEXT_DARK);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        return row;
    }

    // ─── Customers ───────────────────────────────────────────────
    private JScrollPane pageCustomers() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setPreferredSize(new Dimension(0, 46));
        JTextField search = UIKit.searchField("Search customers...");
        toolbar.add(search, BorderLayout.CENTER);
        JButton addBtn = UIKit.accentBtn("+ Add Customer");
        toolbar.add(addBtn, BorderLayout.EAST);
        p.add(toolbar, BorderLayout.NORTH);

        DefaultTableModel model = buildCustomerModel();
        JTable tbl = new JTable(model) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setMaxWidth(40);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(160);
        tbl.getColumnModel().getColumn(3).setCellRenderer(UIKit.actionRenderer("Edit", UIKit.ACCENT, "Delete", UIKit.ACCENT4));

        tbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0) return;
                List<DataStore.RegularCustomer> custs = ds.getCustomers();
                if (row >= custs.size()) return;
                DataStore.RegularCustomer cust = custs.get(row);
                if (col == 3) {
                    java.awt.Rectangle r = tbl.getCellRect(row, col, false);
                    if (e.getX() - r.x < r.width / 2) {
                        showCustomerDialog(cust, model);
                    } else {
                        int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                            "Remove customer: " + cust.name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            ds.deleteCustomer(cust);
                            refreshCustRows(model);
                        }
                    }
                } else if (e.getClickCount() == 2) {
                    showCustomerOrderHistory(cust);
                }
            }
        });

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterCust(search, model); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterCust(search, model); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterCust(search, model); }
        });
        addBtn.addActionListener(e -> showCustomerDialog(null, model));

        JLabel hint = new JLabel("  Tip: double-click a row to view order history.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(UIKit.TEXT_MID);

        JPanel tableWrapper = UIKit.card();
        tableWrapper.setLayout(new BorderLayout());
        tableWrapper.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(tableWrapper, BorderLayout.CENTER);
        p.add(hint, BorderLayout.SOUTH);
        return UIKit.scrollWrap(p);
    }

    private DefaultTableModel buildCustomerModel() {
        String[] cols = {"#", "Name", "Address", "Actions"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshCustRows(m);
        return m;
    }

    private void refreshCustRows(DefaultTableModel m) {
        m.setRowCount(0);
        int i = 1;
        for (DataStore.RegularCustomer c : ds.getCustomers())
            m.addRow(new Object[]{i++, c.name, c.address, ""});
    }

    private void filterCust(JTextField search, DefaultTableModel model) {
        String q = UIKit.searchVal(search, "Search customers...").toLowerCase();
        model.setRowCount(0);
        int i = 1;
        for (DataStore.RegularCustomer c : ds.getCustomers())
            if (q.isEmpty() || c.name.toLowerCase().contains(q) || c.address.toLowerCase().contains(q))
                model.addRow(new Object[]{i++, c.name, c.address, ""});
    }

    private void showCustomerOrderHistory(DataStore.RegularCustomer cust) {
        JDialog d = new JDialog(this, "Order History — " + cust.name, true);
        d.setSize(720, 420);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        List<DataStore.Order> orders = ds.getOrdersByCustomer(cust.name);
        String[] cols = {"Order #", "Date", "Brand", "Qty", "Total", "Type", "Rider", "Status"};
        Object[][] rows = new Object[orders.size()][8];
        double grandTotal = 0;
        for (int i = 0; i < orders.size(); i++) {
            DataStore.Order o = orders.get(i);
            grandTotal += (o.status.equals("Delivered") ? o.total : 0);
            rows[i] = new Object[]{o.id, o.date, o.brand, o.qty, UIKit.peso(o.total),
                o.deliveryType, o.riderName.isEmpty() ? "—" : o.riderName, o.status};
        }
        JTable tbl = new JTable(rows, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(7).setCellRenderer(UIKit.statusRenderer());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        header.setBackground(UIKit.CARD_BG);
        JLabel titleLbl = new JLabel(cust.name + " — " + orders.size() + " order(s)");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLbl.setForeground(UIKit.TEXT_DARK);
        JLabel totalLbl = new JLabel("Total Spend: " + UIKit.peso(grandTotal));
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        totalLbl.setForeground(UIKit.ACCENT);
        header.add(titleLbl, BorderLayout.WEST);
        header.add(totalLbl, BorderLayout.EAST);

        JButton close = UIKit.outlineBtn("Close");
        close.addActionListener(ev -> d.dispose());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.add(close);

        d.add(header, BorderLayout.NORTH);
        d.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void showCustomerDialog(DataStore.RegularCustomer existing, DefaultTableModel model) {
        boolean isNew = (existing == null);
        JDialog d = new JDialog(this, isNew ? "Add Customer" : "Edit Customer", true);
        d.setSize(420, 220);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JTextField nameF = UIKit.formField(isNew ? "" : existing.name);
        JTextField addrF = UIKit.formField(isNew ? "" : existing.address);
        form.add(UIKit.formRow("Full Name:", nameF));
        form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Address:", addrF));

        JButton save = UIKit.accentBtn(isNew ? "Add Customer" : "Save Changes");
        save.addActionListener(ev -> {
            String name = nameF.getText().trim();
            String addr = addrF.getText().trim();
            if (name.isEmpty()) return;
            if (isNew) {
                DataStore.RegularCustomer c = new DataStore.RegularCustomer(name, addr);
                ds.addCustomer(c);
                ds.logActivity(currentAdmin.username, "Add Customer", name);
            } else {
                existing.name = name;
                existing.address = addr;
                ds.updateCustomer(existing);
                ds.logActivity(currentAdmin.username, "Edit Customer", name);
            }
            refreshCustRows(model);
            d.dispose();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancel = UIKit.outlineBtn("Cancel");
        cancel.addActionListener(ev -> d.dispose());
        btns.add(cancel);
        btns.add(save);

        d.add(form, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Notifications ───────────────────────────────────────────
    private JScrollPane pageNotifications() {
        JPanel p = UIKit.padded();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        boolean hasNotif = false;

        for (DataStore.Product pr : ds.getProducts()) {
            if (pr.filled <= ds.getLowStockAlert()) {
                p.add(UIKit.notifRow("Low Stock Alert",
                    pr.brand + " — only " + pr.filled + " cylinders left. Consider restocking.", "Critical", UIKit.ACCENT4));
                p.add(Box.createVerticalStrut(10));
                hasNotif = true;
            }
        }

        for (DataStore.Order o : ds.getOrders()) {
            if (o.status.equals("Pending")) {
                p.add(UIKit.notifRow("Pending Order",
                    "Order " + o.id + " for " + o.customerName + " is awaiting dispatch.", "Warning", UIKit.ACCENT3));
                p.add(Box.createVerticalStrut(10));
                hasNotif = true;
            }
        }

        for (DataStore.CylinderLog c : ds.getOutstandingCylinders()) {
            p.add(UIKit.notifRow("Cylinder With Customer",
                c.cylinderId + " (" + c.brand + ") — " + c.releasedTo + " [" + c.status + "]", "Info", UIKit.ACCENT));
            p.add(Box.createVerticalStrut(10));
            hasNotif = true;
        }

        for (DataStore.CylinderLog c : ds.getCylinders()) {
            if (DataStore.CYL_UNDER_INSPECTION.equals(c.status)) {
                p.add(UIKit.notifRow("Awaiting Inspection",
                    c.cylinderId + " (" + c.brand + ") — retrieved from " + c.releasedTo, "Action", UIKit.ACCENT5));
                p.add(Box.createVerticalStrut(10));
                hasNotif = true;
            }
        }

        for (DataStore.ReturnRequest rr : ds.getActiveReturnRequests()) {
            String reason = "Other".equals(rr.returnReason) && rr.otherReason != null && !rr.otherReason.isEmpty()
                ? "Other: " + rr.otherReason : rr.returnReason;
            p.add(UIKit.notifRow("Issue/Damage Request",
                "#" + rr.requestId + " — " + rr.brand + " — " + rr.customerName
                    + " [" + rr.requestStatus + "] (" + reason + ")", "Alert", UIKit.ACCENT4));
            p.add(Box.createVerticalStrut(10));
            hasNotif = true;
        }

        if (!hasNotif) {
            JPanel emptyState = new JPanel(new GridBagLayout());
            emptyState.setOpaque(false);
            JLabel none = new JLabel("All clear — no notifications at this time.");
            none.setFont(new Font("SansSerif", Font.ITALIC, 15));
            none.setForeground(UIKit.TEXT_MID);
            emptyState.add(none);
            p.add(emptyState);
        }

        return UIKit.scrollWrap(p);
    }

    // ─── Helper interface for lambda (unused, kept for compatibility) ───
    private interface FontStyleGetter {
        int getStyle(boolean selected);
    }
}