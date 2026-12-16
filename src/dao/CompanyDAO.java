package dao;

import model.Company;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database access for companies. */
public class CompanyDAO {
    public static boolean addCompany(Company company) {
        String sql = "INSERT INTO companies (name, location, description) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, company.getName());
            ps.setString(2, company.getLocation());
            ps.setString(3, company.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("A company with this name already exists!");
            } else {
                System.out.println("Company error: " + e.getMessage());
            }
            return false;
        }
    }

    public static List<Company> loadCompanies() {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT * FROM companies ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(
                        new Company(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("location"),
                                rs.getString("description")));
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch companies: " + e.getMessage());
        }
        return list;
    }
}
