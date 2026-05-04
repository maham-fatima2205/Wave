package models;

import java.sql.*;

/**
 * FIXED: Removed broken singleton pattern.
 * Each call to getConnection() now returns a fresh (or valid) connection,
 * preventing the "stale connection" bug that caused login to silently fail.
 */
public class DatabaseConnection {
    private static final String URL      = "jdbc:mysql://localhost:3306/wave_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "NewPassword123";  // change if your MySQL has a different password

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j to your classpath.");
            e.printStackTrace();
        }
    }

    /**
     * Returns a brand-new connection every time.
     * Each DAO method opens its own try-with-resources connection and closes it
     * automatically — sharing a single static connection caused stale-state bugs
     * where role checks would silently return false mid-session.
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Cannot connect to database. Make sure MySQL is running and wave_db exists.");
            e.printStackTrace();
            return null;
        }
    }

    /** No-op — kept for compatibility; connections are now closed by try-with-resources. */
    public static void closeConnection() {}
}