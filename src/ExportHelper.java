import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * ExportHelper — date-filtered PDF and Excel export for:
 *   • Sales / Transaction reports
 *   • Delivery reports
 *   • Return / Damaged reports
 *   • Inventory snapshot
 *   • Revenue summary
 *
 * Every export begins with a modal date-range picker so large datasets
 * are never dumped into a single file.
 */
public class ExportHelper {

    // ── Report type constants ────────────────────────────────────
    public static final String RPT_SALES     = "Sales";
    public static final String RPT_DELIVERY  = "Delivery";
    public static final String RPT_RETURNS   = "Returns";
    public static final String RPT_INVENTORY = "Inventory";
    public static final String RPT_REVENUE   = "Revenue";

    // ── Column definitions per report type ───────────────────────
    private static final String[] HDR_SALES     = {"Txn #", "Order #", "Customer", "Amount (PHP)", "Payment", "Date"};
    private static final String[] HDR_DELIVERY  = {"Order #", "Customer", "Address", "Brand", "Rider", "Type", "Status", "Date"};
    private static final String[] HDR_RETURNS   = {"Req #", "Customer", "Brand", "Reason", "Status", "Rider", "Replacement", "Date"};
    private static final String[] HDR_INVENTORY = {"Brand", "Size", "Filled", "Empty", "Total", "Price/cyl"};
    private static final String[] HDR_REVENUE   = {"Period", "Revenue (PHP)", "Units Sold", "Transactions"};

    // ── Column widths (points, scaled to page) ───────────────────
    private static final int[] CW_SALES     = {55,  65, 130, 85,  80,  70};
    private static final int[] CW_DELIVERY  = {55,  90, 110, 75,  70,  60,  65, 60};
    private static final int[] CW_RETURNS   = {45,  90,  75, 110, 75,  75,  65, 60};
    private static final int[] CW_INVENTORY = {110, 55,  65, 65,  65,  80};
    private static final int[] CW_REVENUE   = {120, 130, 100, 115};

    // ════════════════════════════════════════════════════════════
    //  PUBLIC ENTRY POINTS
    // ════════════════════════════════════════════════════════════

