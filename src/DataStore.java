import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

public class DataStore {

    // ── Singleton ────────────────────────────────────────────────
    private static DataStore instance;
    public static DataStore get() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ── Constants ────────────────────────────────────────────────
    public static final String[] BRANDS = {
        "Shine Gaz", "Regasco", "Equi Gaz", "Town Gaz", "Luzon Gas", "Superkalan"
    };
    public static final String[] SIZES              = {"11kg", "22kg"};
    public static final String[] ORDER_STATUSES     = {"Pending", "Out for Delivery", "Delivered", "Cancelled"};
    public static final String[] PAYMENT_METHODS    = {"Cash", "GCash", "PayMaya"};
    public static final String[] PAYMENT_STATUSES   = {"Unpaid", "Paid"};
    public static final String[] RIDER_STATUSES     = {"Available", "Busy", "Off-duty"};
    public static final String[] DELIVERY_TYPES     = {"Delivery", "Self-Pickup"};

    // ── Return reason dropdown ────────────────────────────────────
    public static final String[] RETURN_REASONS = {
        "Damaged Cylinder",
        "Gas Leakage",
        "Not Full",
        "Defective Valve",
        "Wrong Cylinder",
        "Wrong Product",
        "Expired Seal",
        "Other"
    };

    // ── Cylinder statuses (full lifecycle) ────────────────────────
    public static final String CYL_AVAILABLE        = "Available";
    public static final String CYL_WITH_CUSTOMER    = "With_Customer";
    public static final String CYL_IN_DELIVERY      = "In_Delivery";
    public static final String CYL_RETURN_PENDING   = "Return_Pending";
    public static final String CYL_UNDER_INSPECTION = "Under_Inspection";
    public static final String CYL_FOR_REPAIR       = "For_Repair";
    public static final String CYL_DISCARDED        = "Discarded";
    public static final String CYL_REPLACED         = "Replaced";

    /** Statuses meaning the cylinder is still at a customer's premises */
    public static final String[] CYL_OUTSTANDING = {CYL_WITH_CUSTOMER, CYL_RETURN_PENDING};

    /** Statuses that block a cylinder from being selected in a new defect return request */
    public static final String[] CYL_CLOSED = {
        CYL_AVAILABLE, CYL_UNDER_INSPECTION, CYL_FOR_REPAIR, CYL_DISCARDED, CYL_REPLACED
    };

    // ── Return-request lifecycle ──────────────────────────────────
    public static final String[] RETURN_REQUEST_STATUSES = {
        "Pending", "Approved", "Assigned", "PickedUp", "Delivered", "Completed", "Rejected"
    };

    // ── Inspection outcomes ──────────────────────────────────────
    public static final String[] INSPECTION_OUTCOMES = {
        CYL_AVAILABLE, "For_Repair", "Discarded"
    };

    // ── Normal return condition ──────────────────────────────────
    public static final String[] RETURN_CONDITIONS = {"Empty"};

    // ── Period constants ─────────────────────────────────────────
    public static final String PERIOD_DAILY   = "Daily";
    public static final String PERIOD_MONTHLY = "Monthly";
    public static final String PERIOD_YEARLY  = "Yearly";

    // ── Cached settings ──────────────────────────────────────────
    private String businessName    = "LPG Express";
    private String businessAddress = "Valenzuela City, Metro Manila";
    private String contactNo       = "+63 912 345 6789";
    private double deliveryFee     = 50.0;
    private int    lowStockAlert   = 10;

    private DataStore() { loadSettings(); }

