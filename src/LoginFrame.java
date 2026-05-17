import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * LoginFrame — Modernized "Deep Ocean" login UI
 * Dark gradient backdrop, glassmorphism card, animated logo, elegant input fields.
 */
public class LoginFrame extends JFrame {

    // ── Palette ──────────────────────────────────────────────────
    private static final Color BG_TOP         = new Color(0x0F1C2E);
    private static final Color BG_BOT         = new Color(0x0A3352);
    private static final Color CARD_BG        = new Color(0xFFFFFF);
    private static final Color ACCENT         = new Color(0x0EA5E9);
    private static final Color ACCENT_DARK    = new Color(0x0284C7);
    private static final Color ACCENT_GLOW    = new Color(0x38BDF8);
    private static final Color TEXT_DARK      = new Color(0x0F172A);
    private static final Color TEXT_MID       = new Color(0x64748B);
    private static final Color TEXT_LIGHT     = new Color(0xFFFFFF);
    private static final Color FIELD_BG       = new Color(0xF8FAFC);
    private static final Color FIELD_BORDER   = new Color(0xE2E8F0);
    private static final Color ERROR_COLOR    = new Color(0xEF4444);
    private static final Color SUCCESS_COLOR  = new Color(0x10B981);
    private static final Color DIVIDER        = new Color(0x1E3A56);

    private JTextField     userField;
    private JPasswordField passField;
    private JLabel         errorLabel;
    private JCheckBox      showPassBox;
    private JButton        loginBtn;

