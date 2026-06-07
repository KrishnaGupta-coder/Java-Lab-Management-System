import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Member 1 - Handles MySQL database connection
 * -----------------------------------------------
 * Change DB_URL, DB_USER, DB_PASS to match
 * your local MySQL setup before running.
 */
public class DBConnection {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/java_lab_db";
    private static final String DB_USER = "root";         // change if needed
    private static final String DB_PASS = "your_password"; // change to your MySQL password

    private static Connection connection = null;

    // Returns a single shared connection (Singleton pattern)
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                System.out.println("[DB] Connected to MySQL successfully.");
            } catch (ClassNotFoundException e) {
                System.out.println("[ERROR] MySQL JDBC Driver not found.");
                System.out.println("        Download mysql-connector-java.jar and add to classpath.");
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("[ERROR] Could not connect to database.");
                System.out.println("        Check DB_URL, DB_USER, DB_PASS in DBConnection.java");
                e.printStackTrace();
            }
        }
        return connection;
    }

    // Call this at the end of the program
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
