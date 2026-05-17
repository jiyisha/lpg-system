import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection – singleton that holds one live JDBC connection to the
 * local XAMPP MySQL instance.
 *
 * Prerequisites
 * ─────────────
 * 1.  XAMPP running with MySQL started on port 3306.
 * 2.  Run lpg_database.sql once in phpMyAdmin (or mysql CLI) to create
 *     the schema and seed data.
 * 3.  Download the MySQL Connector/J JAR (mysql-connector-j-8.x.x.jar)
 *     from https://dev.mysql.com/downloads/connector/j/
 *     and add it to your VS Code project:
 *       • Create a "lib/" folder in the project root.
 *       • Drop the JAR there.
 *       • In .vscode/settings.json add:
 *           "java.project.referencedLibraries": ["lib/**\/*.jar"]
 */
public class DBConnection {

    // ── Change these if your XAMPP MySQL uses different credentials ──
    private static final String URL      = "jdbc:mysql://localhost:3306/lpg_management"
                                         + "?useSSL=false&serverTimezone=Asia/Manila"
                                         + "&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "";          // default XAMPP root has no password

    private static Connection connection;

    /** Returns the shared connection, (re)opening it if needed. */
    public static Connection get() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to lpg_management.");
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "[DB] MySQL Connector/J JAR not found on classpath.\n"
              + "Download from https://dev.mysql.com/downloads/connector/j/ "
              + "and place it in the lib/ folder.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                "[DB] Cannot connect to MySQL. Is XAMPP running?\n" + e.getMessage(), e);
        }
        return connection;
    }

    /** Call this on application exit. */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException ignored) {}
    }

    // Utility: silent close helpers used by DAO methods
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) try { r.close(); } catch (Exception ignored) {}
        }
    }
}