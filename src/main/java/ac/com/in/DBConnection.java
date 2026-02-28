package ac.com.in;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Utility class — provides a static method to get a
 * MySQL JDBC connection. All DAO methods call this.
 *
 * ⚠️ Change DB_PASSWORD to match your MySQL setup.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/plant_asset_tracker"
          + "?useSSL=false"
          + "&serverTimezone=UTC"
          + "&allowPublicKeyRetrieval=true";

    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = ""; 

    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Prevent instantiation — utility class only
    private DBConnection() {}

    /**
     * Returns a live JDBC Connection.
     * Caller must close it (use try-with-resources in DAO).
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC Driver not found. "
              + "Add mysql-connector-j.jar to WEB-INF/lib", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
