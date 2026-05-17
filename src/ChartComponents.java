import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class ChartComponents {

    // ─── Line / Bar chart ────────────────────────────────────────
    public static class LineBarChart extends JPanel {
        private double[] dataA, dataB;
        private String[] labels;
        private String labelA, labelB;
        private boolean isLine;
        private Color colA, colB;

        public LineBarChart(double[] a, double[] b, String[] lbl,
                            String la, String lb, boolean line, Color ca, Color cb) {
            dataA = a; dataB = b; labels = lbl;
            labelA = la; labelB = lb;
            isLine = line; colA = ca; colB = cb;
            setOpaque(true);
            setBackground(UIKit.CARD_BG);
            setPreferredSize(new Dimension(0, 180));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (dataA == null || dataA.length == 0) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,      RenderingHints.VALUE_STROKE_PURE);

            int W = getWidth(), H = getHeight();
            if (W == 0 || H == 0) { g2.dispose(); return; }

            int padL = 56, padR = 20, padT = 28, padB = 34;
            int cW = W - padL - padR, cH = H - padT - padB;
            if (cW <= 0 || cH <= 0) { g2.dispose(); return; }
            int n = dataA.length;

            // Compute max
            double maxV = 0;
            for (double v : dataA) maxV = Math.max(maxV, v);
            if (dataB != null) for (double v : dataB) maxV = Math.max(maxV, v);
            if (maxV == 0) maxV = 1;
            double mag = Math.pow(10, Math.floor(Math.log10(maxV)));
            maxV = Math.ceil(maxV / mag) * mag;

            // Background
            g2.setColor(UIKit.CARD_BG);
            g2.fillRect(0, 0, W, H);

            // Grid lines
            for (int i = 0; i <= 4; i++) {
                int y = padT + cH - (int)(cH * i / 4.0);
                // Grid line
                g2.setColor(new Color(0xE8EDF2));
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                    1f, new float[]{4, 4}, 0));
                g2.drawLine(padL, y, padL + cW, y);
                // Y-axis label
                g2.setStroke(new BasicStroke(1));
                g2.setColor(new Color(0x94A3B8));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                String yLbl = maxV >= 10000
                    ? String.format("%.0fk", maxV * i / 4 / 1000)
                    : String.format("%.0f", maxV * i / 4);
                FontMetrics yfm = g2.getFontMetrics();
                g2.drawString(yLbl, padL - yfm.stringWidth(yLbl) - 6, y + 4);
            }

            // Left axis line
            g2.setColor(new Color(0xE2E8F0));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(padL, padT, padL, padT + cH);

            int step = n > 1 ? cW / (n - 1) : cW;

            if (isLine) {
                // Area fill under line
                if (dataB == null) {
                    int[] xs = new int[n], ys = new int[n];
                    for (int i = 0; i < n; i++) {
                        xs[i] = padL + (n > 1 ? i * step : cW / 2);
                        ys[i] = padT + cH - (int)(cH * dataA[i] / maxV);
                    }
                    int[] polyX = new int[n + 2];
                    int[] polyY = new int[n + 2];
                    for (int i = 0; i < n; i++) { polyX[i] = xs[i]; polyY[i] = ys[i]; }
                    polyX[n]   = xs[n-1]; polyY[n]   = padT + cH;
                    polyX[n+1] = xs[0];   polyY[n+1] = padT + cH;
                    Color areaColor = new Color(colA.getRed(), colA.getGreen(), colA.getBlue(), 28);
                    g2.setColor(areaColor);
                    g2.fillPolygon(polyX, polyY, n + 2);
                }
                drawLineSet(g2, dataA, maxV, padL, padT, cH, step, colA, n);
                if (dataB != null) drawLineSet(g2, dataB, maxV, padL, padT, cH, step, colB, n);
            } else {
                // Bar chart
                int bGap = 4;
                int bW = Math.max(8, (n > 1 ? step : cW) / (dataB != null ? 3 : 2) - bGap);
                for (int i = 0; i < n; i++) {
                    int x = padL + (n > 1 ? i * step : cW / 2);
                    int h1 = (int)(cH * dataA[i] / maxV);
                    // Bar shadow
                    g2.setColor(new Color(colA.getRed(), colA.getGreen(), colA.getBlue(), 20));
                    g2.fillRoundRect(x - bW + 2, padT + cH - h1 + 2, bW, h1, 4, 4);
                    // Main bar
                    g2.setColor(colA);
                    g2.fillRoundRect(x - bW, padT + cH - h1, bW, h1, 4, 4);
                    if (dataB != null && colB != null) {
                        int h2 = (int)(cH * dataB[i] / maxV);
                        g2.setColor(colB);
                        g2.fillRoundRect(x + 2, padT + cH - h2, bW, h2, 4, 4);
                    }
                }
            }

            // X-axis labels
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int i = 0; i < n; i++) {
                int x = padL + (n > 1 ? i * step : cW / 2);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(labels[i], x - fm.stringWidth(labels[i]) / 2, H - 8);
            }

            // Legend
            if (labelA != null) {
                int lx = padL + 4, ly = 10;
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                g2.setColor(colA);
                g2.fillRoundRect(lx, ly, 10, 8, 3, 3);
                g2.setColor(new Color(0x475569));
                g2.drawString(labelA, lx + 14, ly + 8);
                if (labelB != null && dataB != null && colB != null) {
                    lx += 80;
                    g2.setColor(colB);
                    g2.fillRoundRect(lx, ly, 10, 8, 3, 3);
                    g2.setColor(new Color(0x475569));
                    g2.drawString(labelB, lx + 14, ly + 8);
                }
            }
            g2.dispose();
        }

        private void drawLineSet(Graphics2D g2, double[] data, double maxV,
                                  int padL, int padT, int cH, int step, Color col, int n) {
            if (n == 0) return;
            int[] xs = new int[n], ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = padL + (n > 1 ? i * step : 0);
                ys[i] = padT + cH - (int)(cH * data[i] / maxV);
            }

            // Draw line
            g2.setColor(col);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < n - 1; i++)
                g2.drawLine(xs[i], ys[i], xs[i+1], ys[i+1]);

            // Draw dots with white center
            for (int i = 0; i < n; i++) {
                g2.setColor(col);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(UIKit.CARD_BG);
                g2.fillOval(xs[i] - 2, ys[i] - 2, 5, 5);
            }
        }
    }

    // ─── Donut / Pie chart ───────────────────────────────────────
    public static class DonutChart extends JPanel {
        private int[] values;
        private String[] labels;
        private Color[] colors;

        public DonutChart(int[] vals, String[] lbls, Color[] cols) {
            values = vals; labels = lbls; colors = cols;
            setOpaque(true);
            setBackground(UIKit.CARD_BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();
            if (W == 0 || H == 0) { g2.dispose(); return; }

            g2.setColor(UIKit.CARD_BG);
            g2.fillRect(0, 0, W, H);

            int d = Math.min(W / 2 - 14, H - 50);
            if (d < 20) { g2.dispose(); return; }
            int x = W / 4 - d / 2, y = (H - d) / 2;

            int total = 0;
            for (int v : values) total += v;
            if (total == 0) {
                g2.setColor(new Color(0xE2E8F0));
                g2.fillOval(x, y, d, d);
                g2.setColor(UIKit.CARD_BG);
                int inner = (int)(d * 0.55);
                g2.fillOval(x + d/2 - inner/2, y + d/2 - inner/2, inner, inner);
                g2.dispose();
                return;
            }

            // Draw segments with gap
            int start = -90;
            for (int i = 0; i < values.length; i++) {
                int angle = (int) Math.round(values[i] * 360.0 / total);
                if (angle == 0) continue;
                // Subtle shadow
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillArc(x+1, y+2, d, d, start, angle);
                g2.setColor(colors[i % colors.length]);
                g2.fillArc(x, y, d, d, start, angle);
                // Gap between segments
                g2.setColor(UIKit.CARD_BG);
                g2.setStroke(new BasicStroke(2));
                double midAngle = Math.toRadians(start + angle / 2.0);
                int cx2 = x + d / 2, cy2 = y + d / 2, r2 = d / 2;
                g2.drawLine(cx2, cy2, (int)(cx2 + r2 * Math.cos(midAngle)), (int)(cy2 - r2 * Math.sin(midAngle)));
                start += angle;
            }

            // Donut hole
            g2.setColor(UIKit.CARD_BG);
            int inner = (int)(d * 0.52);
            g2.fillOval(x + d/2 - inner/2, y + d/2 - inner/2, inner, inner);

            // Center label
            g2.setColor(UIKit.TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            String totStr = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(totStr, x + d/2 - fm.stringWidth(totStr)/2, y + d/2 + 5);
            g2.setColor(UIKit.TEXT_MID);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.drawString("TOTAL", x + d/2 - 13, y + d/2 + 18);

            // Legend (right side)
            int lx = W / 2 + 14, ly = y + 6;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int i = 0; i < labels.length && i < values.length; i++) {
                if (values[i] == 0) continue;
                Color col = colors[i % colors.length];
                // Colored square
                g2.setColor(col);
                g2.fillRoundRect(lx, ly + i * 20, 10, 10, 3, 3);
                // Label text
                g2.setColor(UIKit.TEXT_MID);
                int pct = (int) Math.round(values[i] * 100.0 / total);
                String legendText = labels[i] + " (" + pct + "%)";
                if (legendText.length() > 22) legendText = legendText.substring(0, 20) + "..";
                g2.drawString(legendText, lx + 14, ly + i * 20 + 9);
            }
            g2.dispose();
        }
    }

    // ─── Horizontal bar chart for brand sales ────────────────────
    public static JPanel brandBarRows(Map<String, Integer> data) {
        JPanel list = new JPanel();
        list.setOpaque(true);
        list.setBackground(UIKit.CARD_BG);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        int max = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (max == 0) max = 1;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            list.add(barRow(e.getKey(), e.getValue(), max));
            list.add(Box.createVerticalStrut(8));
        }
        return list;
    }

    private static JPanel barRow(String name, int v, int max) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(true);
        row.setBackground(UIKit.CARD_BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        nameLbl.setForeground(UIKit.TEXT_MID);
        nameLbl.setPreferredSize(new Dimension(96, 0));
        row.add(nameLbl, BorderLayout.WEST);

        JPanel barWrapper = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Track
                g2.setColor(UIKit.CONTENT_BG);
                g2.fillRoundRect(0, (getHeight()-8)/2, getWidth(), 8, 4, 4);
                // Fill
                int fillW = max > 0 ? (int)(getWidth() * v / (double)max) : 0;
                if (fillW > 4) {
                    GradientPaint gp = new GradientPaint(0, 0, UIKit.ACCENT, fillW, 0,
                        new Color(UIKit.ACCENT.getRed(), UIKit.ACCENT.getGreen(), UIKit.ACCENT.getBlue(), 180));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, (getHeight()-8)/2, fillW, 8, 4, 4);
                }
                g2.dispose();
            }
        };
        barWrapper.setOpaque(false);
        barWrapper.setPreferredSize(new Dimension(0, 20));
        row.add(barWrapper, BorderLayout.CENTER);

        JLabel valLbl = new JLabel(String.valueOf(v));
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        valLbl.setForeground(UIKit.TEXT_DARK);
        valLbl.setPreferredSize(new Dimension(36, 0));
        valLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(valLbl, BorderLayout.EAST);
        return row;
    }
}