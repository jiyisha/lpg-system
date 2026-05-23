
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class SuperAdminDashboard extends JFrame {

    private JPanel  contentArea;
    private JLabel  pageTitle;
    private JLabel  pageSubtitle;
    private String  activeMenu = "Dashboard";
    private final List<JButton> menuButtons = new ArrayList<>();
    private final DataStore.AdminAccount currentAdmin;
    private final DataStore ds = DataStore.get();
    private String currentPeriod = DataStore.PERIOD_MONTHLY;

    private static final String[][] MENU = {
        {"Dashboard",           "System overview & analytics"},
        {"Admin Accounts",      "Manage system users"},
        {"Rider Management",    "Delivery personnel"},
        {"System Settings",     "Prices & configuration"},
        {"Reports & Analytics", "Data exports & trends"},
        {"Returns Overview",    "Damage & replacement tracking"},
        {"System Monitoring",   "Audit logs & backups"},
        {"Notifications",       "Alerts & system updates"}
    };

    public SuperAdminDashboard(DataStore.AdminAccount admin) {
        this.currentAdmin = admin;
        setTitle("LPG Express — Super Admin Portal");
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
                g2.setColor(UIKit.SIDEBAR_BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
            @Override
            public Dimension getMaximumSize() { return new Dimension(210, Integer.MAX_VALUE); }
            @Override
            public Dimension getPreferredSize() { return new Dimension(210, super.getPreferredSize().height); }
        };
        sb.setOpaque(false);
        sb.setPreferredSize(new Dimension(210, 0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        JPanel logoArea = buildLogoArea();
        logoArea.setAlignmentX(0.0f);
        sb.add(logoArea);

        JPanel userInfo = buildUserInfo();
        userInfo.setAlignmentX(0.0f);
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
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(e -> {
            ds.logActivity(currentAdmin.username, "Logout", "");
            dispose();
            new LoginFrame();
        });
        sb.add(logout);
        sb.add(Box.createVerticalStrut(16));
        return sb;
    }

    private JPanel buildLogoArea() {
        JPanel area = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 6));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        area.setOpaque(false);
        area.setMaximumSize(new Dimension(210, 66));
        area.setPreferredSize(new Dimension(210, 66));
        area.setLayout(new BorderLayout(12, 0));
        area.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel logoIcon = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0xF59E0B), 36, 36, new Color(0xD97706));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 36, 36, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("SA", (36 - fm.stringWidth("SA")) / 2, 22);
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

        JLabel role = new JLabel("SUPER ADMIN");
        role.setFont(new Font("SansSerif", Font.BOLD, 9));
        role.setForeground(new Color(0xF59E0B));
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
        panel.setMaximumSize(new Dimension(210, 56));
        panel.setPreferredSize(new Dimension(210, 56));
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF59E0B));
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                String initials = currentAdmin.name.length() >= 1
                    ? String.valueOf(currentAdmin.name.charAt(0)).toUpperCase() : "S";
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
            ? currentAdmin.name.substring(0, 14) + ".." : currentAdmin.name;

        JLabel nameLbl = new JLabel(shortName);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        nameLbl.setForeground(UIKit.TEXT_LIGHT);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLbl = new JLabel("Super Administrator");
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
    lbl.setAlignmentX(0.0f);
    lbl.setMaximumSize(new Dimension(210, 28));
    lbl.setMinimumSize(new Dimension(210, 28));
    lbl.setPreferredSize(new Dimension(210, 28));
    sb.add(lbl);
}

    private JButton createMenuBtn(String label, String tooltip) {
        JButton btn = new JButton() {
            boolean hovered = false;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = label.equals(activeMenu);
                if (sel) {
                    // Gold/amber accent for super admin
                    GradientPaint gp = new GradientPaint(10, 0, new Color(0xD97706), getWidth()-20, 0, new Color(0xF59E0B));
                    g2.setPaint(gp);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 10, 10);
                    g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRoundRect(10, 2, getWidth() - 20, (getHeight() - 4) / 2, 10, 10);
                } else if (hovered) {
                    g2.setColor(UIKit.SIDEBAR_HOVER);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 10, 10);
                }
                if (sel) g2.setColor(new Color(255, 255, 255, 180));
                else g2.setColor(new Color(0x4A6A84));
                g2.fillRoundRect(22, getHeight()/2 - 3, 6, 6, 3, 3);

                g2.setFont(getFont());
                g2.setColor(sel ? Color.WHITE : new Color(0xB0CCE0));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 38, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setText(label);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(210, 38));
        btn.setMaximumSize(new Dimension(210, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);

        btn.addMouseListener(new MouseAdapter() {
            java.lang.reflect.Field hov;
            { try { hov = btn.getClass().getDeclaredField("hovered"); hov.setAccessible(true); } catch (Exception e) {} }
            public void mouseEntered(MouseEvent e) { try { hov.set(btn, true); btn.repaint(); } catch (Exception ex) {} }
            public void mouseExited(MouseEvent e)  { try { hov.set(btn, false); btn.repaint(); } catch (Exception ex) {} }
        });

        btn.addActionListener(e -> {
            activeMenu = label;
            loadPage(label);
            menuButtons.forEach(Component::repaint);
        });
        btn.setAlignmentX(0.0f);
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

        pageSubtitle = new JLabel("System overview & analytics");
        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pageSubtitle.setForeground(UIKit.TEXT_MID);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(Box.createVerticalGlue());
        left.add(pageTitle);
        left.add(pageSubtitle);
        left.add(Box.createVerticalGlue());
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.setOpaque(false);

        JLabel clock = new JLabel();
        clock.setFont(new Font("SansSerif", Font.PLAIN, 12));
        clock.setForeground(UIKit.TEXT_MID);
        javax.swing.Timer t = new javax.swing.Timer(1000,
            ev -> clock.setText(new SimpleDateFormat("EEE, MMM d  hh:mm a").format(new Date())));
        t.start();
        t.getActionListeners()[0].actionPerformed(null);
        right.add(clock);

        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 24));
        sep.setForeground(UIKit.BORDER_COLOR);
        right.add(sep);

        // Super Admin badge
        JLabel saBadge = new JLabel("SUPER ADMIN");
        saBadge.setFont(new Font("SansSerif", Font.BOLD, 9));
        saBadge.setForeground(new Color(0xD97706));
        saBadge.setBackground(new Color(0xFEF3C7));
        saBadge.setOpaque(true);
        saBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xFCD34D), 1),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        right.add(saBadge);

        JButton bellBtn = UIKit.bellButton();
        bellBtn.addActionListener(e -> loadPage("Notifications"));
        right.add(bellBtn);

        JPanel avatar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0xF59E0B), 32, 32, new Color(0xD97706));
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
        pageSubtitle.setText(getSubtitle(page));
        contentArea.removeAll();
        JComponent pc;
        switch (page) {
            case "Dashboard":           pc = pageDashboard();      break;
            case "Admin Accounts":      pc = pageAdminAccounts();  break;
            case "Rider Management":    pc = pageRiderManagement();break;
            case "System Settings":     pc = pageSystemSettings(); break;
            case "Reports & Analytics": pc = pageReports();        break;
            case "Returns Overview":    pc = pageReturnsOverview();break;
            case "System Monitoring":   pc = pageMonitoring();     break;
            case "Notifications":       pc = pageNotifications();  break;
            default:                    pc = new JPanel();
        }
        contentArea.add(pc, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
        SwingUtilities.invokeLater(() -> menuButtons.forEach(Component::repaint));
    }

    private String getSubtitle(String page) {
        switch (page) {
            case "Dashboard":           return "System overview & analytics";
            case "Admin Accounts":      return "Manage system users and permissions";
            case "Rider Management":    return "Manage delivery personnel";
            case "System Settings":     return "Configure prices and business settings";
            case "Reports & Analytics": return "Data exports and business intelligence";
            case "Returns Overview":    return "Issue, damage and replacement tracking";
            case "System Monitoring":   return "Audit logs and system maintenance";
            case "Notifications":       return "System alerts and updates";
            default: return "";
        }
    }

    // ─── Dashboard ───────────────────────────────────────────────
    private JScrollPane pageDashboard() {
        JPanel p = UIKit.padded();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        List<DataStore.CylinderLog> cyls = ds.getCylinders();
        long withCust     = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_WITH_CUSTOMER)).count();
        long underInsp    = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_UNDER_INSPECTION)).count();
        long forRepair    = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_FOR_REPAIR)).count();
        long discarded    = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_DISCARDED)).count();

        // ── Row 1: 5 KPI cards ──
        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        cards.setPreferredSize(new Dimension(100, 110));
        cards.add(UIKit.statCard("Total Stock",      String.valueOf(ds.getTotalStock()),              UIKit.ACCENT));
        cards.add(UIKit.statCard("Today's Revenue",  UIKit.peso(ds.getTodayRevenue()),               UIKit.ACCENT2));
        cards.add(UIKit.statCard("Low Stock SKUs",   String.valueOf(ds.getLowStockCount()),          UIKit.ACCENT4));
        cards.add(UIKit.statCard("Issue Requests",   String.valueOf(ds.getReturnRequests().size()),  UIKit.ACCENT3));
        cards.add(UIKit.statCard("Under Inspection", String.valueOf(underInsp),                      new Color(0x8B5CF6)));
        p.add(cards);
        p.add(Box.createVerticalStrut(14));

        // ── Row 2: Cylinder status cards ──
        JPanel cylCards = new JPanel(new GridLayout(1, 4, 12, 0));
        cylCards.setOpaque(false);
        cylCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        cylCards.setPreferredSize(new Dimension(100, 90));
        cylCards.add(UIKit.statCard("With Customers",   String.valueOf(withCust),  UIKit.ACCENT));
        cylCards.add(UIKit.statCard("Under Inspection", String.valueOf(underInsp), new Color(0x8B5CF6)));
        cylCards.add(UIKit.statCard("For Repair",       String.valueOf(forRepair), UIKit.ACCENT3));
        cylCards.add(UIKit.statCard("Discarded",        String.valueOf(discarded), UIKit.ACCENT4));
        p.add(cylCards);
        p.add(Box.createVerticalStrut(14));

        // ── Revenue chart ──
        JPanel chartCard = UIKit.card();
        chartCard.setLayout(new BorderLayout());
        chartCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        chartCard.setPreferredSize(new Dimension(100, 260));
        chartCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel chartTop = new JPanel(new BorderLayout());
        chartTop.setOpaque(false);
        chartTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        chartTop.add(UIKit.sectionTitle("Revenue Trend"), BorderLayout.WEST);
        chartTop.add(buildPeriodToggle(chartCard, false), BorderLayout.EAST);
        chartCard.add(chartTop, BorderLayout.NORTH);
        chartCard.add(new ChartComponents.LineBarChart(
            ds.getRevenueForPeriod(currentPeriod), null,
            ds.getLabelsForPeriod(currentPeriod), "Revenue", null,
            true, UIKit.ACCENT, null), BorderLayout.CENTER);
        p.add(chartCard);
        p.add(Box.createVerticalStrut(14));

        // ── Bottom row: donut + request summary ──
        JPanel bot = new JPanel(new GridLayout(1, 2, 14, 0));
        bot.setOpaque(false);
        bot.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        bot.setPreferredSize(new Dimension(100, 260));

        JPanel pieCard = UIKit.card();
        pieCard.setLayout(new BorderLayout());
        pieCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        pieCard.add(UIKit.sectionTitle("Inventory Distribution"), BorderLayout.NORTH);
        List<DataStore.Product> prods = ds.getProducts();
        int[] pieVals = prods.stream().mapToInt(pr -> pr.filled).toArray();
        String[] pieLbls = prods.stream().map(pr -> pr.brand + " " + pr.filled).toArray(String[]::new);
        Color[] pieCols = {UIKit.ACCENT, UIKit.ACCENT2, UIKit.ACCENT3, new Color(0x8B5CF6), UIKit.ACCENT4, new Color(0x1ABC9C)};
        pieCard.add(new ChartComponents.DonutChart(pieVals, pieLbls, pieCols), BorderLayout.CENTER);
        bot.add(pieCard);

        JPanel reqCard = UIKit.card();
        reqCard.setLayout(new BorderLayout());
        reqCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        reqCard.add(UIKit.sectionTitle("Issue / Damage Request Status"), BorderLayout.NORTH);

        String[] reqStatuses = {"Pending","Approved","Assigned","PickedUp","Delivered","Completed","Rejected"};
        Color[] reqColors    = {UIKit.ACCENT3, UIKit.ACCENT, UIKit.ACCENT2, new Color(0x8B5CF6), UIKit.ACCENT2, new Color(0x1ABC9C), UIKit.ACCENT4};
        List<DataStore.ReturnRequest> allReqs = ds.getReturnRequests();
        JPanel reqBody = new JPanel(new GridLayout(reqStatuses.length, 1, 0, 8));
        reqBody.setOpaque(false);
        int maxReqCount = 1;
        for (String s : reqStatuses) {
            long cnt = allReqs.stream().filter(r -> r.requestStatus.equals(s)).count();
            if (cnt > maxReqCount) maxReqCount = (int) cnt;
        }
        for (int i = 0; i < reqStatuses.length; i++) {
            final String st = reqStatuses[i];
            final Color col = reqColors[i];
            long cnt = allReqs.stream().filter(r -> r.requestStatus.equals(st)).count();
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            JLabel lbl = new JLabel(st);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lbl.setForeground(UIKit.TEXT_MID);
            lbl.setPreferredSize(new Dimension(90, 0));
            JProgressBar bar = new JProgressBar(0, maxReqCount);
            bar.setValue((int) cnt);
            bar.setForeground(col);
            bar.setBackground(UIKit.CONTENT_BG);
            bar.setBorder(null);
            bar.setPreferredSize(new Dimension(0, 8));
            JLabel cntLbl = new JLabel(String.valueOf(cnt));
            cntLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            cntLbl.setForeground(UIKit.TEXT_DARK);
            cntLbl.setPreferredSize(new Dimension(28, 0));
            cntLbl.setHorizontalAlignment(SwingConstants.RIGHT);
            row.add(lbl, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.add(cntLbl, BorderLayout.EAST);
            reqBody.add(row);
        }
        reqCard.add(reqBody, BorderLayout.CENTER);
        bot.add(reqCard);
        p.add(bot);

        return UIKit.scrollWrap(p);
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

    // ─── Admin Accounts ──────────────────────────────────────────
    private JScrollPane pageAdminAccounts() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        List<DataStore.AdminAccount> allAccs = ds.getAccounts();
        long superCount = allAccs.stream().filter(a -> a.role.equals("Super Admin")).count();
        long adminCount = allAccs.stream().filter(a -> a.role.equals("Admin")).count();

        JPanel sc = new JPanel(new GridLayout(1, 3, 14, 0));
        sc.setOpaque(false);
        sc.setPreferredSize(new Dimension(0, 96));
        sc.add(UIKit.statCard("Total Accounts", String.valueOf(allAccs.size()), UIKit.ACCENT));
        sc.add(UIKit.statCard("Super Admins",   String.valueOf(superCount),     new Color(0xF59E0B)));
        sc.add(UIKit.statCard("Admins",         String.valueOf(adminCount),     UIKit.ACCENT2));
        p.add(sc, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setPreferredSize(new Dimension(0, 46));
        JTextField search = UIKit.searchField("Search accounts...");
        toolbar.add(search, BorderLayout.CENTER);
        JButton addBtn = UIKit.accentBtn("+ Add Account");
        toolbar.add(addBtn, BorderLayout.EAST);
        center.add(toolbar, BorderLayout.NORTH);

        DefaultTableModel model = buildAccountModel();
        JTable tbl = new JTable(model) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setMaxWidth(40);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(4).setCellRenderer(UIKit.statusRenderer());
        tbl.getColumnModel().getColumn(5).setPreferredWidth(140);
        tbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.actionRenderer("Edit", UIKit.ACCENT, "Delete", UIKit.ACCENT4));

        tbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (col != 5 || row < 0) return;
                List<DataStore.AdminAccount> accs = ds.getAccounts();
                if (row >= accs.size()) return;
                DataStore.AdminAccount acc = accs.get(row);
                java.awt.Rectangle r = tbl.getCellRect(row, col, false);
                if (e.getX() - r.x < r.width / 2) {
                    showAccountDialog(acc, model, tbl);
                } else {
                    if (acc.role.equals("Super Admin")) {
                        JOptionPane.showMessageDialog(SuperAdminDashboard.this,
                            "Cannot delete the Super Admin account.", "Protected", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int c2 = JOptionPane.showConfirmDialog(SuperAdminDashboard.this,
                        "Delete account: " + acc.name + "?\nThis action cannot be undone.",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (c2 == JOptionPane.YES_OPTION) {
                        ds.deleteAccount(acc);
                        ds.logActivity(currentAdmin.username, "Delete Account", acc.username);
                        refreshAccountTable(model, tbl);
                    }
                }
            }
        });

        search.getDocument().addDocumentListener(docListener(() -> filterAccounts(search, model)));
        addBtn.addActionListener(e -> showAccountDialog(null, model, tbl));

        JPanel tableWrapper = UIKit.card();
        tableWrapper.setLayout(new BorderLayout());
        tableWrapper.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        center.add(tableWrapper, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private DefaultTableModel buildAccountModel() {
        String[] cols = {"#", "Full Name", "Username", "Email", "Role", "Actions"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshAccountRows(m);
        return m;
    }

    private void refreshAccountRows(DefaultTableModel m) {
        m.setRowCount(0);
        int i = 1;
        for (DataStore.AdminAccount acc : ds.getAccounts())
            m.addRow(new Object[]{i++, acc.name, acc.username, acc.email, acc.role, ""});
    }

    private void refreshAccountTable(DefaultTableModel m, JTable tbl) {
        refreshAccountRows(m);
        tbl.revalidate();
        tbl.repaint();
    }

    private void filterAccounts(JTextField search, DefaultTableModel model) {
        String q = UIKit.searchVal(search, "Search accounts...").toLowerCase();
        model.setRowCount(0);
        int i = 1;
        for (DataStore.AdminAccount acc : ds.getAccounts())
            if (q.isEmpty() || acc.name.toLowerCase().contains(q)
                    || acc.username.toLowerCase().contains(q)
                    || acc.role.toLowerCase().contains(q))
                model.addRow(new Object[]{i++, acc.name, acc.username, acc.email, acc.role, ""});
    }

    private void showAccountDialog(DataStore.AdminAccount existing, DefaultTableModel model, JTable tbl) {
        boolean isNew = (existing == null);
        JDialog d = new JDialog(this, isNew ? "Add Admin Account" : "Edit Account — " + (existing != null ? existing.name : ""), true);
        d.setSize(480, 420);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        // Section header
        JLabel secLbl = new JLabel("ACCOUNT INFORMATION");
        secLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        secLbl.setForeground(UIKit.ACCENT);
        secLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(secLbl);
        form.add(Box.createVerticalStrut(12));

        JTextField nameF  = UIKit.formField(isNew ? "" : existing.name);
        JTextField userF  = UIKit.formField(isNew ? "" : existing.username);
        JTextField emailF = UIKit.formField(isNew ? "" : existing.email);
        JComboBox<String> roleC = UIKit.combo("Admin", "Super Admin");
        if (!isNew) roleC.setSelectedItem(existing.role);

        form.add(UIKit.formRow("Full Name:", nameF));        form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Username:", userF));         form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Email:", emailF));           form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Role:", roleC));             form.add(Box.createVerticalStrut(16));

        JLabel pwSec = new JLabel("SECURITY");
        pwSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        pwSec.setForeground(UIKit.ACCENT);
        pwSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(pwSec);
        form.add(Box.createVerticalStrut(12));

        JPasswordField passF    = new JPasswordField("");
        passF.setFont(new Font("SansSerif", Font.PLAIN, 13));
        passF.setPreferredSize(new Dimension(0, 36));
        passF.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIKit.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JPasswordField confirmF = new JPasswordField("");
        confirmF.setFont(new Font("SansSerif", Font.PLAIN, 13));
        confirmF.setPreferredSize(new Dimension(0, 36));
        confirmF.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIKit.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        form.add(UIKit.formRow("New Password:", passF));
        form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Confirm Password:", confirmF));

        if (!isNew) {
            JLabel hint = new JLabel("Leave password fields blank to keep the existing password.");
            hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
            hint.setForeground(UIKit.TEXT_MID);
            hint.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(Box.createVerticalStrut(6));
            form.add(hint);
        }

        JLabel err = new JLabel(" ");
        err.setForeground(UIKit.ACCENT4);
        err.setFont(new Font("SansSerif", Font.PLAIN, 11));
        err.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(8));
        form.add(err);

        JButton save = UIKit.accentBtn(isNew ? "Create Account" : "Save Changes");
        save.addActionListener(ev -> {
            String name  = nameF.getText().trim();
            String user  = userF.getText().trim();
            String email = emailF.getText().trim();
            String role  = roleC.getSelectedItem().toString();
            String pass  = new String(passF.getPassword()).trim();
            String conf  = new String(confirmF.getPassword()).trim();

            if (name.isEmpty() || user.isEmpty()) { err.setText("Full name and username are required."); return; }
            if (!pass.isEmpty() && !pass.equals(conf)) { err.setText("Passwords do not match."); return; }
            if (isNew && pass.isEmpty()) { err.setText("Password is required for new accounts."); return; }

            if (isNew) {
                DataStore.AdminAccount acc = new DataStore.AdminAccount(name, user, email, pass, role);
                ds.addAccount(acc);
                ds.logActivity(currentAdmin.username, "Create Account", user);
            } else {
                existing.name  = name;
                existing.username = user;
                existing.email = email;
                existing.role  = role;
                if (!pass.isEmpty()) existing.password = pass;
                ds.updateAccount(existing);
                ds.logActivity(currentAdmin.username, "Edit Account", user);
            }
            refreshAccountTable(model, tbl);
            d.dispose();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.setBackground(UIKit.CARD_BG);
        JButton cancel = UIKit.outlineBtn("Cancel");
        cancel.addActionListener(ev -> d.dispose());
        btns.add(cancel);
        btns.add(save);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIKit.CARD_BG);
        d.add(scroll, BorderLayout.CENTER);
        d.add(btns, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ─── Rider Management ────────────────────────────────────────
    private JScrollPane pageRiderManagement() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        List<DataStore.Rider> riders = ds.getRiders();
        long available = riders.stream().filter(r -> r.status.equals("Available")).count();
        long busy      = riders.stream().filter(r -> r.status.equals("Busy")).count();
        long offDuty   = riders.stream().filter(r -> r.status.equals("Off-duty")).count();

        JPanel sc = new JPanel(new GridLayout(1, 3, 14, 0));
        sc.setOpaque(false);
        sc.setPreferredSize(new Dimension(0, 96));
        sc.add(UIKit.statCard("Available", String.valueOf(available), UIKit.ACCENT2));
        sc.add(UIKit.statCard("On Delivery", String.valueOf(busy),   UIKit.ACCENT3));
        sc.add(UIKit.statCard("Off-duty",    String.valueOf(offDuty), UIKit.TEXT_MID));
        p.add(sc, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setPreferredSize(new Dimension(0, 46));
        JTextField search = UIKit.searchField("Search riders...");
        toolbar.add(search, BorderLayout.CENTER);
        JButton addBtn = UIKit.accentBtn("+ Add Rider");
        toolbar.add(addBtn, BorderLayout.EAST);
        center.add(toolbar, BorderLayout.NORTH);

        DefaultTableModel model = buildRiderModel();
        JTable tbl = new JTable(model) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setMaxWidth(40);
        tbl.getColumnModel().getColumn(3).setCellRenderer(UIKit.statusRenderer());
        tbl.getColumnModel().getColumn(4).setPreferredWidth(140);
        tbl.getColumnModel().getColumn(4).setCellRenderer(UIKit.actionRenderer("Edit", UIKit.ACCENT, "Delete", UIKit.ACCENT4));

        tbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != 4) return;
                List<DataStore.Rider> rs = ds.getRiders();
                if (row >= rs.size()) return;
                DataStore.Rider rider = rs.get(row);
                java.awt.Rectangle r = tbl.getCellRect(row, col, false);
                if (e.getX() - r.x < r.width / 2) {
                    showRiderDialog(rider, model, tbl);
                } else {
                    if (rider.status.equals("Busy")) {
                        JOptionPane.showMessageDialog(SuperAdminDashboard.this,
                            "Cannot delete a rider who is currently out for delivery.", "Rider Busy", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int c2 = JOptionPane.showConfirmDialog(SuperAdminDashboard.this,
                        "Delete rider: " + rider.name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (c2 == JOptionPane.YES_OPTION) {
                        ds.deleteRider(rider);
                        ds.logActivity(currentAdmin.username, "Delete Rider", rider.name);
                        refreshRiderTable(model, tbl);
                    }
                }
            }
        });

        search.getDocument().addDocumentListener(docListener(() -> filterRiders(search, model)));
        addBtn.addActionListener(e -> showRiderDialog(null, model, tbl));

        JPanel tableWrapper = UIKit.card();
        tableWrapper.setLayout(new BorderLayout());
        tableWrapper.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        center.add(tableWrapper, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private DefaultTableModel buildRiderModel() {
        String[] cols = {"#", "Name", "Contact No.", "Status", "Actions"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshRiderRows(m);
        return m;
    }

    private void refreshRiderRows(DefaultTableModel m) {
        m.setRowCount(0);
        int i = 1;
        for (DataStore.Rider r : ds.getRiders())
            m.addRow(new Object[]{i++, r.name, r.contactNo, r.status, ""});
    }

    private void refreshRiderTable(DefaultTableModel m, JTable tbl) {
        refreshRiderRows(m);
        tbl.revalidate();
        tbl.repaint();
    }

    private void filterRiders(JTextField search, DefaultTableModel model) {
        String q = UIKit.searchVal(search, "Search riders...").toLowerCase();
        model.setRowCount(0);
        int i = 1;
        for (DataStore.Rider r : ds.getRiders())
            if (q.isEmpty() || r.name.toLowerCase().contains(q) || r.status.toLowerCase().contains(q))
                model.addRow(new Object[]{i++, r.name, r.contactNo, r.status, ""});
    }

    private void showRiderDialog(DataStore.Rider existing, DefaultTableModel model, JTable tbl) {
        boolean isNew = (existing == null);
        JDialog d = new JDialog(this, isNew ? "Add Rider" : "Edit Rider — " + (existing != null ? existing.name : ""), true);
        d.setSize(420, 260);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        form.setBackground(UIKit.CARD_BG);

        JTextField nameF    = UIKit.formField(isNew ? "" : existing.name);
        JTextField contactF = UIKit.formField(isNew ? "" : existing.contactNo);
        JComboBox<String> statusC = UIKit.combo(DataStore.RIDER_STATUSES);
        if (!isNew) statusC.setSelectedItem(existing.status);

        form.add(UIKit.formRow("Full Name:", nameF));        form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Contact No.:", contactF));   form.add(Box.createVerticalStrut(10));
        form.add(UIKit.formRow("Status:", statusC));

        JButton save = UIKit.accentBtn(isNew ? "Add Rider" : "Save Changes");
        save.addActionListener(ev -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) return;
            if (isNew) {
                DataStore.Rider r = new DataStore.Rider(name, contactF.getText().trim(),
                    statusC.getSelectedItem().toString());
                ds.addRider(r);
                ds.logActivity(currentAdmin.username, "Add Rider", name);
            } else {
                existing.name      = name;
                existing.contactNo = contactF.getText().trim();
                existing.status    = statusC.getSelectedItem().toString();
                ds.updateRider(existing);
                ds.logActivity(currentAdmin.username, "Edit Rider", name);
            }
            refreshRiderTable(model, tbl);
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

    // ─── System Settings ─────────────────────────────────────────
    private JScrollPane pageSystemSettings() {
        JPanel p = UIKit.padded();
        p.setLayout(new GridLayout(1, 2, 20, 0));

        // Price card
        JPanel priceCard = UIKit.card();
        priceCard.setLayout(new BoxLayout(priceCard, BoxLayout.Y_AXIS));
        priceCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel priceSec = new JLabel("LPG PRODUCT PRICES (PHP)");
        priceSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        priceSec.setForeground(UIKit.ACCENT);
        priceSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceCard.add(priceSec);
        priceCard.add(Box.createVerticalStrut(4));

        JLabel priceHint = new JLabel("Set the price per cylinder for each brand.");
        priceHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        priceHint.setForeground(UIKit.TEXT_MID);
        priceHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceCard.add(priceHint);
        priceCard.add(Box.createVerticalStrut(16));

        Map<String, Double> currentPrices = ds.getPrices();
        Map<String, JTextField> priceFields = new LinkedHashMap<>();
        for (String brand : DataStore.BRANDS) {
            JTextField tf = UIKit.formField(String.format("%.2f", currentPrices.getOrDefault(brand, 0.0)));
            priceFields.put(brand, tf);
            priceCard.add(UIKit.formRow(brand + ":", tf));
            priceCard.add(Box.createVerticalStrut(8));
        }

        JButton savePrices = UIKit.accentBtn("Save All Prices");
        savePrices.setAlignmentX(Component.LEFT_ALIGNMENT);
        savePrices.addActionListener(e -> {
            for (Map.Entry<String, JTextField> entry : priceFields.entrySet()) {
                try { ds.setPrice(entry.getKey(), Double.parseDouble(entry.getValue().getText().trim())); }
                catch (NumberFormatException ignored) {}
            }
            ds.logActivity(currentAdmin.username, "Price Update", "Updated all product prices");
            JOptionPane.showMessageDialog(this, "All prices saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        });
        priceCard.add(Box.createVerticalStrut(14));
        priceCard.add(savePrices);

        // Business settings card
        JPanel bizCard = UIKit.card();
        bizCard.setLayout(new BoxLayout(bizCard, BoxLayout.Y_AXIS));
        bizCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel bizSec = new JLabel("BUSINESS & DELIVERY SETTINGS");
        bizSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        bizSec.setForeground(UIKit.ACCENT);
        bizSec.setAlignmentX(Component.LEFT_ALIGNMENT);
        bizCard.add(bizSec);
        bizCard.add(Box.createVerticalStrut(4));

        JLabel bizHint = new JLabel("These details appear on receipts and reports.");
        bizHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bizHint.setForeground(UIKit.TEXT_MID);
        bizHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        bizCard.add(bizHint);
        bizCard.add(Box.createVerticalStrut(16));

        JTextField bizName    = UIKit.formField(ds.getBusinessName());
        JTextField bizAddr    = UIKit.formField(ds.getBusinessAddress());
        JTextField bizContact = UIKit.formField(ds.getContactNo());
        JTextField bizFee     = UIKit.formField(String.format("%.2f", ds.getDeliveryFee()));
        JTextField bizAlert   = UIKit.formField(String.valueOf(ds.getLowStockAlert()));

        bizCard.add(UIKit.formRow("Business Name:", bizName));       bizCard.add(Box.createVerticalStrut(8));
        bizCard.add(UIKit.formRow("Address:", bizAddr));             bizCard.add(Box.createVerticalStrut(8));
        bizCard.add(UIKit.formRow("Contact No.:", bizContact));      bizCard.add(Box.createVerticalStrut(8));
        bizCard.add(UIKit.formRow("Delivery Fee (PHP):", bizFee));   bizCard.add(Box.createVerticalStrut(8));
        bizCard.add(UIKit.formRow("Low Stock Alert (cyl):", bizAlert));

        JButton saveBiz = UIKit.accentBtn("Save Settings");
        saveBiz.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBiz.addActionListener(e -> {
            ds.setBusinessName(bizName.getText().trim());
            ds.setBusinessAddress(bizAddr.getText().trim());
            ds.setContactNo(bizContact.getText().trim());
            try { ds.setDeliveryFee(Double.parseDouble(bizFee.getText().trim())); }   catch (Exception ignored) {}
            try { ds.setLowStockAlert(Integer.parseInt(bizAlert.getText().trim())); } catch (Exception ignored) {}
            ds.logActivity(currentAdmin.username, "Settings Update", "Updated business settings");
            JOptionPane.showMessageDialog(this, "Settings saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        });
        bizCard.add(Box.createVerticalStrut(14));
        bizCard.add(saveBiz);

        p.add(priceCard);
        p.add(bizCard);
        return UIKit.scrollWrap(p);
    }

    // ─── Reports & Analytics ─────────────────────────────────────
    private JScrollPane pageReports() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 16));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        double totalRev   = ds.getTransactions().stream().mapToDouble(t -> t.amount).sum();
        int    totalUnits = ds.getOrders().stream().filter(o -> o.status.equals("Delivered")).mapToInt(o -> o.qty).sum();
        long   totalReqs  = ds.getReturnRequests().size();

        JPanel sc = new JPanel(new GridLayout(1, 4, 14, 0));
        sc.setOpaque(false);
        sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        sc.setPreferredSize(new Dimension(100, 110));
        sc.add(UIKit.statCard("Total Revenue",   UIKit.peso(totalRev),              UIKit.ACCENT));
        sc.add(UIKit.statCard("Today's Revenue", UIKit.peso(ds.getTodayRevenue()),  UIKit.ACCENT2));
        sc.add(UIKit.statCard("Units Delivered", String.valueOf(totalUnits),         UIKit.ACCENT3));
        sc.add(UIKit.statCard("Issue Requests",  String.valueOf(totalReqs),          UIKit.ACCENT4));
        topSection.add(sc);
        topSection.add(Box.createVerticalStrut(16));

        JPanel chartRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartRow.setOpaque(false);
        chartRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        chartRow.setPreferredSize(new Dimension(100, 260));

        JPanel revCard = UIKit.card();
        revCard.setLayout(new BorderLayout());
        revCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel revTop = new JPanel(new BorderLayout());
        revTop.setOpaque(false);
        revTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        revTop.add(UIKit.sectionTitle("Revenue Trend"), BorderLayout.WEST);
        revTop.add(buildPeriodToggle(revCard, false), BorderLayout.EAST);
        revCard.add(revTop, BorderLayout.NORTH);
        revCard.add(new ChartComponents.LineBarChart(ds.getRevenueForPeriod(currentPeriod), null,
            ds.getLabelsForPeriod(currentPeriod), "Revenue", null, true, UIKit.ACCENT, null), BorderLayout.CENTER);
        chartRow.add(revCard);

        JPanel unitCard = UIKit.card();
        unitCard.setLayout(new BorderLayout());
        unitCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel unitTop = new JPanel(new BorderLayout());
        unitTop.setOpaque(false);
        unitTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        unitTop.add(UIKit.sectionTitle("Units Sold"), BorderLayout.WEST);
        unitTop.add(buildPeriodToggle(unitCard, true), BorderLayout.EAST);
        unitCard.add(unitTop, BorderLayout.NORTH);
        unitCard.add(new ChartComponents.LineBarChart(ds.getUnitsForPeriod(currentPeriod), null,
            ds.getLabelsForPeriod(currentPeriod), "Units", null, false, UIKit.ACCENT2, null), BorderLayout.CENTER);
        chartRow.add(unitCard);
        topSection.add(chartRow);
        topSection.add(Box.createVerticalStrut(16));
        p.add(topSection, BorderLayout.NORTH);

        // Transactions table with export buttons
        JPanel tableCard = UIKit.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        tableTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableTop.add(UIKit.sectionTitle("All Transactions"), BorderLayout.WEST);

        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        exportRow.setOpaque(false);

        JButton btnSalesPDF  = UIKit.accentBtn("Sales PDF");
        btnSalesPDF.setPreferredSize(new Dimension(110, 32));
        JButton btnSalesXL   = UIKit.outlineBtn("Sales Excel");
        btnSalesXL.setPreferredSize(new Dimension(110, 32));
        JButton btnDelivPDF  = UIKit.outlineBtn("Delivery PDF");
        btnDelivPDF.setPreferredSize(new Dimension(115, 32));
        JButton btnRetPDF    = UIKit.outlineBtn("Returns PDF");
        btnRetPDF.setPreferredSize(new Dimension(110, 32));
        JButton btnInvPDF    = UIKit.outlineBtn("Inventory PDF");
        btnInvPDF.setPreferredSize(new Dimension(120, 32));

        exportRow.add(btnSalesPDF);
        exportRow.add(btnSalesXL);
        exportRow.add(btnDelivPDF);
        exportRow.add(btnRetPDF);
        exportRow.add(btnInvPDF);
        tableTop.add(exportRow, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        btnSalesPDF .addActionListener(e -> { ds.logActivity(currentAdmin.username, "Export PDF",  "Sales report");      ExportHelper.exportSalesPDF(this); });
        btnSalesXL  .addActionListener(e -> { ds.logActivity(currentAdmin.username, "Export Excel","Sales report");      ExportHelper.exportSalesExcel(this); });
        btnDelivPDF .addActionListener(e -> { ds.logActivity(currentAdmin.username, "Export PDF",  "Delivery report");   ExportHelper.exportDeliveryPDF(this); });
        btnRetPDF   .addActionListener(e -> { ds.logActivity(currentAdmin.username, "Export PDF",  "Returns report");    ExportHelper.exportReturnsPDF(this); });
        btnInvPDF   .addActionListener(e -> { ds.logActivity(currentAdmin.username, "Export PDF",  "Inventory snapshot");ExportHelper.exportInventoryPDF(this); });

        String[] cols = {"Txn #", "Order #", "Customer", "Amount", "Paid", "Change", "Payment", "Date"};
        List<DataStore.Transaction> txns = ds.getTransactions();
        Object[][] tableRows = new Object[txns.size()][8];
        for (int i = 0; i < txns.size(); i++) {
            DataStore.Transaction t = txns.get(txns.size()-1-i);
            tableRows[i] = new Object[]{t.id, t.orderId, t.customerName,
                UIKit.peso(t.amount), UIKit.peso(t.amountPaid), UIKit.peso(t.changeAmount),
                t.paymentMethod, t.date};
        }
        JTable tbl = new JTable(tableRows, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tableCard.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(tableCard, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    // ─── Returns Overview ────────────────────────────────────────
    private JScrollPane pageReturnsOverview() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 14));

        List<DataStore.ReturnRequest> allReqs = ds.getReturnRequests();
        long pendingReqs    = allReqs.stream().filter(r -> r.requestStatus.equals("Pending")).count();
        long assignedReqs   = allReqs.stream().filter(r -> r.requestStatus.equals("Assigned") || r.requestStatus.equals("PickedUp")).count();
        long replacedIssued = allReqs.stream().filter(r -> r.replacementIssued).count();

        List<DataStore.CylinderInspection> inspections = ds.getInspections();
        long inspAvailable = inspections.stream().filter(ci -> DataStore.CYL_AVAILABLE.equals(ci.outcome)).count();
        long inspForRepair = inspections.stream().filter(ci -> DataStore.CYL_FOR_REPAIR.equals(ci.outcome)).count();
        long inspDiscarded = inspections.stream().filter(ci -> DataStore.CYL_DISCARDED.equals(ci.outcome)).count();

        JPanel sc = new JPanel(new GridLayout(1, 4, 14, 0));
        sc.setOpaque(false);
        sc.setPreferredSize(new Dimension(0, 96));
        sc.add(UIKit.statCard("Total Requests",   String.valueOf(allReqs.size()), UIKit.ACCENT));
        sc.add(UIKit.statCard("Pending Approval", String.valueOf(pendingReqs),    UIKit.ACCENT3));
        sc.add(UIKit.statCard("In Progress",      String.valueOf(assignedReqs),   UIKit.ACCENT2));
        sc.add(UIKit.statCard("Replacements Out", String.valueOf(replacedIssued), new Color(0x8B5CF6)));
        p.add(sc, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.setBackground(UIKit.CONTENT_BG);

        // Tab 1: Issue / Damage Requests
        JPanel reqTab = new JPanel(new BorderLayout(0, 8));
        reqTab.setOpaque(false);
        reqTab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel reqTb = new JPanel(new BorderLayout(10, 0));
        reqTb.setOpaque(false);
        reqTb.setPreferredSize(new Dimension(0, 46));
        JTextField reqSearch = UIKit.searchField("Search customer / brand / status...");
        reqTb.add(reqSearch, BorderLayout.CENTER);
        JButton exportReqPDF = UIKit.outlineBtn("Export PDF");
        exportReqPDF.setPreferredSize(new Dimension(120, 36));
        exportReqPDF.addActionListener(e -> ExportHelper.exportReturnsPDF(this));
        reqTb.add(exportReqPDF, BorderLayout.EAST);
        reqTab.add(reqTb, BorderLayout.NORTH);

        String[] reqCols = {"ID","Order #","Customer","Brand","Reason","Status","Rider","Replacement","Date"};
        DefaultTableModel reqModel = new DefaultTableModel(reqCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        refreshReqRows(reqModel, "");
        JTable reqTbl = new JTable(reqModel);
        UIKit.styleTable(reqTbl);
        reqTbl.getColumnModel().getColumn(0).setMaxWidth(45);
        reqTbl.getColumnModel().getColumn(4).setPreferredWidth(140);
        reqTbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.statusRenderer());
        reqTbl.getColumnModel().getColumn(7).setCellRenderer((table, val, sel, foc, row2, col2) -> {
            boolean issued = Boolean.TRUE.equals(val);
            JLabel lbl = new JLabel(issued ? "Yes" : "No", SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            lbl.setBackground(issued ? new Color(0xD1FAE5) : new Color(0xFEE2E2));
            lbl.setForeground(issued ? new Color(0x065F46) : new Color(0x991B1B));
            return lbl;
        });
        reqSearch.getDocument().addDocumentListener(docListener(() ->
            refreshReqRows(reqModel, UIKit.searchVal(reqSearch, "Search customer / brand / status..."))));
        reqTab.add(UIKit.tableScroll(reqTbl), BorderLayout.CENTER);

        JLabel reqHint = new JLabel("  Read-only view. Manage returns in the Admin panel.");
        reqHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        reqHint.setForeground(UIKit.TEXT_MID);
        reqTab.add(reqHint, BorderLayout.SOUTH);
        tabs.addTab("Issue / Damage Requests", reqTab);

        // Tab 2: Replacement Delivery History
        JPanel replTab = new JPanel(new BorderLayout(0, 8));
        replTab.setOpaque(false);
        replTab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        String[] replCols = {"Req #","Customer","Brand","Orig. Cylinder","Repl. Cylinder","Rider","Pickup Date","Delivery Date","Status"};
        DefaultTableModel replModel = new DefaultTableModel(replCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.ReturnRequest r : allReqs) {
            if (!r.requestStatus.equals("Pending") && !r.requestStatus.equals("Approved") && !r.requestStatus.equals("Rejected")) {
                replModel.addRow(new Object[]{
                    r.requestId, r.customerName, r.brand,
                    r.originalCylinderId != null ? r.originalCylinderId : "—",
                    r.replacementCylinderId != null ? r.replacementCylinderId : "—",
                    r.riderName.isEmpty() ? "—" : r.riderName,
                    r.pickupDate != null ? r.pickupDate : "—",
                    r.deliveryDate != null ? r.deliveryDate : "—",
                    r.requestStatus
                });
            }
        }
        JTable replTbl = new JTable(replModel);
        UIKit.styleTable(replTbl);
        replTbl.getColumnModel().getColumn(8).setCellRenderer(UIKit.statusRenderer());
        replTab.add(UIKit.tableScroll(replTbl), BorderLayout.CENTER);
        tabs.addTab("Replacement Delivery History", replTab);

        // Tab 3: Cylinder Inspection Records
        JPanel inspTab = new JPanel(new BorderLayout(0, 8));
        inspTab.setOpaque(false);
        inspTab.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JPanel inspStats = new JPanel(new GridLayout(1, 3, 14, 0));
        inspStats.setOpaque(false);
        inspStats.setPreferredSize(new Dimension(0, 80));
        inspStats.add(UIKit.statCard("Returned OK",  String.valueOf(inspAvailable), UIKit.ACCENT2));
        inspStats.add(UIKit.statCard("For Repair",   String.valueOf(inspForRepair), UIKit.ACCENT3));
        inspStats.add(UIKit.statCard("Discarded",    String.valueOf(inspDiscarded), UIKit.ACCENT4));
        inspTab.add(inspStats, BorderLayout.NORTH);
        String[] inspCols = {"#","Cylinder ID","Return Req #","Outcome","Inspected By","Notes","Date"};
        DefaultTableModel inspModel = new DefaultTableModel(inspCols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        int ii = 1;
        for (DataStore.CylinderInspection ci : inspections)
            inspModel.addRow(new Object[]{ii++, ci.cylinderId,
                ci.returnRequestId > 0 ? String.valueOf(ci.returnRequestId) : "—",
                ci.outcome, ci.inspectedBy, ci.notes != null ? ci.notes : "", ci.inspectedAt});
        JTable inspTbl = new JTable(inspModel);
        UIKit.styleTable(inspTbl);
        inspTbl.getColumnModel().getColumn(0).setMaxWidth(40);
        inspTbl.getColumnModel().getColumn(3).setCellRenderer(UIKit.statusRenderer());
        inspTab.add(UIKit.tableScroll(inspTbl), BorderLayout.CENTER);
        tabs.addTab("Cylinder Inspection Records", inspTab);

        // Tab 4: Cylinder Status Summary
        tabs.addTab("Cylinder Status Summary", buildCylinderSummaryTab());

        p.add(tabs, BorderLayout.CENTER);
        return UIKit.scrollWrap(p);
    }

    private void refreshReqRows(DefaultTableModel model, String q) {
        model.setRowCount(0);
        String ql = q.toLowerCase();
        for (DataStore.ReturnRequest r : ds.getReturnRequests()) {
            String reason = "Other".equals(r.returnReason) && r.otherReason != null && !r.otherReason.isEmpty()
                ? "Other: " + r.otherReason : r.returnReason;
            boolean match = q.isEmpty()
                || r.customerName.toLowerCase().contains(ql)
                || r.brand.toLowerCase().contains(ql)
                || r.requestStatus.toLowerCase().contains(ql)
                || (r.orderId != null && r.orderId.toLowerCase().contains(ql));
            if (match)
                model.addRow(new Object[]{
                    r.requestId,
                    r.orderId != null ? r.orderId : "—",
                    r.customerName, r.brand, reason, r.requestStatus,
                    r.riderName.isEmpty() ? "—" : r.riderName,
                    r.replacementIssued, r.requestDate
                });
        }
    }

    private JPanel buildCylinderSummaryTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setOpaque(false);
        tab.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        List<DataStore.CylinderLog> cyls = ds.getCylinders();
        long withCust  = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_WITH_CUSTOMER)).count();
        long retPend   = cyls.stream().filter(c -> c.status.equals("Return_Pending")).count();
        long underInsp = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_UNDER_INSPECTION)).count();
        long available = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_AVAILABLE)).count();
        long forRepair = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_FOR_REPAIR)).count();
        long discarded = cyls.stream().filter(c -> c.status.equals(DataStore.CYL_DISCARDED)).count();

        JPanel statsRow = new JPanel(new GridLayout(1, 6, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(0, 90));
        statsRow.add(UIKit.statCard("With Customer",    String.valueOf(withCust),  UIKit.ACCENT));
        statsRow.add(UIKit.statCard("Return Pending",   String.valueOf(retPend),   UIKit.ACCENT3));
        statsRow.add(UIKit.statCard("Under Inspection", String.valueOf(underInsp), new Color(0x8B5CF6)));
        statsRow.add(UIKit.statCard("Available",        String.valueOf(available), UIKit.ACCENT2));
        statsRow.add(UIKit.statCard("For Repair",       String.valueOf(forRepair), UIKit.ACCENT3));
        statsRow.add(UIKit.statCard("Discarded",        String.valueOf(discarded), UIKit.ACCENT4));
        tab.add(statsRow, BorderLayout.NORTH);

        String[] cols = {"Cylinder ID","Brand","Released To","Date Released","Date Returned","Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.CylinderLog c : cyls) {
            String displayStatus = DataStore.CYL_AVAILABLE.equals(c.status) ? "Successfully Returned"
                : c.status.replace("_", " ");
            model.addRow(new Object[]{c.cylinderId, c.brand, c.releasedTo,
                c.dateReleased, c.dateReturned, displayStatus});
        }
        JTable tbl = new JTable(model);
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(5).setCellRenderer(UIKit.statusRenderer());
        tab.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        return tab;
    }

    // ─── System Monitoring ───────────────────────────────────────
    private JScrollPane pageMonitoring() {
        JPanel p = UIKit.padded();
        p.setLayout(new BorderLayout(0, 16));

        JPanel logCard = UIKit.card();
        logCard.setLayout(new BorderLayout());
        logCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel logTop = new JPanel(new BorderLayout(10, 0));
        logTop.setOpaque(false);
        logTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        logTop.add(UIKit.sectionTitle("Admin Activity Log — Last 200 Entries"), BorderLayout.WEST);

        JTextField logSearch = UIKit.searchField("Filter by admin or action...");
        logSearch.setPreferredSize(new Dimension(280, 36));
        logTop.add(logSearch, BorderLayout.EAST);
        logCard.add(logTop, BorderLayout.NORTH);

        String[] cols = {"Timestamp", "Admin", "Action", "Details"};
        List<DataStore.ActivityLog> logs = ds.getActivityLogs();
        DefaultTableModel logModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        for (DataStore.ActivityLog l : logs)
            logModel.addRow(new Object[]{l.timestamp, l.admin, l.action, l.details});

        JTable tbl = new JTable(logModel) { public boolean isCellEditable(int r, int c) { return false; } };
        UIKit.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(130);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(300);

        logSearch.getDocument().addDocumentListener(docListener(() -> {
            String q = UIKit.searchVal(logSearch, "Filter by admin or action...").toLowerCase();
            logModel.setRowCount(0);
            for (DataStore.ActivityLog l : logs)
                if (q.isEmpty() || l.admin.toLowerCase().contains(q)
                        || l.action.toLowerCase().contains(q)
                        || l.details.toLowerCase().contains(q))
                    logModel.addRow(new Object[]{l.timestamp, l.admin, l.action, l.details});
        }));

        logCard.add(UIKit.tableScroll(tbl), BorderLayout.CENTER);
        p.add(logCard, BorderLayout.CENTER);

        // Backup/Restore section
        JPanel bkCard = UIKit.card();
        bkCard.setLayout(new BorderLayout(14, 0));
        bkCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        bkCard.setPreferredSize(new Dimension(0, 72));
        bkCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JPanel bkLeft = new JPanel();
        bkLeft.setOpaque(false);
        bkLeft.setLayout(new BoxLayout(bkLeft, BoxLayout.Y_AXIS));
        JLabel bkTitle = new JLabel("Data Backup & Restore");
        bkTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        bkTitle.setForeground(UIKit.TEXT_DARK);
        bkTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel bkHint = new JLabel("All data is persisted in MySQL via XAMPP.");
        bkHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bkHint.setForeground(UIKit.TEXT_MID);
        bkHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        bkLeft.add(bkTitle);
        bkLeft.add(Box.createVerticalStrut(2));
        bkLeft.add(bkHint);
        bkCard.add(bkLeft, BorderLayout.CENTER);

        JPanel bkBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bkBtns.setOpaque(false);
        JButton backup = UIKit.accentBtn("Backup Now");
        backup.setPreferredSize(new Dimension(130, 34));
        backup.addActionListener(e -> {
            ds.logActivity(currentAdmin.username, "Backup", "Manual backup initiated");
            JOptionPane.showMessageDialog(this,
                "Use phpMyAdmin > Export to generate a full .sql dump.\nHost: localhost | DB: lpg_db",
                "Database Backup", JOptionPane.INFORMATION_MESSAGE);
        });
        JButton restore = UIKit.outlineBtn("Restore...");
        restore.setPreferredSize(new Dimension(110, 34));
        restore.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Use phpMyAdmin > Import to restore from a .sql backup file.",
            "Database Restore", JOptionPane.INFORMATION_MESSAGE));
        bkBtns.add(backup);
        bkBtns.add(restore);
        bkCard.add(bkBtns, BorderLayout.EAST);
        p.add(bkCard, BorderLayout.SOUTH);

        return UIKit.scrollWrap(p);
    }

    // ─── Notifications ───────────────────────────────────────────
    private JScrollPane pageNotifications() {
        JPanel p = UIKit.padded();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        boolean hasNotif = false;

        for (DataStore.Product pr : ds.getProducts()) {
            if (pr.filled <= ds.getLowStockAlert()) {
                p.add(UIKit.notifRow("Low Stock Alert",
                    pr.brand + " — only " + pr.filled + " cylinders remaining. Restock soon.", "Critical", UIKit.ACCENT4));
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

        for (DataStore.Rider r : ds.getRiders()) {
            if (r.status.equals("Busy")) {
                p.add(UIKit.notifRow("Rider On Delivery",
                    r.name + " is currently out for delivery.", "Info", UIKit.ACCENT));
                p.add(Box.createVerticalStrut(10));
                hasNotif = true;
            }
        }

        if (!hasNotif) {
            JPanel emptyState = new JPanel(new GridBagLayout());
            emptyState.setOpaque(false);
            emptyState.setPreferredSize(new Dimension(0, 200));
            JPanel inner = new JPanel();
            inner.setOpaque(false);
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            JLabel icon = new JLabel("✓");
            icon.setFont(new Font("SansSerif", Font.PLAIN, 40));
            icon.setForeground(UIKit.ACCENT2);
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel none = new JLabel("All clear — no notifications at this time.");
            none.setFont(new Font("SansSerif", Font.PLAIN, 15));
            none.setForeground(UIKit.TEXT_MID);
            none.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(icon);
            inner.add(Box.createVerticalStrut(10));
            inner.add(none);
            emptyState.add(inner);
            p.add(emptyState);
        }

        return UIKit.scrollWrap(p);
    }

    // ─── Utilities ───────────────────────────────────────────────
    private static javax.swing.event.DocumentListener docListener(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate (javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate (javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        };
    }
}