    /** Show the date-range picker then export a Sales PDF. */
    public static void exportSalesPDF(Component parent) {
        DateRangeResult dr = showDateRangePicker(parent, RPT_SALES);
        if (dr == null) return;
        DataStore ds = DataStore.get();
        List<DataStore.Transaction> txns = ds.getTransactionsBetween(dr.from, dr.to);
        if (txns.isEmpty()) { JOptionPane.showMessageDialog(parent, "No transactions found in the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE); return; }
        String title = "Sales Report  |  " + dr.label;
        File file = chooseSaveFile(parent, "PDF", "pdf", "sales_report_" + dr.fileSuffix);
        if (file == null) return;
        exportPDF(parent, buildSalesRows(txns), HDR_SALES, CW_SALES, title, ds, file);
    }

    /** Show the date-range picker then export a Delivery PDF. */
    public static void exportDeliveryPDF(Component parent) {
        DateRangeResult dr = showDateRangePicker(parent, RPT_DELIVERY);
        if (dr == null) return;
        DataStore ds = DataStore.get();
        List<DataStore.Order> orders = ds.getOrdersBetween(dr.from, dr.to);
        if (orders.isEmpty()) { JOptionPane.showMessageDialog(parent, "No orders found in the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE); return; }
        String title = "Delivery Report  |  " + dr.label;
        File file = chooseSaveFile(parent, "PDF", "pdf", "delivery_report_" + dr.fileSuffix);
        if (file == null) return;
        exportPDF(parent, buildDeliveryRows(orders), HDR_DELIVERY, CW_DELIVERY, title, ds, file);
    }

    /** Show the date-range picker then export a Returns/Damaged PDF. */
    public static void exportReturnsPDF(Component parent) {
        DateRangeResult dr = showDateRangePicker(parent, RPT_RETURNS);
        if (dr == null) return;
        DataStore ds = DataStore.get();
        List<DataStore.ReturnRequest> reqs = ds.getReturnRequestsBetween(dr.from, dr.to);
        if (reqs.isEmpty()) { JOptionPane.showMessageDialog(parent, "No return requests found in the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE); return; }
        String title = "Returns / Damaged Report  |  " + dr.label;
        File file = chooseSaveFile(parent, "PDF", "pdf", "returns_report_" + dr.fileSuffix);
        if (file == null) return;
        exportPDF(parent, buildReturnsRows(reqs), HDR_RETURNS, CW_RETURNS, title, ds, file);
    }

    /** Export current inventory snapshot (no date range needed). */
    public static void exportInventoryPDF(Component parent) {
        DataStore ds = DataStore.get();
        String title = "Inventory Snapshot  |  " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        File file = chooseSaveFile(parent, "PDF", "pdf", "inventory_" + new SimpleDateFormat("yyyy_MM_dd").format(new Date()));
        if (file == null) return;
        exportPDF(parent, buildInventoryRows(ds), HDR_INVENTORY, CW_INVENTORY, title, ds, file);
    }

    /** Show date-range picker then export a Sales Excel. */
    public static void exportSalesExcel(Component parent) {
        DateRangeResult dr = showDateRangePicker(parent, RPT_SALES);
        if (dr == null) return;
        DataStore ds = DataStore.get();
        List<DataStore.Transaction> txns = ds.getTransactionsBetween(dr.from, dr.to);
        if (txns.isEmpty()) { JOptionPane.showMessageDialog(parent, "No transactions found in the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE); return; }
        File file = chooseSaveFile(parent, "Excel", "xlsx", "sales_report_" + dr.fileSuffix);
        if (file == null) return;
        try {
            writeXLSX(file, buildSalesRows(txns), HDR_SALES, "Sales Report", dr.label);
            JOptionPane.showMessageDialog(parent, "Excel saved to:\n" + file.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Excel export failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Legacy convenience wrappers (called from existing code) ──

    public static void exportPDF(Component parent,
                                  List<DataStore.Transaction> txns,
                                  String title) {
        DataStore ds = DataStore.get();
        File file = chooseSaveFile(parent, "PDF", "pdf", "sales_report");
        if (file == null) return;
        exportPDF(parent, buildSalesRows(txns), HDR_SALES, CW_SALES, title, ds, file);
    }

    public static void exportExcel(Component parent,
                                    List<DataStore.Transaction> txns,
                                    String title) {
        File file = chooseSaveFile(parent, "Excel", "xlsx", "sales_report");
        if (file == null) return;
        try {
            writeXLSX(file, buildSalesRows(txns), HDR_SALES, "Sales Report", title);
            JOptionPane.showMessageDialog(parent, "Excel saved to:\n" + file.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Excel export failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  DATE-RANGE PICKER DIALOG
    // ════════════════════════════════════════════════════════════

    public static class DateRangeResult {
        public final String from, to, label, fileSuffix;
        DateRangeResult(String from, String to, String label, String fileSuffix) {
            this.from = from; this.to = to; this.label = label; this.fileSuffix = fileSuffix;
        }
    }

    /**
     * Shows a modal dialog with preset buttons (Today / This Week / This Month /
     * This Year / Custom).  Returns null if the user cancels.
     */
    public static DateRangeResult showDateRangePicker(Component parent, String reportType) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(parent),
            "Select Date Range — " + reportType + " Report", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setSize(480, 320);
        d.setLocationRelativeTo(parent);
        d.setLayout(new BorderLayout(10, 10));
        d.setResizable(false);

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Calendar cal  = Calendar.getInstance();

        // ── Preset buttons ──────────────────────────────────────
        JPanel presets = new JPanel(new GridLayout(5, 1, 6, 6));
        presets.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Quick Select"),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JButton btnToday  = UIKit.outlineBtn("Today");
        JButton btnWeek   = UIKit.outlineBtn("This Week");
        JButton btnMonth  = UIKit.outlineBtn("This Month");
        JButton btnYear   = UIKit.outlineBtn("This Year");
        JButton btnCustom = UIKit.accentBtn("Custom Range");

        presets.add(btnToday); presets.add(btnWeek); presets.add(btnMonth);
        presets.add(btnYear);  presets.add(btnCustom);

        // ── Custom range fields ─────────────────────────────────
        JPanel customPanel = new JPanel(new GridBagLayout());
        customPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Custom Date Range"),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6); gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fromF = UIKit.formField(today);
        JTextField toF   = UIKit.formField(today);
        JLabel hint = new JLabel("Format: yyyy-MM-dd");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        hint.setForeground(UIKit.TEXT_MID);

        gc.gridx=0; gc.gridy=0; gc.weightx=0; customPanel.add(new JLabel("From:"), gc);
        gc.gridx=1; gc.weightx=1; customPanel.add(fromF, gc);
        gc.gridx=0; gc.gridy=1; gc.weightx=0; customPanel.add(new JLabel("To:"), gc);
        gc.gridx=1; gc.weightx=1; customPanel.add(toF, gc);
        gc.gridx=0; gc.gridy=2; gc.gridwidth=2; customPanel.add(hint, gc);

        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(UIKit.ACCENT4);
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gc.gridy=3; customPanel.add(errLbl, gc);

        // Result holder
        DateRangeResult[] result = {null};

        // ── Preset actions ──────────────────────────────────────
        btnToday.addActionListener(e -> {
            result[0] = new DateRangeResult(today, today, "Today (" + today + ")",
                new SimpleDateFormat("yyyy_MM_dd").format(new Date()));
            d.dispose();
        });
        btnWeek.addActionListener(e -> {
            Calendar c2 = Calendar.getInstance(); c2.set(Calendar.DAY_OF_WEEK, c2.getFirstDayOfWeek());
            String weekStart = new SimpleDateFormat("yyyy-MM-dd").format(c2.getTime());
            result[0] = new DateRangeResult(weekStart, today,
                "This Week (" + weekStart + " to " + today + ")",
                new SimpleDateFormat("yyyy_MM_").format(new Date()) + "week");
            d.dispose();
        });
        btnMonth.addActionListener(e -> {
            String monthStart = new SimpleDateFormat("yyyy-MM").format(new Date()) + "-01";
            String label = new SimpleDateFormat("MMMM yyyy").format(new Date());
            result[0] = new DateRangeResult(monthStart, today, label,
                new SimpleDateFormat("yyyy_MM").format(new Date()));
            d.dispose();
        });
        btnYear.addActionListener(e -> {
            String yearStart = new SimpleDateFormat("yyyy").format(new Date()) + "-01-01";
            String label = new SimpleDateFormat("yyyy").format(new Date());
            result[0] = new DateRangeResult(yearStart, today, "Year " + label, label);
            d.dispose();
        });
        btnCustom.addActionListener(e -> {
            String f = fromF.getText().trim(); String t = toF.getText().trim();
            if (!f.matches("\\d{4}-\\d{2}-\\d{2}") || !t.matches("\\d{4}-\\d{2}-\\d{2}")) {
                errLbl.setText("Invalid date format. Use yyyy-MM-dd."); return;
            }
            if (f.compareTo(t) > 0) { errLbl.setText("'From' date must be on or before 'To' date."); return; }
            result[0] = new DateRangeResult(f, t, f + " to " + t,
                f.replace("-","_") + "_to_" + t.replace("-","_"));
            d.dispose();
        });

        JButton cancel = UIKit.outlineBtn("Cancel");
        cancel.addActionListener(e -> d.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT)); south.add(cancel);

        d.add(presets, BorderLayout.WEST);
        d.add(customPanel, BorderLayout.CENTER);
        d.add(south, BorderLayout.SOUTH);
        d.setVisible(true);
        return result[0];
    }

    // ════════════════════════════════════════════════════════════
    //  ROW BUILDERS (one String[] per table row)
    // ════════════════════════════════════════════════════════════

    private static List<String[]> buildSalesRows(List<DataStore.Transaction> txns) {
        List<String[]> rows = new ArrayList<>();
        for (DataStore.Transaction t : txns)
            rows.add(new String[]{t.id, t.orderId, t.customerName,
                String.format("%.2f", t.amount), t.paymentMethod, t.date});
        return rows;
    }

    private static List<String[]> buildDeliveryRows(List<DataStore.Order> orders) {
        List<String[]> rows = new ArrayList<>();
        for (DataStore.Order o : orders)
            rows.add(new String[]{o.id, o.customerName, o.address, o.brand,
                o.riderName.isEmpty() ? "—" : o.riderName,
                o.deliveryType, o.status, o.date});
        return rows;
    }

    private static List<String[]> buildReturnsRows(List<DataStore.ReturnRequest> reqs) {
        List<String[]> rows = new ArrayList<>();
        for (DataStore.ReturnRequest r : reqs) {
            String reason = "Other".equals(r.returnReason) && r.otherReason != null && !r.otherReason.isEmpty()
                ? "Other: " + r.otherReason : r.returnReason;
            rows.add(new String[]{
                String.valueOf(r.requestId), r.customerName, r.brand, reason,
                r.requestStatus,
                r.riderName.isEmpty() ? "—" : r.riderName,
                r.replacementIssued ? "Yes" : "No",
                r.requestDate
            });
        }
        return rows;
    }

    private static List<String[]> buildInventoryRows(DataStore ds) {
        List<String[]> rows = new ArrayList<>();
        Map<String, Double> prices = ds.getPrices();
        for (DataStore.Product p : ds.getProducts())
            rows.add(new String[]{p.brand, p.size,
                String.valueOf(p.filled), String.valueOf(p.empty), String.valueOf(p.total()),
                String.format("%.2f", prices.getOrDefault(p.brand, 0.0))});
        return rows;
    }

    // ════════════════════════════════════════════════════════════
    //  PDF WRITER  (pure-Java, absolute-positioned cells)
    // ════════════════════════════════════════════════════════════

    private static void exportPDF(Component parent,
                                   List<String[]> rows, String[] headers, int[] colWidthPts,
                                   String reportTitle, DataStore ds, File file) {
        try {
            writeSimplePDF(file, rows, headers, colWidthPts, reportTitle, ds);
            JOptionPane.showMessageDialog(parent,
                "PDF saved to:\n" + file.getAbsolutePath(),
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                "PDF export failed:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private static void writeSimplePDF(File file,
                                        List<String[]> rows, String[] headers, int[] colWidthPts,
                                        String reportTitle, DataStore ds) throws IOException {
        String generated = "Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date())
            + "   |   " + ds.getBusinessName() + "   |   " + ds.getContactNo();

        final int pageW = 595, pageH = 842;
        final int mLeft = 36, mRight = 36, mTop = 36;
        final int tableW = pageW - mLeft - mRight;

        // Scale column widths
        int rawTotal = 0; for (int w : colWidthPts) rawTotal += w;
        int[] cw = new int[colWidthPts.length];
        for (int i = 0; i < colWidthPts.length; i++) cw[i] = colWidthPts[i] * tableW / rawTotal;

        final int titleAreaH = 48, hdrH = 18, dataRowH = 16, footerH = 20;
        final int usableH = pageH - mTop - titleAreaH - hdrH - footerH;
        final int rowsPerPage = Math.max(1, usableH / dataRowH);
        final int totalPages  = Math.max(1, (int) Math.ceil((double) rows.size() / rowsPerPage));

        List<byte[]> pageStreams = new ArrayList<>();

        for (int pg = 0; pg < totalPages; pg++) {
            StringBuilder cs = new StringBuilder();

            if (pg == 0) {
                int ty = pageH - mTop - 14;
                cs.append(textAt(mLeft, ty,      "/F1", 14, pdfEscape(reportTitle)));
                cs.append(textAt(mLeft, ty - 18, "/F2", 7,  pdfEscape(generated)));
            }

            int tableTop = pageH - mTop - titleAreaH;
            int hdrY     = tableTop - hdrH;

            // Header background
            cs.append(rgbFill(0.855f, 0.898f, 0.929f));
            cs.append(rect(mLeft, hdrY, tableW, hdrH));
            cs.append(rgbFill(0f, 0f, 0f));

            // Header text
            int x = mLeft;
            for (int c = 0; c < headers.length; c++) {
                cs.append(textAt(x + 3, hdrY + 5, "/F1", 8, pdfEscape(clip(headers[c], cw[c] - 6))));
                x += cw[c];
            }

            // Divider under header
            cs.append(rgbStroke(0.600f, 0.700f, 0.800f));
            cs.append("1 w\n" + mLeft + " " + hdrY + " m\n" + (mLeft + tableW) + " " + hdrY + " l S\n");
            cs.append(rgbStroke(0f, 0f, 0f));

            int startRow = pg * rowsPerPage;
            int endRow   = Math.min(startRow + rowsPerPage, rows.size());

            for (int r = startRow; r < endRow; r++) {
                int rowIdx = r - startRow;
                int rowY   = hdrY - (rowIdx + 1) * dataRowH;

                if (rowIdx % 2 == 0) {
                    cs.append(rgbFill(0.965f, 0.980f, 0.992f));
                    cs.append(rect(mLeft, rowY, tableW, dataRowH));
                    cs.append(rgbFill(0f, 0f, 0f));
                }

                x = mLeft;
                String[] row = rows.get(r);
                for (int c = 0; c < row.length && c < cw.length; c++) {
                    cs.append(textAt(x + 3, rowY + 4, "/F2", 7, pdfEscape(clip(row[c] != null ? row[c] : "", cw[c] - 6))));
                    x += cw[c];
                }
            }

            // Vertical separators
            cs.append(rgbStroke(0.867f, 0.906f, 0.937f));
            cs.append("0.5 w\n");
            x = mLeft;
            int tableBottom = hdrY - (endRow - startRow) * dataRowH;
            for (int c = 0; c < cw.length - 1; c++) {
                x += cw[c];
                cs.append(x + " " + tableTop + " m\n" + x + " " + tableBottom + " l S\n");
            }
            cs.append(rgbStroke(0f, 0f, 0f));

            // Footer
            String footer = "Page " + (pg + 1) + " of " + totalPages + "   |   " + reportTitle;
            cs.append(textAt(mLeft, mTop - 10, "/F2", 7, pdfEscape(clip(footer, tableW))));

            // Grand total row on last page (only for sales / numeric 4th col)
            if (pg == totalPages - 1 && !rows.isEmpty() && headers == HDR_SALES) {
                double grandTotal = 0;
                for (String[] row : rows)
                    try { grandTotal += Double.parseDouble(row[3]); } catch (Exception ignored) {}
                int totY = tableBottom - dataRowH;
                cs.append(rgbFill(0.855f, 0.898f, 0.929f));
                cs.append(rect(mLeft, totY, tableW, dataRowH));
                cs.append(rgbFill(0f, 0f, 0f));
                int totalLabelX = mLeft + cw[0] + cw[1];
                int totalValX   = totalLabelX + cw[2];
                cs.append(textAt(totalLabelX + 3, totY + 4, "/F1", 8, "TOTAL"));
                cs.append(textAt(totalValX   + 3, totY + 4, "/F1", 8,
                    pdfEscape("PHP " + String.format("%,.2f", grandTotal))));
            }

            pageStreams.add(cs.toString().getBytes("ISO-8859-1"));
        }

        // ── Assemble PDF binary ──────────────────────────────────
        try (OutputStream out = new FileOutputStream(file)) {
            List<Integer> offsets = new ArrayList<>();
            int offset = 0;

            byte[] header = "%PDF-1.4\n".getBytes("ISO-8859-1");
            out.write(header); offset += header.length;

            int pagesObjId    = 2;
            int firstPageId   = 3;
            int firstStreamId = firstPageId + totalPages;
            int fontF1Id      = firstStreamId + totalPages;
            int fontF2Id      = fontF1Id + 1;
            int totalObjs     = fontF2Id + 1;

            // Obj 1: Catalog
            offsets.add(offset);
            String catalog = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
            out.write(catalog.getBytes("ISO-8859-1")); offset += catalog.length();

            // Obj 2: Pages
            offsets.add(offset);
            StringBuilder pageRefs = new StringBuilder();
            for (int i = 0; i < totalPages; i++) pageRefs.append((firstPageId + i) + " 0 R ");
            String pages = "2 0 obj\n<< /Type /Pages /Count " + totalPages + " /Kids ["
                         + pageRefs + "] >>\nendobj\n";
            out.write(pages.getBytes("ISO-8859-1")); offset += pages.length();

            for (int pg = 0; pg < totalPages; pg++) {
                offsets.add(offset);
                String pageObj = (firstPageId + pg) + " 0 obj\n"
                    + "<< /Type /Page /Parent 2 0 R\n"
                    + "/MediaBox [0 0 " + pageW + " " + pageH + "]\n"
                    + "/Contents " + (firstStreamId + pg) + " 0 R\n"
                    + "/Resources << /Font << /F1 " + fontF1Id + " 0 R /F2 " + fontF2Id + " 0 R >> >>\n"
                    + ">>\nendobj\n";
                out.write(pageObj.getBytes("ISO-8859-1")); offset += pageObj.length();
            }

            for (int pg = 0; pg < totalPages; pg++) {
                offsets.add(offset);
                byte[] stream = pageStreams.get(pg);
                String streamHdr = (firstStreamId + pg) + " 0 obj\n<< /Length " + stream.length + " >>\nstream\n";
                out.write(streamHdr.getBytes("ISO-8859-1")); offset += streamHdr.length();
                out.write(stream); offset += stream.length;
                String streamTail = "\nendstream\nendobj\n";
                out.write(streamTail.getBytes("ISO-8859-1")); offset += streamTail.length();
            }

            offsets.add(offset);
            String f1 = fontF1Id + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n";
            out.write(f1.getBytes("ISO-8859-1")); offset += f1.length();

            offsets.add(offset);
            String f2 = fontF2Id + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n";
            out.write(f2.getBytes("ISO-8859-1")); offset += f2.length();

            int xrefOffset = offset;
            StringBuilder xref = new StringBuilder("xref\n0 " + totalObjs + "\n");
            xref.append("0000000000 65535 f \n");
            for (int off : offsets) xref.append(String.format("%010d 00000 n \n", off));
            out.write(xref.toString().getBytes("ISO-8859-1"));

            String trailer = "trailer\n<< /Size " + totalObjs + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n";
            out.write(trailer.getBytes("ISO-8859-1"));
        }
    }

    // ── PDF helpers ──────────────────────────────────────────────
    private static String textAt(int ax, int ay, String font, int size, String text) {
        return "BT\n" + font + " " + size + " Tf\n1 0 0 1 " + ax + " " + ay + " Tm\n(" + text + ") Tj\nET\n";
    }
    private static String rect(int x, int y, int w, int h) { return x + " " + y + " " + w + " " + h + " re f\n"; }
    private static String rgbFill  (float r, float g, float b) { return String.format("%.3f %.3f %.3f rg%n", r, g, b); }
    private static String rgbStroke(float r, float g, float b) { return String.format("%.3f %.3f %.3f RG%n", r, g, b); }
    private static String clip(String s, int maxPts) {
        if (s == null) return "";
        int maxChars = Math.max(3, maxPts / 5);
        return s.length() <= maxChars ? s : s.substring(0, maxChars - 2) + "..";
    }
    private static String pdfEscape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if      (c == '\\') sb.append("\\\\");
            else if (c == '(')  sb.append("\\(");
            else if (c == ')')  sb.append("\\)");
            else if (c < 256)   sb.append(c);
        }
        return sb.toString();
    }

    // ════════════════════════════════════════════════════════════
    //  EXCEL (XLSX — minimal ZIP/XML, no external library)
    // ════════════════════════════════════════════════════════════

    private static void writeXLSX(File file, List<String[]> dataRows,
                                   String[] headers, String sheetName, String title) throws IOException {
        try (java.util.zip.ZipOutputStream zos =
                new java.util.zip.ZipOutputStream(new FileOutputStream(file))) {
            zos.putNextEntry(new java.util.zip.ZipEntry("[Content_Types].xml"));
            zos.write(contentTypesXml().getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("_rels/.rels"));
            zos.write(relsXml().getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("xl/workbook.xml"));
            zos.write(workbookXml(sheetName).getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("xl/_rels/workbook.xml.rels"));
            zos.write(workbookRelsXml().getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("xl/styles.xml"));
            zos.write(stylesXml().getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("xl/sharedStrings.xml"));
            zos.write(sharedStringsXml().getBytes("UTF-8")); zos.closeEntry();
            zos.putNextEntry(new java.util.zip.ZipEntry("xl/worksheets/sheet1.xml"));
            zos.write(sheetXml(title, dataRows, headers).getBytes("UTF-8")); zos.closeEntry();
        }
    }

    private static String contentTypesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + "<Default Extension=\"xml\"  ContentType=\"application/xml\"/>"
            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
            + "<Override PartName=\"/xl/sharedStrings.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml\"/>"
            + "</Types>";
    }
    private static String relsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
            + "</Relationships>";
    }
    private static String workbookXml(String sn) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
            + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
            + "<sheets><sheet name=\"" + xmlEscape(sn) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
            + "</workbook>";
    }
    private static String workbookRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
            + "<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings\" Target=\"sharedStrings.xml\"/>"
            + "</Relationships>";
    }
    private static String stylesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<fonts count=\"2\"><font><sz val=\"10\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"10\"/><name val=\"Calibri\"/></font></fonts>"
            + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF3A8FC1\"/></patternFill></fill></fills>"
            + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"2\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\"/>"
            + "</cellXfs></styleSheet>";
    }
    private static String sharedStringsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<sst xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" count=\"0\" uniqueCount=\"0\"/>";
    }
    private static String sheetXml(String title, List<String[]> rows, String[] headers) {
        String[] COLS = {"A","B","C","D","E","F","G","H","I","J"};
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        int rn = 1;
        sb.append("<row r=\"").append(rn).append("\">").append(inlineCell("A", rn, title, true)).append("</row>"); rn++;
        sb.append("<row r=\"").append(rn).append("\">").append(inlineCell("A", rn,
            "Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()), false)).append("</row>"); rn++;
        sb.append("<row r=\"").append(rn++).append("\"></row>");
        // header row
        sb.append("<row r=\"").append(rn).append("\">");
        for (int c = 0; c < headers.length; c++) sb.append(inlineCell(COLS[c], rn, headers[c], true));
        sb.append("</row>"); rn++;
        // data
        for (String[] row : rows) {
            sb.append("<row r=\"").append(rn).append("\">");
            for (int c = 0; c < row.length && c < COLS.length; c++)
                sb.append(inlineCell(COLS[c], rn, row[c] != null ? row[c] : "", false));
            sb.append("</row>"); rn++;
        }
        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }
    private static String inlineCell(String col, int row, String value, boolean bold) {
        return "<c r=\"" + col + row + "\" t=\"inlineStr\" s=\"" + (bold ? 1 : 0) + "\">"
             + "<is><t>" + xmlEscape(value) + "</t></is></c>";
    }
    private static String xmlEscape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&apos;");
    }

    // ════════════════════════════════════════════════════════════
    //  FILE CHOOSER
    // ════════════════════════════════════════════════════════════
    private static File chooseSaveFile(Component parent, String label, String ext, String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save " + label + " File");
        fc.setFileFilter(new FileNameExtensionFilter(label + " Files (*." + ext + ")", ext));
        fc.setSelectedFile(new File(defaultName + "." + ext));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ext)) f = new File(f.getAbsolutePath() + "." + ext);
        return f;
    }
}