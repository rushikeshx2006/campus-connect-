package connection;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DBConnection - Database Connection Manager for CampusConnect
 * 
 * Supports:
 * 1. Primary: MySQL connection via JDBC (mysql-connector-j)
 * 2. Automatic schema creation and seed data bootstrap
 * 3. Graceful offline fallback to local persistent SQLite if MySQL is not running,
 *    ensuring the application never crashes during college project demonstrations!
 */
public class DBConnection {

    private static String dbHost = "localhost";
    private static String dbPort = "3306";
    private static String dbName = "campusconnect";
    private static String dbUser = "root";
    private static String dbPass = "";
    private static boolean autoFallback = true;

    private static String activeDbType = "UNKNOWN";
    private static boolean initialized = false;

    // Load configuration once
    static {
        loadProperties();
    }

    /**
     * Loads database configuration from db.properties if available.
     */
    private static void loadProperties() {
        Properties props = new Properties();
        try {
            File propFile = new File("resources/db.properties");
            if (propFile.exists()) {
                try (InputStream in = new FileInputStream(propFile)) {
                    props.load(in);
                }
            } else {
                // Try classpath
                try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                    if (in != null) {
                        props.load(in);
                    }
                }
            }

            if (!props.isEmpty()) {
                dbHost = props.getProperty("db.host", dbHost);
                dbPort = props.getProperty("db.port", dbPort);
                dbName = props.getProperty("db.name", dbName);
                dbUser = props.getProperty("db.user", dbUser);
                dbPass = props.getProperty("db.password", dbPass);
                autoFallback = Boolean.parseBoolean(props.getProperty("db.auto_fallback", "true"));
            }
        } catch (Exception e) {
            System.err.println("[DBConnection] Notice: Using default database credentials (" + e.getMessage() + ")");
        }
    }

    /**
     * Establishes and returns a database connection.
     * Tries MySQL first. If MySQL is unreachable and autoFallback is true,
     * falls back to a persistent local SQLite database.
     *
     * @return active java.sql.Connection
     * @throws SQLException if connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        // Attempt MySQL connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String mysqlUrl = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName 
                            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            
            Connection conn = DriverManager.getConnection(mysqlUrl, dbUser, dbPass);
            activeDbType = "MySQL (" + dbHost + ":" + dbPort + "/" + dbName + ")";
            
            if (!initialized) {
                initTables(conn, false);
                initialized = true;
            }
            return conn;
        } catch (ClassNotFoundException | SQLException mysqlEx) {
            if (autoFallback) {
                // Fallback to SQLite so the application works seamlessly even before MySQL is started
                try {
                    Class.forName("org.sqlite.JDBC");
                    String sqliteUrl = "jdbc:sqlite:campusconnect.db";
                    Connection conn = DriverManager.getConnection(sqliteUrl);
                    activeDbType = "SQLite (Local Offline Mode - campusconnect.db)";
                    
                    if (!initialized) {
                        initTables(conn, true);
                        initialized = true;
                    }
                    return conn;
                } catch (Exception sqliteEx) {
                    throw new SQLException("Could not connect to MySQL (" + mysqlEx.getMessage() 
                            + ") or SQLite Fallback (" + sqliteEx.getMessage() + ")", sqliteEx);
                }
            } else {
                throw new SQLException("Failed to connect to MySQL database at " + dbHost + ":" + dbPort + "/" + dbName
                        + ". Please ensure MySQL is running. Reason: " + mysqlEx.getMessage(), mysqlEx);
            }
        }
    }

    /**
     * Automatically creates necessary tables and default seed data if they do not exist.
     * Works for both MySQL and SQLite.
     */
    private static synchronized void initTables(Connection conn, boolean isSqlite) {
        try (Statement stmt = conn.createStatement()) {
            if (isSqlite) {
                // SQLite table schemas
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "  user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "  name TEXT NOT NULL," +
                    "  email TEXT NOT NULL," +
                    "  username TEXT NOT NULL UNIQUE," +
                    "  password TEXT NOT NULL," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ");"
                );

                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS items (" +
                    "  item_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "  item_type TEXT NOT NULL," +
                    "  item_name TEXT NOT NULL," +
                    "  category TEXT NOT NULL," +
                    "  description TEXT," +
                    "  location TEXT NOT NULL," +
                    "  item_date TEXT NOT NULL," +
                    "  reported_by TEXT NOT NULL," +
                    "  status TEXT NOT NULL DEFAULT 'Active'," +
                    "  user_id INTEGER," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL" +
                    ");"
                );
            } else {
                // MySQL table schemas
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "  user_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "  name VARCHAR(100) NOT NULL," +
                    "  email VARCHAR(100) NOT NULL," +
                    "  username VARCHAR(50) NOT NULL UNIQUE," +
                    "  password VARCHAR(100) NOT NULL," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB;"
                );

                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS items (" +
                    "  item_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "  item_type VARCHAR(20) NOT NULL," +
                    "  item_name VARCHAR(100) NOT NULL," +
                    "  category VARCHAR(50) NOT NULL," +
                    "  description TEXT," +
                    "  location VARCHAR(150) NOT NULL," +
                    "  item_date VARCHAR(30) NOT NULL," +
                    "  reported_by VARCHAR(100) NOT NULL," +
                    "  status VARCHAR(30) NOT NULL DEFAULT 'Active'," +
                    "  user_id INT NULL," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "  CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB;"
                );
            }

            // Seed default admin and sample data if users table is empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users;");
            if (rs.next() && rs.getInt(1) == 0) {
                seedInitialData(conn);
            }
            rs.close();

        } catch (SQLException e) {
            System.err.println("[DBConnection] Schema initialization warning: " + e.getMessage());
        }
    }

    /**
     * Seeds initial user and lost/found records so the demo is ready out-of-the-box.
     */
    private static void seedInitialData(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Seed users
            stmt.executeUpdate("INSERT INTO users (user_id, name, email, username, password) VALUES " +
                    "(1, 'Admin User', 'admin@campus.edu', 'admin', 'admin123')," +
                    "(2, 'Rahul Sharma', 'rahul.s@campus.edu', 'rahul', 'rahul123')," +
                    "(3, 'Priya Patel', 'priya.p@campus.edu', 'priya', 'priya123')," +
                    "(4, 'Sneha Roy', 'sneha.r@campus.edu', 'sneha', 'sneha123');");

            // Seed items
            stmt.executeUpdate("INSERT INTO items (item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id) VALUES " +
                    "(1, 'Lost', 'Dell Inspiron 15 Laptop', 'Electronics', 'Black Dell laptop in a gray sleeve with GitHub sticker on lid.', 'Central Library, 2nd Floor', '2026-11-18', 'Rahul Sharma', 'Lost', 2)," +
                    "(2, 'Found', 'College ID Card (Aman Verma)', 'Documents & IDs', 'Computer Engineering student ID card found on dining table.', 'Main Canteen', '2026-11-19', 'Priya Patel', 'Found', 3)," +
                    "(3, 'Lost', 'Casio fx-991EX Calculator', 'Electronics', 'Scientific calculator with initials SR written on back cover.', 'Room 302, Engineering Block', '2026-11-17', 'Sneha Roy', 'Lost', 4)," +
                    "(4, 'Found', 'Titan Silver Wristwatch', 'Accessories', 'Men analog silver wristwatch with stainless steel chain.', 'Basketball Court Bench', '2026-11-16', 'Amit Kumar', 'Returned', 1)," +
                    "(5, 'Lost', 'Blue Fastrack Backpack', 'Wallets & Bags', 'Contains mechanical drawing tools and semester lecture notes.', 'Bus Stop near Gate 1', '2026-11-18', 'Rohan Gupta', 'Lost', 2)," +
                    "(6, 'Found', 'Honda Bike Key with Keychain', 'Keys', 'Single Honda ignition key with red silicone keychain.', 'Parking Lot B, Row 4', '2026-11-19', 'Vikram Singh', 'Resolved', 3)," +
                    "(7, 'Lost', 'Data Structures by Lipschutz', 'Books & Notes', 'Paperback textbook with highlighted chapters on Trees and Graphs.', 'Reading Room A', '2026-11-15', 'Ananya Sen', 'Returned', 4)," +
                    "(8, 'Found', 'Apple AirPods Pro Case', 'Electronics', 'White wireless charging case found under seat in seminar hall.', 'Seminar Hall 1', '2026-11-19', 'Neha Joshi', 'Found', 1);");

            System.out.println("[DBConnection] Sample data seeded successfully.");
        } catch (SQLException e) {
            System.err.println("[DBConnection] Sample data seeding error: " + e.getMessage());
        }
    }

    /**
     * Checks if database connection is alive.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns description of active database type (MySQL or SQLite).
     */
    public static String getActiveDbType() {
        return activeDbType;
    }

    /**
     * Utility method to safely close JDBC resources.
     */
    public static void close(AutoCloseable... closeables) {
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
