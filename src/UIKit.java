import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * UIKit — Modernized Design System
 * Aesthetic: "Deep Ocean Professional" — dark navy sidebar with vibrant teal/coral accents,
 * card-based layouts with subtle glassmorphism, refined typography, smooth hover states.
 */
public class UIKit {

    // ─── Core Palette ─────────────────────────────────────────────
    public static final Color SIDEBAR_BG      = new Color(0x0F1C2E);
    public static final Color SIDEBAR_SEL     = new Color(0x1A3A5C);
    public static final Color SIDEBAR_HOVER   = new Color(0x152840);
    public static final Color SIDEBAR_BORDER  = new Color(0x1E3A56);

    public static final Color TOPBAR_BG       = new Color(0xFFFFFF);
    public static final Color CONTENT_BG      = new Color(0xF0F4F8);
    public static final Color CARD_BG         = new Color(0xFFFFFF);

    // Accent palette — teal primary, coral danger, amber warning, emerald success
    public static final Color ACCENT          = new Color(0x0EA5E9);   // sky-blue primary
    public static final Color ACCENT_DARK     = new Color(0x0284C7);
    public static final Color ACCENT2         = new Color(0x10B981);   // emerald success
    public static final Color ACCENT3         = new Color(0xF59E0B);   // amber warning
    public static final Color ACCENT4         = new Color(0xEF4444);   // red danger
    public static final Color ACCENT5         = new Color(0x8B5CF6);   // violet special

    public static final Color TEXT_DARK       = new Color(0x0F172A);
    public static final Color TEXT_MID        = new Color(0x64748B);
    public static final Color TEXT_LIGHT      = new Color(0xFFFFFF);
    public static final Color TEXT_MUTED      = new Color(0x94A3B8);

    public static final Color BORDER_COLOR    = new Color(0xE2E8F0);
    public static final Color BORDER_FOCUS    = new Color(0x0EA5E9);

    // Card gradient accents
    public static final Color CARD_ACCENT1    = new Color(0xEFF6FF);
    public static final Color CARD_ACCENT2    = new Color(0xF0FDF4);
    public static final Color CARD_ACCENT3    = new Color(0xFFFBEB);
    public static final Color CARD_ACCENT4    = new Color(0xFEF2F2);

    // ─── Formatting ──────────────────────────────────────────────
    public static String peso(double v) {
        return "₱ " + NumberFormat.getNumberInstance(Locale.US).format((long) v);
    }

