package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database access for the persistent admin activity log. */
public class ActivityLogDAO {
    public static void logActivity(String message) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps =
                        conn.prepareStatement("INSERT INTO activity_log (message) VALUES (?)")) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Activity log error: " + e.getMessage());
        }
    }

    public static List<String> loadActivityLog() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT created_at, message FROM activity_log ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(
                        rs.getTimestamp("created_at")
                                        .toLocalDateTime()
                                        .format(
                                                java.time.format.DateTimeFormatter.ofPattern(
                                                        "dd-MM-yyyy HH:mm:ss"))
                                + " - "
                                + rs.getString("message"));
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch activity log: " + e.getMessage());
        }
        return list;
    }
}