    // ════════════════════════════════════════════════════════════
    //  SETTINGS
    // ════════════════════════════════════════════════════════════
    private void loadSettings() {
        String sql = "SELECT SettingKey, SettingValue FROM SETTINGS";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                switch (rs.getString("SettingKey")) {
                    case "business_name":    businessName    = rs.getString("SettingValue"); break;
                    case "business_address": businessAddress = rs.getString("SettingValue"); break;
                    case "contact_no":       contactNo       = rs.getString("SettingValue"); break;
                    case "delivery_fee":     deliveryFee     = Double.parseDouble(rs.getString("SettingValue")); break;
                    case "low_stock_alert":  lowStockAlert   = Integer.parseInt(rs.getString("SettingValue")); break;
                }
            }
        } catch (SQLException e) { System.err.println("[DataStore] loadSettings: " + e.getMessage()); }
    }

    private void saveSetting(String key, String value) {
        String sql = "INSERT INTO SETTINGS (SettingKey, SettingValue) VALUES (?,?) "
                   + "ON DUPLICATE KEY UPDATE SettingValue = VALUES(SettingValue)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, key); ps.setString(2, value); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] saveSetting: " + e.getMessage()); }
    }

    public String getBusinessName()    { return businessName; }
    public String getBusinessAddress() { return businessAddress; }
    public String getContactNo()       { return contactNo; }
    public double getDeliveryFee()     { return deliveryFee; }
    public int    getLowStockAlert()   { return lowStockAlert; }

    public void setBusinessName(String v)    { businessName = v;    saveSetting("business_name", v); }
    public void setBusinessAddress(String v) { businessAddress = v; saveSetting("business_address", v); }
    public void setContactNo(String v)       { contactNo = v;       saveSetting("contact_no", v); }
    public void setDeliveryFee(double v)     { deliveryFee = v;     saveSetting("delivery_fee", String.valueOf(v)); }
    public void setLowStockAlert(int v)      { lowStockAlert = v;   saveSetting("low_stock_alert", String.valueOf(v)); }

    // ════════════════════════════════════════════════════════════
    //  ADMIN ACCOUNTS  (USERS table)
    // ════════════════════════════════════════════════════════════
    public List<AdminAccount> getAccounts() {
        List<AdminAccount> list = new ArrayList<>();
        String sql = "SELECT UserID, Fullname, Username, Email, Password, Role FROM USERS ORDER BY UserID";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new AdminAccount(
                    rs.getString("Fullname"), rs.getString("Username"),
                    rs.getString("Email"),    rs.getString("Password"),
                    rs.getString("Role"),     rs.getInt("UserID")));
        } catch (SQLException e) { System.err.println("[DataStore] getAccounts: " + e.getMessage()); }
        return list;
    }

    public AdminAccount authenticate(String username, String plainPassword) {
        String sql = "SELECT UserID, Fullname, Username, Email, Password, Role "
                   + "FROM USERS WHERE Username=? AND Status='Active'";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Password");
                    if (PasswordUtil.matches(plainPassword, storedHash))
                        return new AdminAccount(
                            rs.getString("Fullname"), rs.getString("Username"),
                            rs.getString("Email"),    storedHash,
                            rs.getString("Role"),     rs.getInt("UserID"));
                }
            }
        } catch (SQLException e) { System.err.println("[DataStore] authenticate: " + e.getMessage()); }
        return null;
    }

    public void addAccount(AdminAccount a) {
        String sql = "INSERT INTO USERS (Fullname, Username, Email, Password, Role, Status) VALUES (?,?,?,?,?,'Active')";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.name); ps.setString(2, a.username);
            ps.setString(3, a.email); ps.setString(4, PasswordUtil.hash(a.password)); ps.setString(5, a.role);
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) a.userId = gk.getInt(1); }
        } catch (SQLException e) { System.err.println("[DataStore] addAccount: " + e.getMessage()); }
    }

    public void updateAccount(AdminAccount a) {
        boolean changePass = a.password != null && !a.password.isEmpty() && a.password.length() != 64;
        String sql = "UPDATE USERS SET Fullname=?, Username=?, Email=?, Role=?"
                   + (changePass ? ", Password=?" : "") + " WHERE UserID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, a.name); ps.setString(2, a.username);
            ps.setString(3, a.email); ps.setString(4, a.role);
            if (changePass) { ps.setString(5, PasswordUtil.hash(a.password)); ps.setInt(6, a.userId); }
            else             { ps.setInt(5, a.userId); }
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] updateAccount: " + e.getMessage()); }
    }

    public void deleteAccount(AdminAccount a) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "DELETE FROM USERS WHERE UserID=?")) {
            ps.setInt(1, a.userId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] deleteAccount: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  RIDERS
    // ════════════════════════════════════════════════════════════
    public List<Rider> getRiders() {
        List<Rider> list = new ArrayList<>();
        String sql = "SELECT RiderID, Name, ContactNo, Status FROM RIDERS ORDER BY RiderID";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Rider(rs.getInt("RiderID"), rs.getString("Name"),
                                   rs.getString("ContactNo"), rs.getString("Status")));
        } catch (SQLException e) { System.err.println("[DataStore] getRiders: " + e.getMessage()); }
        return list;
    }

    public List<Rider> getAvailableRiders() {
        List<Rider> list = new ArrayList<>();
        String sql = "SELECT RiderID, Name, ContactNo, Status FROM RIDERS WHERE Status='Available' ORDER BY Name";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Rider(rs.getInt("RiderID"), rs.getString("Name"),
                                   rs.getString("ContactNo"), rs.getString("Status")));
        } catch (SQLException e) { System.err.println("[DataStore] getAvailableRiders: " + e.getMessage()); }
        return list;
    }

    public void addRider(Rider r) {
        String sql = "INSERT INTO RIDERS (Name, ContactNo, Status) VALUES (?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.name); ps.setString(2, r.contactNo); ps.setString(3, r.status);
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) r.riderId = gk.getInt(1); }
        } catch (SQLException e) { System.err.println("[DataStore] addRider: " + e.getMessage()); }
    }

    public void updateRider(Rider r) {
        String sql = "UPDATE RIDERS SET Name=?, ContactNo=?, Status=? WHERE RiderID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, r.name); ps.setString(2, r.contactNo);
            ps.setString(3, r.status); ps.setInt(4, r.riderId);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] updateRider: " + e.getMessage()); }
    }

    public void deleteRider(Rider r) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE ORDERS SET RiderID=NULL WHERE RiderID=?")) {
            ps.setInt(1, r.riderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] deleteRider (unlink): " + e.getMessage()); }
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "DELETE FROM RIDERS WHERE RiderID=?")) {
            ps.setInt(1, r.riderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] deleteRider: " + e.getMessage()); }
    }

    public void assignRider(String orderId, int riderId) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE ORDERS SET RiderID=?, Status='Out for Delivery' WHERE OrderID=?")) {
            ps.setInt(1, riderId); ps.setString(2, orderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] assignRider (order): " + e.getMessage()); }
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RIDERS SET Status='Busy' WHERE RiderID=?")) {
            ps.setInt(1, riderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] assignRider (rider): " + e.getMessage()); }
    }

    public void freeRider(int riderId) {
        if (riderId <= 0) return;
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RIDERS SET Status='Available' WHERE RiderID=?")) {
            ps.setInt(1, riderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] freeRider: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  PRODUCTS
    // ════════════════════════════════════════════════════════════
    public List<Product> getProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT ProductID, ProductName, Category, Price, StockQty, EmptyQty, LowStockThreshold FROM PRODUCTS ORDER BY ProductID";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Product(
                    rs.getInt("ProductID"), rs.getString("ProductName"),
                    rs.getString("Category"), rs.getInt("StockQty"),
                    rs.getInt("EmptyQty"), rs.getDouble("Price")));
        } catch (SQLException e) { System.err.println("[DataStore] getProducts: " + e.getMessage()); }
        return list;
    }

    public Product getProduct(String brand) {
        String sql = "SELECT ProductID, ProductName, Category, Price, StockQty, EmptyQty FROM PRODUCTS WHERE ProductName=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, brand);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Product(rs.getInt("ProductID"), rs.getString("ProductName"),
                        rs.getString("Category"), rs.getInt("StockQty"), rs.getInt("EmptyQty"), rs.getDouble("Price"));
            }
        } catch (SQLException e) { System.err.println("[DataStore] getProduct: " + e.getMessage()); }
        return null;
    }

    public void addProduct(Product p) {
        String sql = "INSERT INTO PRODUCTS (ProductName, Category, Price, StockQty, EmptyQty, LowStockThreshold) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.brand); ps.setString(2, p.size);
            ps.setDouble(3, p.price); ps.setInt(4, p.filled);
            ps.setInt(5, p.empty); ps.setInt(6, lowStockAlert);
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) p.productId = gk.getInt(1); }
        } catch (SQLException e) { System.err.println("[DataStore] addProduct: " + e.getMessage()); }
    }

    public void updateProduct(Product p) {
        String sql = "UPDATE PRODUCTS SET ProductName=?, Category=?, Price=?, StockQty=?, EmptyQty=? WHERE ProductID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, p.brand); ps.setString(2, p.size);
            ps.setDouble(3, p.price); ps.setInt(4, p.filled);
            ps.setInt(5, p.empty); ps.setInt(6, p.productId);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] updateProduct: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  PRICES
    // ════════════════════════════════════════════════════════════
    public Map<String, Double> getPrices() {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT ProductName, Price FROM PRODUCTS";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("ProductName"), rs.getDouble("Price"));
        } catch (SQLException e) { System.err.println("[DataStore] getPrices: " + e.getMessage()); }
        return map;
    }

    public void setPrice(String brand, double price) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE PRODUCTS SET Price=? WHERE ProductName=?")) {
            ps.setDouble(1, price); ps.setString(2, brand); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] setPrice: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  REGULAR CUSTOMERS
    // ════════════════════════════════════════════════════════════
    public List<RegularCustomer> getCustomers() {
        List<RegularCustomer> list = new ArrayList<>();
        String sql = "SELECT CustomerID, Name, Address FROM CUSTOMERS ORDER BY Name";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new RegularCustomer(rs.getInt("CustomerID"), rs.getString("Name"), rs.getString("Address")));
        } catch (SQLException e) { System.err.println("[DataStore] getCustomers: " + e.getMessage()); }
        return list;
    }

    public boolean customerExists(String name) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "SELECT COUNT(*) FROM CUSTOMERS WHERE Name=?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { System.err.println("[DataStore] customerExists: " + e.getMessage()); }
        return false;
    }

    public void addCustomer(RegularCustomer c) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "INSERT INTO CUSTOMERS (Name, Address) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.name); ps.setString(2, c.address); ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) c.customerId = gk.getInt(1); }
        } catch (SQLException e) { System.err.println("[DataStore] addCustomer: " + e.getMessage()); }
    }

    public void updateCustomer(RegularCustomer c) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE CUSTOMERS SET Name=?, Address=? WHERE CustomerID=?")) {
            ps.setString(1, c.name); ps.setString(2, c.address); ps.setInt(3, c.customerId);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] updateCustomer: " + e.getMessage()); }
    }

    public void deleteCustomer(RegularCustomer c) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "DELETE FROM CUSTOMERS WHERE CustomerID=?")) {
            ps.setInt(1, c.customerId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] deleteCustomer: " + e.getMessage()); }
    }

    public List<Order> getOrdersByCustomer(String customerName) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.OrderID, o.CustomerName, o.Address, p.ProductName, o.Size, "
                   + "o.Quantity, o.PricePerUnit, o.DeliveryFee, o.TotalAmount, o.Status, "
                   + "o.OrderDate, o.RiderID, o.PaymentMethod, o.DeliveryType, o.PaymentStatus, "
                   + "COALESCE(r.Name,'') AS RiderName "
                   + "FROM ORDERS o JOIN PRODUCTS p ON o.ProductID = p.ProductID "
                   + "LEFT JOIN RIDERS r ON o.RiderID = r.RiderID "
                   + "WHERE o.CustomerName=? ORDER BY o.OrderDate DESC, o.OrderID DESC";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, customerName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrder(rs));
            }
        } catch (SQLException e) { System.err.println("[DataStore] getOrdersByCustomer: " + e.getMessage()); }
        return list;
    }

    // ════════════════════════════════════════════════════════════
    //  ORDERS
    // ════════════════════════════════════════════════════════════
    public List<Order> getOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.OrderID, o.CustomerName, o.Address, p.ProductName, o.Size, "
                   + "o.Quantity, o.PricePerUnit, o.DeliveryFee, o.TotalAmount, o.Status, "
                   + "o.OrderDate, o.RiderID, o.PaymentMethod, o.DeliveryType, o.PaymentStatus, "
                   + "COALESCE(r.Name,'') AS RiderName "
                   + "FROM ORDERS o "
                   + "JOIN PRODUCTS p ON o.ProductID = p.ProductID "
                   + "LEFT JOIN RIDERS r ON o.RiderID = r.RiderID "
                   + "ORDER BY o.OrderDate, o.OrderID";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapOrder(rs));
        } catch (SQLException e) { System.err.println("[DataStore] getOrders: " + e.getMessage()); }
        return list;
    }

    public List<Order> getOrdersBetween(String fromDate, String toDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.OrderID, o.CustomerName, o.Address, p.ProductName, o.Size, "
                   + "o.Quantity, o.PricePerUnit, o.DeliveryFee, o.TotalAmount, o.Status, "
                   + "o.OrderDate, o.RiderID, o.PaymentMethod, o.DeliveryType, o.PaymentStatus, "
                   + "COALESCE(r.Name,'') AS RiderName "
                   + "FROM ORDERS o "
                   + "JOIN PRODUCTS p ON o.ProductID = p.ProductID "
                   + "LEFT JOIN RIDERS r ON o.RiderID = r.RiderID "
                   + "WHERE DATE(o.OrderDate) BETWEEN ? AND ? "
                   + "ORDER BY o.OrderDate, o.OrderID";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, fromDate); ps.setString(2, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrder(rs));
            }
        } catch (SQLException e) { System.err.println("[DataStore] getOrdersBetween: " + e.getMessage()); }
        return list;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order(
            rs.getString("OrderID"), rs.getString("CustomerName"), rs.getString("Address"),
            rs.getString("ProductName"), rs.getString("Size"), rs.getInt("Quantity"),
            rs.getDouble("PricePerUnit"), rs.getDouble("DeliveryFee"),
            rs.getString("Status"), rs.getString("OrderDate"));
        o.riderId        = rs.getInt("RiderID");
        o.riderName      = rs.getString("RiderName");
        o.paymentMethod  = rs.getString("PaymentMethod");
        o.deliveryType   = rs.getString("DeliveryType");
        try { o.paymentStatus = rs.getString("PaymentStatus"); } catch (SQLException ignored) {}
        if (o.paymentStatus == null) o.paymentStatus = "Unpaid";
        return o;
    }

    public void insertOrder(Order o, int processedByUserId) {
        Product p = getProduct(o.brand);
        if (p == null) { System.err.println("[DataStore] insertOrder: product not found: " + o.brand); return; }
        String sql = "INSERT INTO ORDERS (OrderID, CustomerName, Address, ProductID, Size, Quantity, "
                   + "PricePerUnit, DeliveryFee, TotalAmount, Status, OrderDate, ProcessedBy, "
                   + "PaymentMethod, DeliveryType, PaymentStatus) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, o.id);           ps.setString(2, o.customerName);
            ps.setString(3, o.address);      ps.setInt(4, p.productId);
            ps.setString(5, o.size);         ps.setInt(6, o.qty);
            ps.setDouble(7, o.pricePerUnit); ps.setDouble(8, o.deliveryFee);
            ps.setDouble(9, o.total);        ps.setString(10, o.status);
            ps.setString(11, o.date);        ps.setInt(12, processedByUserId);
            ps.setString(13, o.paymentMethod);
            ps.setString(14, o.deliveryType);
            ps.setString(15, o.paymentStatus != null ? o.paymentStatus : "Unpaid");
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] insertOrder: " + e.getMessage()); }
    }

    public void updateOrder(Order o) {
        Product p = getProduct(o.brand);
        if (p == null) return;
        String sql = "UPDATE ORDERS SET CustomerName=?, Address=?, ProductID=?, Size=?, Quantity=?, "
                   + "PricePerUnit=?, DeliveryFee=?, TotalAmount=?, Status=?, RiderID=?, "
                   + "PaymentMethod=?, DeliveryType=?, PaymentStatus=? WHERE OrderID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, o.customerName); ps.setString(2, o.address);
            ps.setInt(3, p.productId);       ps.setString(4, o.size);
            ps.setInt(5, o.qty);             ps.setDouble(6, o.pricePerUnit);
            ps.setDouble(7, o.deliveryFee);  ps.setDouble(8, o.total);
            ps.setString(9, o.status);
            if (o.riderId > 0) ps.setInt(10, o.riderId); else ps.setNull(10, Types.INTEGER);
            ps.setString(11, o.paymentMethod);
            ps.setString(12, o.deliveryType);
            ps.setString(13, o.paymentStatus != null ? o.paymentStatus : "Unpaid");
            ps.setString(14, o.id);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] updateOrder: " + e.getMessage()); }
    }

    public String nextOrderId() {
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(OrderID,2) AS UNSIGNED)),1050)+1 AS nxt FROM ORDERS")) {
            if (rs.next()) return "#" + rs.getInt("nxt");
        } catch (SQLException e) { System.err.println("[DataStore] nextOrderId: " + e.getMessage()); }
        return "#1051";
    }

    // ════════════════════════════════════════════════════════════
    //  TRANSACTIONS
    // ════════════════════════════════════════════════════════════
    public List<Transaction> getTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.TransactionID, t.OrderRef, t.CustomerName, t.TotalAmount, "
                   + "t.AmountPaid, t.Change_Amount, t.PaymentMethod, "
                   + "DATE_FORMAT(t.TransactionDate,'%Y-%m-%d') AS TxDate "
                   + "FROM TRANSACTIONS t ORDER BY t.TransactionID";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Transaction t = new Transaction(
                    "T" + String.format("%03d", rs.getInt("TransactionID")),
                    rs.getString("OrderRef"), rs.getString("CustomerName"),
                    rs.getDouble("TotalAmount"), rs.getString("PaymentMethod"),
                    rs.getString("TxDate"), rs.getInt("TransactionID"));
                t.amountPaid   = rs.getDouble("AmountPaid");
                t.changeAmount = rs.getDouble("Change_Amount");
                list.add(t);
            }
        } catch (SQLException e) { System.err.println("[DataStore] getTransactions: " + e.getMessage()); }
        return list;
    }

    public void insertTransaction(Transaction t, int userId) {
        String sql = "INSERT INTO TRANSACTIONS (UserID, TotalAmount, AmountPaid, Change_Amount, "
                   + "TransactionDate, CustomerName, PaymentMethod, OrderRef) VALUES (?,?,?,?,NOW(),?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setDouble(2, t.amount);
            ps.setDouble(3, t.amountPaid);
            ps.setDouble(4, t.changeAmount);
            ps.setString(5, t.customerName);
            ps.setString(6, t.paymentMethod);
            ps.setString(7, t.orderId);
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) t.dbId = gk.getInt(1); }
        } catch (SQLException e) { System.err.println("[DataStore] insertTransaction: " + e.getMessage()); }
    }

    public void insertTransactionItem(int transactionDbId, int productId, int qty, double unitPrice) {
        String sql = "INSERT INTO TRANSACTION_ITEMS (TransactionID, ProductID, Quantity, UnitPrice, Subtotal) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, transactionDbId); ps.setInt(2, productId);
            ps.setInt(3, qty); ps.setDouble(4, unitPrice); ps.setDouble(5, qty * unitPrice);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] insertTransactionItem: " + e.getMessage()); }
    }

    public String nextTxnId() {
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT COALESCE(MAX(TransactionID),1000)+1 AS nxt FROM TRANSACTIONS")) {
            if (rs.next()) return "T" + String.format("%03d", rs.getInt("nxt"));
        } catch (SQLException e) { System.err.println("[DataStore] nextTxnId: " + e.getMessage()); }
        return "T001";
    }

    public List<Transaction> getTransactionsBetween(String fromDate, String toDate) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.TransactionID, t.OrderRef, t.CustomerName, t.TotalAmount, "
                   + "t.AmountPaid, t.Change_Amount, t.PaymentMethod, "
                   + "DATE_FORMAT(t.TransactionDate,'%Y-%m-%d') AS TxDate "
                   + "FROM TRANSACTIONS t WHERE DATE(t.TransactionDate) BETWEEN ? AND ? ORDER BY t.TransactionID";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, fromDate); ps.setString(2, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction(
                        "T" + String.format("%03d", rs.getInt("TransactionID")),
                        rs.getString("OrderRef"), rs.getString("CustomerName"),
                        rs.getDouble("TotalAmount"), rs.getString("PaymentMethod"),
                        rs.getString("TxDate"), rs.getInt("TransactionID"));
                    t.amountPaid   = rs.getDouble("AmountPaid");
                    t.changeAmount = rs.getDouble("Change_Amount");
                    list.add(t);
                }
            }
        } catch (SQLException e) { System.err.println("[DataStore] getTransactionsBetween: " + e.getMessage()); }
        return list;
    }

    // ════════════════════════════════════════════════════════════
    //  CYLINDER LOG
    // ════════════════════════════════════════════════════════════
    public List<CylinderLog> getCylinders() {
        List<CylinderLog> list = new ArrayList<>();
        String sql = "SELECT cl.CylinderID, p.ProductName, cl.ReleasedTo, "
                   + "cl.DateReleased, cl.DateReturned, cl.Status "
                   + "FROM CYLINDER_LOG cl JOIN PRODUCTS p ON cl.ProductID = p.ProductID "
                   + "ORDER BY cl.DateReleased DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new CylinderLog(
                    rs.getString("CylinderID"), rs.getString("ProductName"),
                    rs.getString("ReleasedTo"),
                    rs.getString("DateReleased") != null ? rs.getString("DateReleased") : "--",
                    rs.getString("DateReturned") != null ? rs.getString("DateReturned") : "--",
                    rs.getString("Status")));
        } catch (SQLException e) { System.err.println("[DataStore] getCylinders: " + e.getMessage()); }
        return list;
    }

    public List<CylinderLog> getEligibleDefectCylinders() {
        List<CylinderLog> list = new ArrayList<>();
        String sql = "SELECT cl.CylinderID, p.ProductName, cl.ReleasedTo, "
                   + "cl.DateReleased, cl.DateReturned, cl.Status "
                   + "FROM CYLINDER_LOG cl JOIN PRODUCTS p ON cl.ProductID = p.ProductID "
                   + "WHERE cl.Status = 'With_Customer' "
                   + "ORDER BY cl.DateReleased DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new CylinderLog(
                    rs.getString("CylinderID"), rs.getString("ProductName"),
                    rs.getString("ReleasedTo"),
                    rs.getString("DateReleased") != null ? rs.getString("DateReleased") : "--",
                    rs.getString("DateReturned") != null ? rs.getString("DateReturned") : "--",
                    rs.getString("Status")));
        } catch (SQLException e) { System.err.println("[DataStore] getEligibleDefectCylinders: " + e.getMessage()); }
        return list;
    }

    public List<CylinderLog> getOutstandingCylinders() {
        List<CylinderLog> list = new ArrayList<>();
        String sql = "SELECT cl.CylinderID, p.ProductName, cl.ReleasedTo, "
                   + "cl.DateReleased, cl.DateReturned, cl.Status "
                   + "FROM CYLINDER_LOG cl JOIN PRODUCTS p ON cl.ProductID = p.ProductID "
                   + "WHERE cl.Status IN ('With_Customer', 'Return_Pending') "
                   + "ORDER BY cl.DateReleased DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new CylinderLog(
                    rs.getString("CylinderID"), rs.getString("ProductName"),
                    rs.getString("ReleasedTo"),
                    rs.getString("DateReleased") != null ? rs.getString("DateReleased") : "--",
                    rs.getString("DateReturned") != null ? rs.getString("DateReturned") : "--",
                    rs.getString("Status")));
        } catch (SQLException e) { System.err.println("[DataStore] getOutstandingCylinders: " + e.getMessage()); }
        return list;
    }

    // ── FIXED: null-safe OrderID to prevent FK violation ─────────
    public void insertCylinderLog(CylinderLog c, int productId, String orderId) {
        String sql = "INSERT INTO CYLINDER_LOG (CylinderID, ProductID, ReleasedTo, DateReleased, DateReturned, Status, OrderID) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, c.cylinderId);
            ps.setInt(2, productId);
            ps.setString(3, c.releasedTo);
            ps.setString(4, c.dateReleased.equals("--") ? null : c.dateReleased);
            ps.setString(5, c.dateReturned.equals("--") ? null : c.dateReturned);
            ps.setString(6, c.status);
            // KEY FIX: only set OrderID if it actually exists in ORDERS table;
            // otherwise pass NULL to avoid FK constraint violation.
            if (orderId != null && !orderId.isEmpty())
                ps.setString(7, orderId);
            else
                ps.setNull(7, Types.VARCHAR);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] insertCylinderLog: " + e.getMessage()); }
    }

    public boolean markCylinderReturned(String cylinderId) {
        String checkSql = "SELECT Status FROM CYLINDER_LOG WHERE CylinderID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(checkSql)) {
            ps.setString(1, cylinderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String st = rs.getString("Status");
                    if (!st.equals(CYL_WITH_CUSTOMER) && !st.equals(CYL_RETURN_PENDING)) {
                        System.err.println("[DataStore] markCylinderReturned: not outstanding (" + st + ") – skipped");
                        return false;
                    }
                }
            }
        } catch (SQLException e) { System.err.println("[DataStore] markCylinderReturned (check): " + e.getMessage()); return false; }

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE CYLINDER_LOG SET Status='Available', DateReturned=? WHERE CylinderID=?")) {
            ps.setString(1, today); ps.setString(2, cylinderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] markCylinderReturned: " + e.getMessage()); return false; }
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE PRODUCTS p JOIN CYLINDER_LOG cl ON cl.ProductID=p.ProductID "
              + "SET p.EmptyQty=p.EmptyQty+1 WHERE cl.CylinderID=?")) {
            ps.setString(1, cylinderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] markCylinderReturned (empty): " + e.getMessage()); }
        return true;
    }

    public void markCylinderUnderInspection(String cylinderId) {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE CYLINDER_LOG SET Status='Under_Inspection', DateReturned=? WHERE CylinderID=?")) {
            ps.setString(1, today); ps.setString(2, cylinderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] markCylinderUnderInspection: " + e.getMessage()); }
    }

    public String inspectCylinder(String cylinderId, String outcome, String notes, int inspectedByUserId, int returnRequestId) {
        String checkSql = "SELECT Status FROM CYLINDER_LOG WHERE CylinderID=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(checkSql)) {
            ps.setString(1, cylinderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Cylinder not found.";
                String st = rs.getString("Status");
                if (!st.equals(CYL_UNDER_INSPECTION))
                    return "Cylinder is not currently Under Inspection (current status: " + st + ").";
            }
        } catch (SQLException e) { return "DB error: " + e.getMessage(); }

        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE CYLINDER_LOG SET Status=? WHERE CylinderID=?")) {
            ps.setString(1, outcome); ps.setString(2, cylinderId); ps.executeUpdate();
        } catch (SQLException e) { return "DB error updating cylinder: " + e.getMessage(); }

        if (CYL_AVAILABLE.equals(outcome)) {
            try (PreparedStatement ps = DBConnection.get().prepareStatement(
                    "UPDATE PRODUCTS p JOIN CYLINDER_LOG cl ON cl.ProductID=p.ProductID "
                  + "SET p.EmptyQty=p.EmptyQty+1 WHERE cl.CylinderID=?")) {
                ps.setString(1, cylinderId); ps.executeUpdate();
            } catch (SQLException e) { System.err.println("[DataStore] inspectCylinder (stock): " + e.getMessage()); }
        }

        String insSql = "INSERT INTO CYLINDER_INSPECTIONS (CylinderID, ReturnRequestID, InspectedBy, Outcome, Notes) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(insSql)) {
            ps.setString(1, cylinderId);
            if (returnRequestId > 0) ps.setInt(2, returnRequestId); else ps.setNull(2, Types.INTEGER);
            if (inspectedByUserId > 0) ps.setInt(3, inspectedByUserId); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, outcome);
            ps.setString(5, notes != null ? notes : "");
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] inspectCylinder (log): " + e.getMessage()); }

        if (returnRequestId > 0) {
            try (PreparedStatement ps = DBConnection.get().prepareStatement(
                    "UPDATE RETURN_REQUESTS SET InspectionStatus=? WHERE RequestID=?")) {
                ps.setString(1, outcome); ps.setInt(2, returnRequestId); ps.executeUpdate();
            } catch (SQLException e) { System.err.println("[DataStore] inspectCylinder (req update): " + e.getMessage()); }
        }

        return null;
    }

    public String nextCylId() {
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(CylinderID,5) AS UNSIGNED)),1000)+1 AS nxt FROM CYLINDER_LOG")) {
            if (rs.next()) return "CYL-" + String.format("%04d", rs.getInt("nxt"));
        } catch (SQLException e) { System.err.println("[DataStore] nextCylId: " + e.getMessage()); }
        return "CYL-1001";
    }

    public void autoReleaseCylinders(Order o, int qty) {
        Product p = getProduct(o.brand);
        if (p == null) return;
        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        for (int i = 0; i < qty; i++) {
            String cylId = nextCylId();
            CylinderLog cl = new CylinderLog(cylId, o.brand, o.customerName, dateStr, "--", CYL_WITH_CUSTOMER);
            insertCylinderLog(cl, p.productId, o.id);
        }
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE PRODUCTS SET StockQty=GREATEST(0,StockQty-?) WHERE ProductID=?")) {
            ps.setInt(1, qty); ps.setInt(2, p.productId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] autoReleaseCylinders: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  RETURN REQUESTS  (issue / damage replacement workflow)
    // ════════════════════════════════════════════════════════════
    public List<ReturnRequest> getReturnRequests() {
        List<ReturnRequest> list = new ArrayList<>();
        String sql = "SELECT rr.RequestID, rr.OrderID, rr.CustomerName, rr.OriginalCylinderID, "
                   + "rr.ReplacementCylinderID, rr.Brand, rr.ReturnReason, rr.OtherReason, "
                   + "rr.PickupConfirmed, rr.ReplacementDelivered, rr.ReplacementIssued, "
                   + "rr.RequestStatus, rr.ApprovalStatus, rr.InspectionStatus, "
                   + "rr.AssignedRiderID, COALESCE(ri.Name,'') AS RiderName, "
                   + "DATE_FORMAT(rr.CreatedAt,'%Y-%m-%d') AS RequestDate, "
                   + "DATE_FORMAT(rr.PickupDate,'%Y-%m-%d') AS PickupDate, "
                   + "DATE_FORMAT(rr.DeliveryDate,'%Y-%m-%d') AS DeliveryDate, "
                   + "rr.Notes, COALESCE(u.Username,'—') AS HandledBy "
                   + "FROM RETURN_REQUESTS rr "
                   + "LEFT JOIN RIDERS ri ON rr.AssignedRiderID = ri.RiderID "
                   + "LEFT JOIN USERS  u  ON rr.HandledBy = u.UserID "
                   + "ORDER BY rr.CreatedAt DESC, rr.RequestID DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ReturnRequest req = new ReturnRequest();
                req.requestId             = rs.getInt("RequestID");
                req.orderId               = rs.getString("OrderID");
                req.customerName          = rs.getString("CustomerName");
                req.originalCylinderId    = rs.getString("OriginalCylinderID");
                req.replacementCylinderId = rs.getString("ReplacementCylinderID");
                req.brand                 = rs.getString("Brand");
                req.returnReason          = rs.getString("ReturnReason");
                req.otherReason           = rs.getString("OtherReason");
                req.pickupConfirmed       = rs.getBoolean("PickupConfirmed");
                req.replacementDelivered  = rs.getBoolean("ReplacementDelivered");
                req.replacementIssued     = rs.getBoolean("ReplacementIssued");
                req.requestStatus         = rs.getString("RequestStatus");
                req.approvalStatus        = rs.getString("ApprovalStatus");
                req.inspectionStatus      = rs.getString("InspectionStatus");
                req.assignedRiderId       = rs.getInt("AssignedRiderID");
                req.riderName             = rs.getString("RiderName");
                req.requestDate           = rs.getString("RequestDate");
                req.pickupDate            = rs.getString("PickupDate");
                req.deliveryDate          = rs.getString("DeliveryDate");
                req.notes                 = rs.getString("Notes");
                req.handledBy             = rs.getString("HandledBy");
                list.add(req);
            }
        } catch (SQLException e) { System.err.println("[DataStore] getReturnRequests: " + e.getMessage()); }
        return list;
    }

    public List<ReturnRequest> getActiveReturnRequests() {
        List<ReturnRequest> list = new ArrayList<>();
        for (ReturnRequest r : getReturnRequests()) {
            String s = r.requestStatus;
            if (!s.equals("Completed") && !s.equals("Rejected"))
                list.add(r);
        }
        return list;
    }

    public int insertReturnRequest(ReturnRequest req, int handledByUserId) {
        if (req.originalCylinderId != null && !req.originalCylinderId.isEmpty()) {
            for (ReturnRequest existing : getActiveReturnRequests()) {
                if (req.originalCylinderId.equals(existing.originalCylinderId)) {
                    System.err.println("[DataStore] insertReturnRequest: duplicate for cylinder " + req.originalCylinderId);
                    return -2;
                }
            }
        }

        String sql = "INSERT INTO RETURN_REQUESTS (OrderID, CustomerName, OriginalCylinderID, Brand, "
                   + "ReturnReason, OtherReason, RequestStatus, ApprovalStatus, InspectionStatus, "
                   + "CreatedAt, Notes, HandledBy) VALUES (?,?,?,?,?,?,'Pending','Pending','Pending',NOW(),?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (req.orderId != null && !req.orderId.isEmpty())
                 ps.setString(1, req.orderId); else ps.setNull(1, Types.VARCHAR);
            ps.setString(2, req.customerName);
            if (req.originalCylinderId != null && !req.originalCylinderId.isEmpty())
                 ps.setString(3, req.originalCylinderId); else ps.setNull(3, Types.VARCHAR);
            ps.setString(4, req.brand);
            ps.setString(5, req.returnReason);
            ps.setString(6, req.otherReason != null ? req.otherReason : "");
            ps.setString(7, req.notes != null ? req.notes : "");
            ps.setInt(8, handledByUserId);
            ps.executeUpdate();

            if (req.originalCylinderId != null && !req.originalCylinderId.isEmpty()) {
                try (PreparedStatement ps2 = DBConnection.get().prepareStatement(
                        "UPDATE CYLINDER_LOG SET Status='Return_Pending' WHERE CylinderID=? AND Status='With_Customer'")) {
                    ps2.setString(1, req.originalCylinderId); ps2.executeUpdate();
                }
            }

            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) { req.requestId = gk.getInt(1); return req.requestId; }
            }
        } catch (SQLException e) { System.err.println("[DataStore] insertReturnRequest: " + e.getMessage()); }
        return -1;
    }

    public void approveReturnRequest(int requestId) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET RequestStatus='Approved', ApprovalStatus='Approved' WHERE RequestID=?")) {
            ps.setInt(1, requestId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] approveReturnRequest: " + e.getMessage()); }
    }

    public void rejectReturnRequest(int requestId) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE CYLINDER_LOG cl "
              + "JOIN RETURN_REQUESTS rr ON rr.OriginalCylinderID = cl.CylinderID "
              + "SET cl.Status='With_Customer' "
              + "WHERE rr.RequestID=? AND cl.Status='Return_Pending'")) {
            ps.setInt(1, requestId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] rejectReturnRequest (restore cyl): " + e.getMessage()); }

        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET RequestStatus='Rejected', ApprovalStatus='Rejected' WHERE RequestID=?")) {
            ps.setInt(1, requestId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] rejectReturnRequest: " + e.getMessage()); }
    }

    public void assignRiderToReturnRequest(int requestId, int riderId) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET AssignedRiderID=?, RequestStatus='Assigned' WHERE RequestID=?")) {
            ps.setInt(1, riderId); ps.setInt(2, requestId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] assignRiderToReturnRequest: " + e.getMessage()); }
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RIDERS SET Status='Busy' WHERE RiderID=?")) {
            ps.setInt(1, riderId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] assignRiderToReturnRequest (rider): " + e.getMessage()); }
    }

    public String confirmPickup(int requestId) {
        ReturnRequest req = findReturnRequest(requestId);
        if (req == null) return "Return request not found.";
        if (!req.requestStatus.equals("Assigned"))
            return "Request must be in Assigned status to confirm pickup (current: " + req.requestStatus + ").";

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        if (req.originalCylinderId != null && !req.originalCylinderId.isEmpty())
            markCylinderUnderInspection(req.originalCylinderId);

        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET RequestStatus='PickedUp', PickupConfirmed=1, PickupDate=? WHERE RequestID=?")) {
            ps.setString(1, today); ps.setInt(2, requestId); ps.executeUpdate();
        } catch (SQLException e) { return "DB error: " + e.getMessage(); }

        return null;
    }

    // ── FIXED: pass null OrderID instead of "RET-N" to avoid FK violation ──
    public String confirmReplacementDelivery(int requestId, int handledByUserId) {
        ReturnRequest req = findReturnRequest(requestId);
        if (req == null) return "Return request not found.";
        if (!req.requestStatus.equals("PickedUp"))
            return "Pickup must be confirmed before delivery (current status: " + req.requestStatus + ").";

        Product p = getProduct(req.brand);
        if (p == null) return "Product not found for brand: " + req.brand;
        if (p.filled < 1) return "No filled cylinders in stock for replacement (brand: " + req.brand + ").";

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // Generate replacement cylinder ID
        String replCylId = nextCylId();

        // Only use a real OrderID that actually exists in ORDERS.
        // If the return request has no linked order, pass null — never "RET-N"
        // because CYLINDER_LOG.OrderID is a FK to ORDERS and would fail.
        String orderRef = (req.orderId != null && !req.orderId.isEmpty()) ? req.orderId : null;

        CylinderLog repl = new CylinderLog(replCylId, req.brand, req.customerName, today, "--", CYL_WITH_CUSTOMER);
        insertCylinderLog(repl, p.productId, orderRef);  // null-safe — sets SQL NULL when orderRef is null

        // Deduct one filled cylinder from stock
        try (PreparedStatement ps2 = DBConnection.get().prepareStatement(
                "UPDATE PRODUCTS SET StockQty=GREATEST(0,StockQty-1) WHERE ProductID=?")) {
            ps2.setInt(1, p.productId); ps2.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] confirmReplacementDelivery (stock): " + e.getMessage()); }

        // Update the return request — this now succeeds because replCylId exists in CYLINDER_LOG
        try (PreparedStatement ps2 = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET RequestStatus='Delivered', ReplacementCylinderID=?, "
              + "ReplacementDelivered=1, ReplacementIssued=1, DeliveryDate=? WHERE RequestID=?")) {
            ps2.setString(1, replCylId); ps2.setString(2, today); ps2.setInt(3, requestId);
            ps2.executeUpdate();
        } catch (SQLException e) { return "DB error: " + e.getMessage(); }

        return null;
    }

    public void completeReturnRequest(int requestId) {
        ReturnRequest req = findReturnRequest(requestId);
        try (PreparedStatement ps = DBConnection.get().prepareStatement(
                "UPDATE RETURN_REQUESTS SET RequestStatus='Completed', CompletedAt=NOW() WHERE RequestID=?")) {
            ps.setInt(1, requestId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] completeReturnRequest: " + e.getMessage()); }
        if (req != null && req.assignedRiderId > 0) freeRider(req.assignedRiderId);
    }

    private ReturnRequest findReturnRequest(int requestId) {
        for (ReturnRequest r : getReturnRequests())
            if (r.requestId == requestId) return r;
        return null;
    }

    // ════════════════════════════════════════════════════════════
    //  NORMAL CYLINDER RETURNS  (empty cylinders, not complaints)
    // ════════════════════════════════════════════════════════════
    public List<ReturnRecord> getReturns() {
        List<ReturnRecord> list = new ArrayList<>();
        String sql = "SELECT r.ReturnID, r.OrderID, r.CustomerName, r.CylinderID, r.Brand, "
                   + "r.ReturnReason, r.ConditionStatus, "
                   + "DATE_FORMAT(r.ReturnDate,'%Y-%m-%d') AS ReturnDate, "
                   + "r.ReplacementIssued, r.Notes, "
                   + "COALESCE(u.Username,'—') AS Handler "
                   + "FROM RETURNS r LEFT JOIN USERS u ON r.HandledBy=u.UserID "
                   + "ORDER BY r.ReturnDate DESC, r.ReturnID DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ReturnRecord rec = new ReturnRecord();
                rec.returnId          = rs.getInt("ReturnID");
                rec.orderId           = rs.getString("OrderID");
                rec.customerName      = rs.getString("CustomerName");
                rec.cylinderId        = rs.getString("CylinderID");
                rec.brand             = rs.getString("Brand");
                rec.returnReason      = rs.getString("ReturnReason");
                rec.conditionStatus   = rs.getString("ConditionStatus");
                rec.returnDate        = rs.getString("ReturnDate");
                rec.replacementIssued = rs.getBoolean("ReplacementIssued");
                rec.notes             = rs.getString("Notes");
                rec.handledBy         = rs.getString("Handler");
                list.add(rec);
            }
        } catch (SQLException e) { System.err.println("[DataStore] getReturns: " + e.getMessage()); }
        return list;
    }

    public String insertReturn(ReturnRecord rec, int handledByUserId) {
        if (rec.cylinderId != null && !rec.cylinderId.isEmpty()) {
            for (CylinderLog cl : getCylinders()) {
                if (cl.cylinderId.equals(rec.cylinderId)) {
                    if (!cl.status.equals(CYL_WITH_CUSTOMER) && !cl.status.equals(CYL_RETURN_PENDING))
                        return "Cylinder " + rec.cylinderId + " is not currently with a customer (status: " + cl.status + ").";
                    break;
                }
            }
        }

        String sql = "INSERT INTO RETURNS (OrderID, CustomerName, CylinderID, Brand, "
                   + "ReturnReason, ConditionStatus, ReturnDate, ReplacementIssued, HandledBy, Notes) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (rec.orderId != null && !rec.orderId.isEmpty())
                 ps.setString(1, rec.orderId); else ps.setNull(1, Types.VARCHAR);
            ps.setString(2, rec.customerName);
            if (rec.cylinderId != null && !rec.cylinderId.isEmpty())
                 ps.setString(3, rec.cylinderId); else ps.setNull(3, Types.VARCHAR);
            ps.setString(4, rec.brand);
            ps.setString(5, rec.returnReason);
            ps.setString(6, rec.conditionStatus != null ? rec.conditionStatus : "Empty");
            ps.setString(7, rec.returnDate);
            ps.setBoolean(8, rec.replacementIssued);
            ps.setInt(9, handledByUserId);
            ps.setString(10, rec.notes != null ? rec.notes : "");
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) rec.returnId = gk.getInt(1); }
            if (rec.cylinderId != null && !rec.cylinderId.isEmpty())
                markCylinderReturned(rec.cylinderId);
        } catch (SQLException e) {
            System.err.println("[DataStore] insertReturn: " + e.getMessage());
            return "Database error: " + e.getMessage();
        }
        return null;
    }

    public int getReturnCount() {
        return countWhere("SELECT COUNT(*) FROM RETURNS");
    }

    // ════════════════════════════════════════════════════════════
    //  CYLINDER INSPECTIONS
    // ════════════════════════════════════════════════════════════
    public List<CylinderInspection> getInspections() {
        List<CylinderInspection> list = new ArrayList<>();
        String sql = "SELECT ci.InspectionID, ci.CylinderID, ci.ReturnRequestID, "
                   + "COALESCE(u.Username,'—') AS InspectedBy, ci.Outcome, ci.Notes, "
                   + "DATE_FORMAT(ci.InspectedAt,'%Y-%m-%d %H:%i') AS InspectedAt "
                   + "FROM CYLINDER_INSPECTIONS ci "
                   + "LEFT JOIN USERS u ON ci.InspectedBy=u.UserID "
                   + "ORDER BY ci.InspectedAt DESC";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                CylinderInspection ci = new CylinderInspection();
                ci.inspectionId    = rs.getInt("InspectionID");
                ci.cylinderId      = rs.getString("CylinderID");
                ci.returnRequestId = rs.getInt("ReturnRequestID");
                ci.inspectedBy     = rs.getString("InspectedBy");
                ci.outcome         = rs.getString("Outcome");
                ci.notes           = rs.getString("Notes");
                ci.inspectedAt     = rs.getString("InspectedAt");
                list.add(ci);
            }
        } catch (SQLException e) { System.err.println("[DataStore] getInspections: " + e.getMessage()); }
        return list;
    }

    // ════════════════════════════════════════════════════════════
    //  AUDIT / ACTIVITY LOG
    // ════════════════════════════════════════════════════════════
    public List<ActivityLog> getActivityLogs() {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(al.Timestamp,'%Y-%m-%d %H:%i') AS ts, "
                   + "COALESCE(u.Username,'[deleted]') AS uname, al.Action, al.Module "
                   + "FROM AUDIT_LOG al LEFT JOIN USERS u ON al.UserID=u.UserID "
                   + "ORDER BY al.LogID DESC LIMIT 200";
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new ActivityLog(rs.getString("ts"), rs.getString("uname"),
                                         rs.getString("Action"), rs.getString("Module")));
        } catch (SQLException e) { System.err.println("[DataStore] getActivityLogs: " + e.getMessage()); }
        return list;
    }

    public void logActivity(String username, String action, String details) {
        String sql = "INSERT INTO AUDIT_LOG (UserID, Action, Module, Timestamp) "
                   + "SELECT UserID, ?, ?, NOW() FROM USERS WHERE Username=? LIMIT 1";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, action); ps.setString(2, details); ps.setString(3, username);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DataStore] logActivity: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════
    //  DASHBOARD AGGREGATES
    // ════════════════════════════════════════════════════════════
    public int getTotalStock() {
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(StockQty),0) AS s FROM PRODUCTS")) {
            if (rs.next()) return rs.getInt("s");
        } catch (SQLException e) { System.err.println("[DataStore] getTotalStock: " + e.getMessage()); }
        return 0;
    }

    public int getPendingOrderCount()   { return countWhere("SELECT COUNT(*) FROM ORDERS WHERE Status='Pending'"); }
    public int getOutForDeliveryCount() { return countWhere("SELECT COUNT(*) FROM ORDERS WHERE Status='Out for Delivery'"); }
    public int getLowStockCount()       { return countWhere("SELECT COUNT(*) FROM PRODUCTS WHERE StockQty<=LowStockThreshold"); }

    public double getTodayRevenue() {
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT COALESCE(SUM(TotalAmount),0) AS r FROM TRANSACTIONS WHERE DATE(TransactionDate)=CURDATE()")) {
            if (rs.next()) return rs.getDouble("r");
        } catch (SQLException e) { System.err.println("[DataStore] getTodayRevenue: " + e.getMessage()); }
        return 0;
    }

    public int getTodayUnitsSold()        { return countWhere("SELECT COALESCE(SUM(Quantity),0) FROM ORDERS WHERE Status='Delivered' AND OrderDate=CURDATE()"); }
    public int getTodayTransactionCount() { return countWhere("SELECT COUNT(*) FROM TRANSACTIONS WHERE DATE(TransactionDate)=CURDATE()"); }
    public int getTodayOrderCount()       { return countWhere("SELECT COUNT(*) FROM ORDERS WHERE OrderDate=CURDATE()"); }

    // ─── Analytics ────────────────────────────────────────────────
    public double[] getMonthlyRevenue() {
        double[] rev = new double[6];
        String sql = "SELECT PERIOD_DIFF(DATE_FORMAT(NOW(),'%Y%m'),DATE_FORMAT(TransactionDate,'%Y%m')) AS mago, "
                   + "COALESCE(SUM(TotalAmount),0) AS r FROM TRANSACTIONS "
                   + "WHERE TransactionDate>=DATE_SUB(CURDATE(),INTERVAL 6 MONTH) "
                   + "GROUP BY mago HAVING mago BETWEEN 0 AND 5";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=5-rs.getInt("mago"); if(idx>=0&&idx<6) rev[idx]=rs.getDouble("r"); }
        } catch (SQLException e) { System.err.println("[DataStore] getMonthlyRevenue: " + e.getMessage()); }
        return rev;
    }

    public double[] getDailyRevenue() {
        double[] rev = new double[7];
        String sql = "SELECT DATEDIFF(CURDATE(),DATE(TransactionDate)) AS dago, "
                   + "COALESCE(SUM(TotalAmount),0) AS r FROM TRANSACTIONS "
                   + "WHERE TransactionDate>=DATE_SUB(CURDATE(),INTERVAL 6 DAY) "
                   + "GROUP BY dago HAVING dago BETWEEN 0 AND 6";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=6-rs.getInt("dago"); if(idx>=0&&idx<7) rev[idx]=rs.getDouble("r"); }
        } catch (SQLException e) { System.err.println("[DataStore] getDailyRevenue: " + e.getMessage()); }
        return rev;
    }

    public double[] getYearlyRevenue() {
        double[] rev = new double[5];
        String sql = "SELECT (YEAR(NOW())-YEAR(TransactionDate)) AS yago, "
                   + "COALESCE(SUM(TotalAmount),0) AS r FROM TRANSACTIONS "
                   + "WHERE YEAR(TransactionDate)>=YEAR(NOW())-4 "
                   + "GROUP BY yago HAVING yago BETWEEN 0 AND 4";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=4-rs.getInt("yago"); if(idx>=0&&idx<5) rev[idx]=rs.getDouble("r"); }
        } catch (SQLException e) { System.err.println("[DataStore] getYearlyRevenue: " + e.getMessage()); }
        return rev;
    }

    public double[] getDailyUnitsSold() {
        double[] u = new double[7];
        String sql = "SELECT DATEDIFF(CURDATE(),OrderDate) AS dago, COALESCE(SUM(Quantity),0) AS q "
                   + "FROM ORDERS WHERE Status='Delivered' AND OrderDate>=DATE_SUB(CURDATE(),INTERVAL 6 DAY) "
                   + "GROUP BY dago HAVING dago BETWEEN 0 AND 6";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=6-rs.getInt("dago"); if(idx>=0&&idx<7) u[idx]=rs.getDouble("q"); }
        } catch (SQLException e) { System.err.println("[DataStore] getDailyUnitsSold: " + e.getMessage()); }
        return u;
    }

    public double[] getMonthlyUnitsSold() {
        double[] u = new double[6];
        String sql = "SELECT PERIOD_DIFF(DATE_FORMAT(NOW(),'%Y%m'),DATE_FORMAT(OrderDate,'%Y%m')) AS mago, "
                   + "COALESCE(SUM(Quantity),0) AS q FROM ORDERS "
                   + "WHERE Status='Delivered' AND OrderDate>=DATE_SUB(CURDATE(),INTERVAL 6 MONTH) "
                   + "GROUP BY mago HAVING mago BETWEEN 0 AND 5";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=5-rs.getInt("mago"); if(idx>=0&&idx<6) u[idx]=rs.getDouble("q"); }
        } catch (SQLException e) { System.err.println("[DataStore] getMonthlyUnitsSold: " + e.getMessage()); }
        return u;
    }

    public double[] getYearlyUnitsSold() {
        double[] u = new double[5];
        String sql = "SELECT (YEAR(NOW())-YEAR(OrderDate)) AS yago, COALESCE(SUM(Quantity),0) AS q "
                   + "FROM ORDERS WHERE Status='Delivered' AND YEAR(OrderDate)>=YEAR(NOW())-4 "
                   + "GROUP BY yago HAVING yago BETWEEN 0 AND 4";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) { int idx=4-rs.getInt("yago"); if(idx>=0&&idx<5) u[idx]=rs.getDouble("q"); }
        } catch (SQLException e) { System.err.println("[DataStore] getYearlyUnitsSold: " + e.getMessage()); }
        return u;
    }

    public String[] getDailyLabels() {
        String[] labels = new String[7]; Calendar cal = Calendar.getInstance();
        String[] days = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        for (int i = 0; i < 7; i++) { Calendar c=(Calendar)cal.clone(); c.add(Calendar.DAY_OF_YEAR,-(6-i)); labels[i]=days[c.get(Calendar.DAY_OF_WEEK)-1]; }
        return labels;
    }

    public String[] getMonthlyLabels() {
        String[] m = new String[6]; Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 6; i++) { Calendar c=(Calendar)cal.clone(); c.add(Calendar.MONTH,-(5-i)); m[i]=new SimpleDateFormat("MMM").format(c.getTime()); }
        return m;
    }

    public String[] getYearlyLabels() {
        String[] y = new String[5]; int year=Calendar.getInstance().get(Calendar.YEAR);
        for (int i = 0; i < 5; i++) y[i]=String.valueOf(year-4+i);
        return y;
    }

    public double[] getRevenueForPeriod(String p) { switch(p){case PERIOD_DAILY:return getDailyRevenue();case PERIOD_YEARLY:return getYearlyRevenue();default:return getMonthlyRevenue();} }
    public String[] getLabelsForPeriod(String p)  { switch(p){case PERIOD_DAILY:return getDailyLabels();case PERIOD_YEARLY:return getYearlyLabels();default:return getMonthlyLabels();} }
    public double[] getUnitsForPeriod(String p)   { switch(p){case PERIOD_DAILY:return getDailyUnitsSold();case PERIOD_YEARLY:return getYearlyUnitsSold();default:return getMonthlyUnitsSold();} }

    public double[] getMonthlyExpense() { return new double[6]; }

    public Map<String, Integer> getBrandOrderCounts() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String b : BRANDS) map.put(b, 0);
        String sql = "SELECT p.ProductName, COALESCE(SUM(o.Quantity),0) AS total "
                   + "FROM PRODUCTS p LEFT JOIN ORDERS o ON p.ProductID=o.ProductID AND o.Status='Delivered' GROUP BY p.ProductName";
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("ProductName"), rs.getInt("total"));
        } catch (SQLException e) { System.err.println("[DataStore] getBrandOrderCounts: " + e.getMessage()); }
        return map;
    }

    private int countWhere(String sql) {
        try (Statement st = DBConnection.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println("[DataStore] countWhere: " + e.getMessage()); }
        return 0;
    }

    // ════════════════════════════════════════════════════════════
    //  INNER MODEL CLASSES
    // ════════════════════════════════════════════════════════════
    public static class AdminAccount {
        public String name, username, email, password, role;
        public int    userId;
        public AdminAccount(String n,String u,String e,String p,String r)       { name=n;username=u;email=e;password=p;role=r; }
        public AdminAccount(String n,String u,String e,String p,String r,int id){ this(n,u,e,p,r);userId=id; }
    }

    public static class Rider {
        public int    riderId;
        public String name, contactNo, status;
        public Rider(String n,String c,String s)         { name=n;contactNo=c;status=s; }
        public Rider(int id,String n,String c,String s)  { riderId=id;name=n;contactNo=c;status=s; }
        public String toString() { return name; }
    }

    public static class Product {
        public int    productId;
        public String brand, size;
        public int    filled, empty;
        public double price;
        public Product(String b,String s,int f,int e)                { brand=b;size=s;filled=f;empty=e; }
        public Product(int id,String b,String s,int f,int e,double p){ productId=id;brand=b;size=s;filled=f;empty=e;price=p; }
        public int total() { return filled+empty; }
    }

    public static class RegularCustomer {
        public int    customerId;
        public String name, address;
        public RegularCustomer(String n,String a)         { name=n;address=a; }
        public RegularCustomer(int id,String n,String a)  { customerId=id;name=n;address=a; }
        public String toString() { return name; }
    }

    public static class Order {
        public String id, customerName, address, brand, size, status, date;
        public String paymentMethod  = "Cash";
        public String deliveryType   = "Delivery";
        public String paymentStatus  = "Unpaid";
        public String riderName      = "";
        public int    qty, riderId;
        public double pricePerUnit, deliveryFee, total;
        public Order(String id,String cust,String addr,String brand,String size,
                     int qty,double ppu,double fee,String status,String date) {
            this.id=id;customerName=cust;address=addr;this.brand=brand;this.size=size;
            this.qty=qty;pricePerUnit=ppu;deliveryFee=fee;total=qty*ppu+fee;this.status=status;this.date=date;
        }
    }

    public static class Transaction {
        public String id, orderId, customerName, paymentMethod, date;
        public double amount, amountPaid, changeAmount;
        public int    dbId;
        public Transaction(String id,String oid,String cust,double amt,String pm,String d) {
            this.id=id;orderId=oid;customerName=cust;amount=amt;paymentMethod=pm;date=d;
            this.amountPaid=amt; this.changeAmount=0;
        }
        public Transaction(String id,String oid,String cust,double amt,String pm,String d,int dbId) {
            this(id,oid,cust,amt,pm,d);this.dbId=dbId;
        }
    }

    public static class CylinderLog {
        public String cylinderId, brand, releasedTo, dateReleased, dateReturned, status;
        public CylinderLog(String cid,String b,String rt,String dr,String dret,String s) {
            cylinderId=cid;brand=b;releasedTo=rt;dateReleased=dr;dateReturned=dret;status=s;
        }
    }

    public static class ReturnRecord {
        public int     returnId;
        public String  orderId, customerName, cylinderId, brand, returnReason, conditionStatus, returnDate, notes, handledBy;
        public boolean replacementIssued;
        public ReturnRecord() {}
    }

    public static class ReturnRequest {
        public int     requestId;
        public String  orderId, customerName, originalCylinderId, replacementCylinderId, brand;
        public String  returnReason       = "Damaged Cylinder";
        public String  otherReason        = "";
        public boolean pickupConfirmed, replacementDelivered, replacementIssued;
        public String  requestStatus      = "Pending";
        public String  approvalStatus     = "Pending";
        public String  inspectionStatus   = "Pending";
        public int     assignedRiderId;
        public String  riderName          = "";
        public String  requestDate, pickupDate, deliveryDate, notes, handledBy;
        public ReturnRequest() {}
    }

    public static class CylinderInspection {
        public int    inspectionId, returnRequestId;
        public String cylinderId, inspectedBy, outcome, notes, inspectedAt;
        public CylinderInspection() {}
    }

    public static class ActivityLog {
        public String timestamp, admin, action, details;
        public ActivityLog(String ts,String a,String ac,String d) { timestamp=ts;admin=a;action=ac;details=d; }
    }

    public List<DataStore.ReturnRequest> getReturnRequestsBetween(String from, String to) {
        List<ReturnRequest> list = new ArrayList<>();
        String sql = "SELECT rr.RequestID, rr.OrderID, rr.CustomerName, rr.OriginalCylinderID, "
                   + "rr.ReplacementCylinderID, rr.Brand, rr.ReturnReason, rr.OtherReason, "
                   + "rr.PickupConfirmed, rr.ReplacementDelivered, rr.ReplacementIssued, "
                   + "rr.RequestStatus, rr.ApprovalStatus, rr.InspectionStatus, "
                   + "rr.AssignedRiderID, COALESCE(ri.Name,'') AS RiderName, "
                   + "DATE_FORMAT(rr.CreatedAt,'%Y-%m-%d') AS RequestDate, "
                   + "DATE_FORMAT(rr.PickupDate,'%Y-%m-%d') AS PickupDate, "
                   + "DATE_FORMAT(rr.DeliveryDate,'%Y-%m-%d') AS DeliveryDate, "
                   + "rr.Notes, COALESCE(u.Username,'—') AS HandledBy "
                   + "FROM RETURN_REQUESTS rr "
                   + "LEFT JOIN RIDERS ri ON rr.AssignedRiderID = ri.RiderID "
                   + "LEFT JOIN USERS  u  ON rr.HandledBy = u.UserID "
                   + "WHERE DATE(rr.CreatedAt) BETWEEN ? AND ? "
                   + "ORDER BY rr.CreatedAt DESC, rr.RequestID DESC";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, from); ps.setString(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReturnRequest req = new ReturnRequest();
                    req.requestId             = rs.getInt("RequestID");
                    req.orderId               = rs.getString("OrderID");
                    req.customerName          = rs.getString("CustomerName");
                    req.originalCylinderId    = rs.getString("OriginalCylinderID");
                    req.replacementCylinderId = rs.getString("ReplacementCylinderID");
                    req.brand                 = rs.getString("Brand");
                    req.returnReason          = rs.getString("ReturnReason");
                    req.otherReason           = rs.getString("OtherReason");
                    req.pickupConfirmed       = rs.getBoolean("PickupConfirmed");
                    req.replacementDelivered  = rs.getBoolean("ReplacementDelivered");
                    req.replacementIssued     = rs.getBoolean("ReplacementIssued");
                    req.requestStatus         = rs.getString("RequestStatus");
                    req.approvalStatus        = rs.getString("ApprovalStatus");
                    req.inspectionStatus      = rs.getString("InspectionStatus");
                    req.assignedRiderId       = rs.getInt("AssignedRiderID");
                    req.riderName             = rs.getString("RiderName");
                    req.requestDate           = rs.getString("RequestDate");
                    req.pickupDate            = rs.getString("PickupDate");
                    req.deliveryDate          = rs.getString("DeliveryDate");
                    req.notes                 = rs.getString("Notes");
                    req.handledBy             = rs.getString("HandledBy");
                    list.add(req);
                }
            }
        } catch (SQLException e) { System.err.println("[DataStore] getReturnRequestsBetween: " + e.getMessage()); }
        return list;
    }
}