    // ─── Bell Button ─────────────────────────────────────────────
    public static JButton bellButton() {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                if (getModel().isRollover()) {
                    g2.setColor(new Color(0xEFF6FF));
                    g2.fillRoundRect(2, 2, w - 4, h - 4, 10, 10);
                }

                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int cx = w / 2, cy = h / 2;
                // Bell body
                g2.drawArc(cx - 8, cy - 9, 16, 14, 0, 180);
                g2.drawLine(cx - 8, cy + 5, cx - 8, cy + 5);
                g2.drawLine(cx + 8, cy + 5, cx + 8, cy + 5);
                g2.drawLine(cx - 10, cy + 5, cx + 10, cy + 5);
                g2.fillOval(cx - 3, cy + 5, 6, 5);
                g2.drawLine(cx, cy - 9, cx, cy - 11);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(38, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Notifications");
        return btn;
    }

    // ─── Stat Card ───────────────────────────────────────────────
    public static JPanel statCard(String label, String value, Color accent) {
        JPanel c = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                // Top accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth()-1, 4, 4, 4);
                // Subtle background tint
                Color tint = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 12);
                g2.setColor(tint);
                g2.fillRoundRect(0, 4, getWidth()-1, getHeight()-5, 0, 0);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
            }
        };
        c.setOpaque(false);
        c.setLayout(new BorderLayout(0, 0));
        c.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(TEXT_MID);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 28));
        val.setForeground(TEXT_DARK);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Icon circle
        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30);
                g2.setColor(bg);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(44, 44));

        textPanel.add(lbl);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(val);
        c.add(textPanel, BorderLayout.CENTER);
        c.add(iconCircle, BorderLayout.EAST);
        return c;
    }

    // ─── Card ────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel c = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fillRoundRect(2, 3, getWidth()-3, getHeight()-3, 16, 16);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-2, getHeight()-2, 16, 16);
                g2.dispose();
            }
        };
        c.setBackground(CARD_BG);
        c.setOpaque(false);
        return c;
    }

    // ─── Padded page panel ───────────────────────────────────────
    public static JPanel padded() {
        JPanel p = new JPanel();
        p.setBackground(CONTENT_BG);
        p.setOpaque(true);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        return p;
    }

    // ─── Section title ───────────────────────────────────────────
    public static JLabel sectionTitle(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 15));
        l.setForeground(TEXT_DARK);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return l;
    }

    // ─── Accent button ───────────────────────────────────────────
    public static JButton accentBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover() ? ACCENT_DARK : ACCENT;
                // Gradient fill
                GradientPaint gp = new GradientPaint(0, 0, base, 0, getHeight(),
                    new Color(base.getRed(), base.getGreen(), base.getBlue(), 220));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Button text
                g2.setColor(TEXT_LIGHT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(148, 38));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Danger button ───────────────────────────────────────────
    public static JButton dangerBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover() ? new Color(0xDC2626) : ACCENT4;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEXT_LIGHT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(100, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Outline button ──────────────────────────────────────────
    public static JButton outlineBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 12));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(ACCENT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(ACCENT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 38));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Success button ──────────────────────────────────────────
    public static JButton successBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover() ? new Color(0x059669) : ACCENT2;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEXT_LIGHT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(140, 36));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Small action button ─────────────────────────────────────
    public static JButton smallBtn(String text, Color col) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover()
                    ? col.darker()
                    : col;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(TEXT_LIGHT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(70, 26));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─── Search field ────────────────────────────────────────────
    public static JTextField searchField(String ph) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(isFocusOwner() ? BORDER_FOCUS : BORDER_COLOR);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setForeground(TEXT_DARK);
        f.setBackground(CARD_BG);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        f.setPreferredSize(new Dimension(240, 38));
        f.setText(ph);
        f.setForeground(TEXT_MUTED);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(ph)) { f.setText(""); f.setForeground(TEXT_DARK); }
                f.repaint();
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(ph); f.setForeground(TEXT_MUTED); }
                f.repaint();
            }
        });
        return f;
    }

    public static String searchVal(JTextField f, String ph) {
        String t = f.getText().trim();
        return t.equals(ph) ? "" : t;
    }

    // ─── Styled combo ────────────────────────────────────────────
    public static JComboBox<String> combo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setPreferredSize(new Dimension(160, 38));
        cb.setBackground(CARD_BG);
        cb.setForeground(TEXT_DARK);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return cb;
    }

    // ─── Table styling ───────────────────────────────────────────
    public static void styleTable(JTable tbl) {
        tbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tbl.setRowHeight(38);
        tbl.setBackground(CARD_BG);
        tbl.setForeground(TEXT_DARK);
        tbl.setGridColor(new Color(0xF1F5F9));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setFocusable(false);
        tbl.setOpaque(true);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setSelectionBackground(new Color(0xEFF6FF));
        tbl.setSelectionForeground(TEXT_DARK);
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Alternating row renderer
        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC));
                    c.setForeground(TEXT_DARK);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        });

        // Header
        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(TEXT_MID);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString().toUpperCase() : "");
                lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
                lbl.setForeground(TEXT_MID);
                lbl.setBackground(new Color(0xF8FAFC));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        });
    }

    public static JScrollPane tableScroll(JTable tbl) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        sp.setOpaque(false);
        sp.getViewport().setBackground(CARD_BG);
        return sp;
    }

    public static JScrollPane scrollWrap(JPanel p) {
        JScrollPane sp = new JScrollPane(p);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setBackground(CONTENT_BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        // Style scrollbar
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        return sp;
    }

    // ─── Status badge renderer ───────────────────────────────────
    public static TableCellRenderer statusRenderer() {
        return (table, val, sel, foc, row, col) -> {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
            p.setOpaque(true);
            p.setBackground(sel ? table.getSelectionBackground() : (row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC)));

            JLabel lbl = new JLabel(val != null ? val.toString() : "");
            lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            applyStatusBadge(lbl, val != null ? val.toString() : "");
            p.add(lbl);
            return p;
        };
    }

    public static void applyStatusColor(JLabel lbl, String status) {
        applyStatusBadge(lbl, status);
    }

    private static void applyStatusBadge(JLabel lbl, String status) {
        switch (status) {
            case "Delivered": case "Completed": case "Available": case "Reusable":
                styleBadge(lbl, new Color(0xD1FAE5), new Color(0x065F46));
                break;
            case "Pending":
                styleBadge(lbl, new Color(0xFEF3C7), new Color(0x92400E));
                break;
            case "Out for Delivery": case "Assigned": case "PickedUp": case "Approved":
                styleBadge(lbl, new Color(0xDBEAFE), new Color(0x1E40AF));
                break;
            case "Cancelled": case "Rejected": case "Discarded": case "Damaged":
                styleBadge(lbl, new Color(0xFEE2E2), new Color(0x991B1B));
                break;
            case "For_Repair": case "Return_Pending":
                styleBadge(lbl, new Color(0xFEF3C7), new Color(0x92400E));
                break;
            case "Under_Inspection":
                styleBadge(lbl, new Color(0xEDE9FE), new Color(0x5B21B6));
                break;
            case "With_Customer": case "Out":
                styleBadge(lbl, new Color(0xDBEAFE), new Color(0x1E40AF));
                break;
            case "Active": case "Available ":
                styleBadge(lbl, new Color(0xD1FAE5), new Color(0x065F46));
                break;
            case "Busy":
                styleBadge(lbl, new Color(0xFEE2E2), new Color(0x991B1B));
                break;
            default:
                styleBadge(lbl, new Color(0xF1F5F9), new Color(0x475569));
        }
    }

    private static void styleBadge(JLabel lbl, Color bg, Color fg) {
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        // Rounded appearance via border compound
        lbl.setBorder(BorderFactory.createCompoundBorder(
            new RoundedLineBorder(bg.darker(), 1, 6),
            BorderFactory.createEmptyBorder(2, 9, 2, 9)
        ));
    }

    // ─── Action renderers ────────────────────────────────────────
    public static TableCellRenderer actionRenderer(String b1Text, Color c1, String b2Text, Color c2) {
        return (table, val, sel, foc, row, col) -> {
            JPanel ap = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
            ap.setOpaque(true);
            ap.setBackground(sel ? table.getSelectionBackground() : (row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC)));
            ap.add(smallBtn(b1Text, c1));
            ap.add(smallBtn(b2Text, c2));
            return ap;
        };
    }

    public static TableCellRenderer actionRenderer1(String b1Text, Color c1) {
        return (table, val, sel, foc, row, col) -> {
            JPanel ap = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
            ap.setOpaque(true);
            ap.setBackground(sel ? table.getSelectionBackground() : (row % 2 == 0 ? CARD_BG : new Color(0xF8FAFC)));
            ap.add(smallBtn(b1Text, c1));
            return ap;
        };
    }

    // ─── Separator ───────────────────────────────────────────────
    public static JSeparator hSep() {
        JSeparator s = new JSeparator();
        s.setForeground(SIDEBAR_BORDER);
        s.setMaximumSize(new Dimension(220, 1));
        return s;
    }

    // ─── Form field row ──────────────────────────────────────────
    public static JPanel formRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MID);
        lbl.setPreferredSize(new Dimension(170, 0));
        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    // ─── Styled form field ───────────────────────────────────────
    public static JTextField formField(String value) {
        JTextField f = new JTextField(value) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(isFocusOwner() ? BORDER_FOCUS : BORDER_COLOR);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(0, 36));
        f.setOpaque(false);
        f.setBackground(new Color(0xF8FAFC));
        f.setForeground(TEXT_DARK);
        f.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { f.repaint(); }
            public void focusLost(FocusEvent e) { f.repaint(); }
        });
        return f;
    }

    // ─── Notification row ────────────────────────────────────────
    public static JPanel notifRow(String title, String desc, String badge, Color col) {
        JPanel row = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                // Left accent
                g2.setColor(col);
                g2.fillRoundRect(0, 0, 5, getHeight()-1, 4, 4);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
            }
        };
        row.setLayout(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        row.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 16));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setForeground(TEXT_DARK);
        JLabel d = new JLabel(desc);
        d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        d.setForeground(TEXT_MID);
        text.add(t); text.add(d);
        row.add(text, BorderLayout.CENTER);

        JLabel b = new JLabel(badge, SwingConstants.CENTER);
        b.setFont(new Font("SansSerif", Font.BOLD, 9));
        b.setForeground(col);
        b.setBackground(new Color(col.getRed(), col.getGreen(), col.getBlue(), 20));
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            new RoundedLineBorder(col, 1, 8),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        b.setPreferredSize(new Dimension(80, 24));
        JPanel bPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        bPanel.setOpaque(false);
        bPanel.add(b);
        row.add(bPanel, BorderLayout.EAST);
        return row;
    }

    // ─── Period toggle ────────────────────────────────────────────
    public static JPanel periodToggle(String initial, java.util.function.Consumer<String> onSelect) {
        String[] opts = {"Daily", "Monthly", "Yearly"};
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);
        ButtonGroup grp = new ButtonGroup();
        for (String opt : opts) {
            JToggleButton tb = styledToggleBtn(opt, opt.equals(initial));
            grp.add(tb);
            tb.addActionListener(e -> onSelect.accept(opt));
            bar.add(tb);
        }
        return bar;
    }

    public static JToggleButton styledToggleBtn(String text, boolean selected) {
        JToggleButton tb = new JToggleButton(text, selected) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(TEXT_LIGHT);
                } else {
                    g2.setColor(CARD_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                    g2.setColor(TEXT_MID);
                }
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        tb.setFont(new Font("SansSerif", Font.BOLD, 10));
        tb.setPreferredSize(new Dimension(72, 28));
        tb.setContentAreaFilled(false);
        tb.setBorderPainted(false);
        tb.setFocusPainted(false);
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tb;
    }

    // ─── Live stat card labels ────────────────────────────────────
    public static JLabel[] statCardLive(JPanel container, String label, String value, Color accent) {
        container.setLayout(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(TEXT_MID);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 28));
        val.setForeground(TEXT_DARK);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(lbl);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(val);
        container.add(textPanel, BorderLayout.CENTER);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setOpaque(true);
        accentBar.setPreferredSize(new Dimension(5, 0));
        container.add(accentBar, BorderLayout.EAST);

        return new JLabel[]{val};
    }

    // ─── Rounded line border ─────────────────────────────────────
    public static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        public RoundedLineBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(thickness, thickness, thickness, thickness); }
        @Override
        public Insets getBorderInsets(Component c, Insets i) { i.set(thickness, thickness, thickness, thickness); return i; }
    }

    // ─── Divider line ─────────────────────────────────────────────
    public static JPanel divider() {
        JPanel d = new JPanel();
        d.setBackground(SIDEBAR_BORDER);
        d.setPreferredSize(new Dimension(0, 1));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setOpaque(true);
        return d;
    }

    // ─── Page section header ──────────────────────────────────────
    public static JPanel sectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setForeground(TEXT_MID);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(t); text.add(Box.createVerticalStrut(2)); text.add(s);
        p.add(text, BorderLayout.CENTER);
        return p;
    }
}