package dao;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Reads config/db.properties once and hands out JDBC connections. */
public class DBConnection {
    private static String url = "jdbc:mysql://localhost:3306/placify_console";
    private static String user = "root";
    private static String pass = "ritiknishad123";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            System.out.println("MySQL Driver error: " + e.getMessage());
        }

        try (FileInputStream file = new FileInputStream("config/db.properties")) {
            Properties props = new Properties();
            props.load(file);
            url = props.getProperty("url", url);
            user = props.getProperty("username", user);
            pass = props.getProperty("password", pass);
        } catch (Exception e) {
            // Fall back to default local settings when db.properties is unavailable.
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}