    public LoginFrame() {
        setTitle("LPG Management System — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(false);

        // Main gradient background
        JPanel root = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Dark gradient background
                GradientPaint gp = new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles (atmospheric depth)
                g2.setColor(new Color(0x0EA5E9, false));
                g2.setColor(new Color(14, 165, 233, 18));
                g2.fillOval(-80, -80, 400, 400);

                g2.setColor(new Color(14, 165, 233, 10));
                g2.fillOval(getWidth() - 300, getHeight() - 300, 500, 500);

                g2.setColor(new Color(16, 185, 129, 12));
                g2.fillOval(getWidth() / 2 - 200, getHeight() - 200, 400, 350);

                // Grid lines (subtle)
                g2.setColor(new Color(255, 255, 255, 4));
                g2.setStroke(new BasicStroke(1));
                int gridSize = 60;
                for (int x = 0; x < getWidth(); x += gridSize)
                    g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += gridSize)
                    g2.drawLine(0, y, getWidth(), y);

                g2.dispose();
            }
        };
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        // Left panel — branding
        JPanel leftPanel = buildBrandingPanel();
        // Right panel — login card
        JPanel loginCard = buildLoginCard();

        JPanel wrapper = new JPanel(new GridLayout(1, 2, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(900, 580));
        wrapper.add(leftPanel);
        wrapper.add(loginCard);
        root.add(wrapper);

        setVisible(true);
    }

    // ── Branding left panel ──────────────────────────────────────
    private JPanel buildBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Slightly lighter glass effect
                g2.setColor(new Color(255, 255, 255, 6));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 30));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Logo
        JPanel logoCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glow ring
                g2.setColor(new Color(14, 165, 233, 40));
                g2.fillOval(4, 4, 72, 72);

                // Main circle
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, 80, 80, new Color(0x0369A1));
                g2.setPaint(gp);
                g2.fillOval(8, 8, 64, 64);

                // Flame icon (simplified)
                g2.setColor(new Color(255, 255, 255, 220));
                g2.setFont(new Font("SansSerif", Font.BOLD, 26));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "🔥";
                g2.drawString("LP", 22, 52);
                g2.dispose();
            }
            public Dimension getPreferredSize() { return new Dimension(80, 80); }
        };
        logoCircle.setOpaque(false);
        logoCircle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brand = new JLabel("LPG Express");
        brand.setFont(new Font("SansSerif", Font.BOLD, 32));
        brand.setForeground(TEXT_LIGHT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Management System");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 16));
        tagline.setForeground(new Color(148, 210, 255));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(logoCircle);
        content.add(Box.createVerticalStrut(20));
        content.add(brand);
        content.add(Box.createVerticalStrut(4));
        content.add(tagline);
        content.add(Box.createVerticalStrut(40));

        // Feature list
        String[][] features = {
            {"Inventory", "Real-time stock tracking"},
            {"Orders", "Seamless order management"},
            {"Deliveries", "Rider dispatch & tracking"},
            {"Reports", "Analytics & PDF exports"}
        };

        for (String[] feat : features) {
            JPanel featureRow = buildFeatureRow(feat[0], feat[1]);
            featureRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(featureRow);
            content.add(Box.createVerticalStrut(14));
        }

        panel.add(content);
        return panel;
    }

    private JPanel buildFeatureRow(String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(340, 44));

        // Dot
        JPanel dot = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(6, 6, 8, 8);
                g2.setColor(new Color(14, 165, 233, 40));
                g2.fillOval(3, 3, 14, 14);
                g2.dispose();
            }
            public Dimension getPreferredSize() { return new Dimension(20, 20); }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(20, 44));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setForeground(TEXT_LIGHT);
        JLabel d = new JLabel(desc);
        d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        d.setForeground(new Color(148, 210, 255));
        text.add(t); text.add(d);

        row.add(dot, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    // ── Login card ───────────────────────────────────────────────
    private JPanel buildLoginCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(4, 6, getWidth() - 5, getHeight() - 5, 24, 24);
                // Card
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 24, 24);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridBagLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(42, 44, 42, 44));
        buildLoginForm(form);
        card.add(form);
        return card;
    }

    private void buildLoginForm(JPanel p) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        // Welcome text
        gc.gridy = 0; gc.insets = new Insets(0, 0, 6, 0);
        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        welcomeLabel.setForeground(TEXT_DARK);
        p.add(welcomeLabel, gc);

        gc.gridy = 1; gc.insets = new Insets(0, 0, 32, 0);
        JLabel subLabel = new JLabel("Sign in to your account to continue");
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLabel.setForeground(TEXT_MID);
        p.add(subLabel, gc);

        // Username
        gc.gridy = 2; gc.insets = new Insets(0, 0, 6, 0);
        p.add(fieldLabel("Username"), gc);

        gc.gridy = 3; gc.insets = new Insets(0, 0, 18, 0);
        userField = buildLoginField("Enter your username", false);
        p.add(userField, gc);

        // Password
        gc.gridy = 4; gc.insets = new Insets(0, 0, 6, 0);
        p.add(fieldLabel("Password"), gc);

        gc.gridy = 5; gc.insets = new Insets(0, 0, 8, 0);
        passField = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(isFocusOwner() ? ACCENT : FIELD_BORDER);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        passField.setEchoChar('\u2022');
        passField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passField.setForeground(TEXT_DARK);
        passField.setBackground(FIELD_BG);
        passField.setOpaque(false);
        passField.setCaretColor(ACCENT);
        passField.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        passField.setPreferredSize(new Dimension(0, 48));
        passField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { passField.repaint(); }
            public void focusLost(FocusEvent e) { passField.repaint(); }
        });
        p.add(passField, gc);

        // Show password
        gc.gridy = 6; gc.insets = new Insets(0, 0, 20, 0);
        showPassBox = new JCheckBox("Show password");
        showPassBox.setOpaque(false);
        showPassBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPassBox.setForeground(TEXT_MID);
        showPassBox.setFocusPainted(false);
        showPassBox.addActionListener(e ->
            passField.setEchoChar(showPassBox.isSelected() ? (char) 0 : '\u2022'));
        p.add(showPassBox, gc);

        // Error label
        gc.gridy = 7; gc.insets = new Insets(0, 0, 12, 0);
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(errorLabel, gc);

        // Login button
        gc.gridy = 8; gc.insets = new Insets(0, 0, 0, 0);
        loginBtn = buildLoginButton();
        p.add(loginBtn, gc);

        // Footer
        gc.gridy = 9; gc.insets = new Insets(28, 0, 0, 0);
        JLabel footer = new JLabel("© 2025 LPG Express Management System", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footer.setForeground(new Color(0xCBD5E1));
        p.add(footer, gc);

        // Event listeners
        ActionListener doLogin = e -> attemptLogin();
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);
        userField.addActionListener(doLogin);
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXT_DARK);
        return l;
    }

    private JTextField buildLoginField(String placeholder, boolean isPass) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(isFocusOwner() ? ACCENT : FIELD_BORDER);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(TEXT_DARK);
        f.setBackground(FIELD_BG);
        f.setCaretColor(ACCENT);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        f.setPreferredSize(new Dimension(0, 48));

        // Placeholder
        f.setText(placeholder);
        f.setForeground(new Color(0xCBD5E1));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(TEXT_DARK);
                }
                f.repaint();
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(placeholder);
                    f.setForeground(new Color(0xCBD5E1));
                }
                f.repaint();
            }
        });
        return f;
    }

    private JButton buildLoginButton() {
        JButton btn = new JButton("SIGN IN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = getModel().isRollover() ? ACCENT_DARK : ACCENT;
                GradientPaint gp = new GradientPaint(0, 0, base, getWidth(), 0,
                    getModel().isRollover() ? ACCENT : ACCENT_GLOW);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Shine effect
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 12, 12);

                g2.setColor(TEXT_LIGHT);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(0, 50));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Login logic ──────────────────────────────────────────────
    private void attemptLogin() {
        String u  = userField.getText().trim();
        String pw = new String(passField.getPassword()).trim();

        if (u.isEmpty() || u.equals("Enter your username") || pw.isEmpty()) {
            showError("Username and password are required.");
            return;
        }

        DataStore ds = DataStore.get();
        DataStore.AdminAccount acc = ds.authenticate(u, pw);

        if (acc != null) {
            ds.logActivity(u, "Login", "Successful");
            dispose();
            if (acc.role.equals("Super Admin")) new SuperAdminDashboard(acc);
            else                                new AdminDashboard(acc);
        } else {
            showError("Invalid username or password. Please try again.");
            passField.setText("");
            shakeComponent(errorLabel);
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        shakeComponent(loginBtn);
    }

    private void shakeComponent(Component comp) {
        final int origX = comp.getLocation().x;
        final int[] count = {0};
        Timer t = new Timer(40, null);
        t.addActionListener(e -> {
            int dx = (count[0] % 2 == 0) ? 8 : -8;
            comp.setLocation(comp.getLocation().x + dx, comp.getLocation().y);
            if (++count[0] == 8) {
                comp.setLocation(origX, comp.getLocation().y);
                ((Timer) e.getSource()).stop();
            }
        });
        t.start();
    }

    // ── Entry point ───────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            try { DBConnection.get(); }
            catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                    "Cannot connect to the database.\n\nMake sure XAMPP MySQL is running, then try again.\n\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame();
        });
    }
}