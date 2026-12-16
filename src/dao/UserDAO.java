package dao;

import model.Recruiter;
import model.Student;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database access for users, students and recruiters (register, login, profile, delete). */
public class UserDAO {
    private static int insertUser(Connection conn, User account) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, account.getName());
            ps.setString(2, account.getEmail());
            ps.setString(3, account.getPassword());
            ps.setString(4, account.getRole());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated user ID.");
    }

    /** Sets phone, batch and resume_url parameters starting at the given index. */
    private static void setStudentExtras(PreparedStatement ps, int start, Student student)
            throws SQLException {
        ps.setString(start, student.getPhone());
        if (student.getBatch() == null) {
            ps.setNull(start + 1, Types.INTEGER);
        } else {
            ps.setInt(start + 1, student.getBatch());
        }
        ps.setString(start + 2, student.getResumeUrl());
    }

    public static boolean registerStudent(Student student) {
        String studentSql =
                "INSERT INTO students (user_id, branch, cgpa, skills, phone, batch, resume_url)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = insertUser(conn, student);
                try (PreparedStatement ps = conn.prepareStatement(studentSql)) {
                    ps.setInt(1, userId);
                    ps.setString(2, student.getBranch());
                    ps.setDouble(3, student.getCgpa());
                    ps.setString(4, String.join(",", student.getSkills()));
                    setStudentExtras(ps, 5, student);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException ignore) {
                }
                throw ex;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println(
                        "Registration failed: An account with this email already exists!");
            } else {
                System.out.println("Registration failed: " + e.getMessage());
            }
            return false;
        }
    }

    public static boolean registerRecruiter(Recruiter recruiter) {
        String recruiterSql =
                "INSERT INTO recruiters (user_id, company_id, designation) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = insertUser(conn, recruiter);
                try (PreparedStatement ps = conn.prepareStatement(recruiterSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, recruiter.getCompanyId());
                    ps.setString(3, recruiter.getDesignation());
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException ignore) {
                }
                throw ex;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println(
                        "Recruiter registration failed: An account with this email already"
                            + " exists!");
            } else if (e.getErrorCode() == 1452) {
                System.out.println("Recruiter registration failed: Company ID does not exist!");
            } else {
                System.out.println("Recruiter registration failed: " + e.getMessage());
            }
            return false;
        }
    }

    public static User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !password.equals(rs.getString("password"))) {
                    return null;
                }
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String role = rs.getString("role");
                if ("STUDENT".equals(role)) {
                    return loadStudentById(conn, id, name, email, password);
                }
                if ("RECRUITER".equals(role)) {
                    return loadRecruiterById(conn, id, name, email, password);
                }
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }

    private static Student buildStudent(
            int id, String name, String email, String password, ResultSet rs) throws SQLException {
        Student student =
                new Student(
                        id, name, email, password, rs.getString("branch"), rs.getDouble("cgpa"));
        String skills = rs.getString("skills");
        if (skills != null && !skills.isEmpty()) {
            for (String skill : skills.split(",")) {
                student.addSkill(skill);
            }
        }
        student.setPhone(rs.getString("phone"));
        int batch = rs.getInt("batch");
        student.setBatch(rs.wasNull() ? null : batch);
        student.setResumeUrl(rs.getString("resume_url"));
        return student;
    }

    private static Recruiter buildRecruiter(
            int id, String name, String email, String password, ResultSet rs) throws SQLException {
        return new Recruiter(
                id, name, email, password, rs.getInt("company_id"), rs.getString("designation"));
    }

    private static Student loadStudentById(
            Connection conn, int id, String name, String email, String password)
            throws SQLException {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buildStudent(id, name, email, password, rs) : null;
            }
        }
    }

    private static Recruiter loadRecruiterById(
            Connection conn, int id, String name, String email, String password)
            throws SQLException {
        String sql = "SELECT * FROM recruiters WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buildRecruiter(id, name, email, password, rs) : null;
            }
        }
    }

    /** Returns "Name (ROLE)" for confirmation prompts, or null if the user does not exist. */
    public static String describeUser(int userId) {
        String sql = "SELECT name, role FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("name") + " (" + rs.getString("role") + ")" : null;
            }
        } catch (SQLException e) {
            System.out.println("DB User Lookup Error: " + e.getMessage());
            return null;
        }
    }

    /** Email and role are fixed at registration, so only the name can change. */
    public static boolean updateUserName(int userId, String name) {
        String sql = "UPDATE users SET name = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB User Update Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB Password Update Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateStudentProfile(Student student) {
        String sql =
                "UPDATE students SET branch = ?, skills = ?, phone = ?, batch = ?, resume_url = ?"
                    + " WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getBranch());
            ps.setString(2, String.join(",", student.getSkills()));
            setStudentExtras(ps, 3, student);
            ps.setInt(6, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB Student Update Error: " + e.getMessage());
            return false;
        }
    }

    /** Returns the stored CGPA, or -1 if the student does not exist. */
    public static double loadCgpa(int studentId) {
        String sql = "SELECT cgpa FROM students WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("cgpa") : -1;
            }
        } catch (SQLException e) {
            System.out.println("DB CGPA Load Error: " + e.getMessage());
            return -1;
        }
    }

    /** CGPA is changed only by the admin (placement cell), never by the student. */
    public static boolean updateStudentCgpa(int studentId, double cgpa) {
        String sql = "UPDATE students SET cgpa = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, cgpa);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB CGPA Update Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateRecruiterProfile(Recruiter recruiter) {
        String sql = "UPDATE recruiters SET designation = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recruiter.getDesignation());
            ps.setInt(2, recruiter.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB Recruiter Update Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteAccount(int userId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String role = null;
                try (PreparedStatement ps =
                        conn.prepareStatement("SELECT role FROM users WHERE id = ?")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) role = rs.getString("role");
                    }
                }
                if (role == null) {
                    conn.rollback();
                    return false;
                }
                if ("STUDENT".equals(role)) {
                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "UPDATE jobs SET openings = openings + 1 WHERE id IN (SELECT"
                                        + " job_id FROM applications WHERE student_id = ? AND"
                                        + " status <> 'REJECTED')")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "DELETE FROM applications WHERE student_id = ?")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                } else if ("RECRUITER".equals(role)) {
                    String delApps =
                            "DELETE FROM applications WHERE job_id IN (SELECT id FROM jobs WHERE"
                                + " recruiter_id = ?)";
                    try (PreparedStatement ps = conn.prepareStatement(delApps)) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps =
                            conn.prepareStatement("DELETE FROM jobs WHERE recruiter_id = ?")) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                }
                int deleted;
                try (PreparedStatement ps =
                        conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
                    ps.setInt(1, userId);
                    deleted = ps.executeUpdate();
                }
                conn.commit();
                return deleted > 0;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException ignore) {
                }
                throw ex;
            }
        } catch (SQLException e) {
            System.out.println("DB Delete Account Error: " + e.getMessage());
            return false;
        }
    }

    public static List<Student> loadAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql =
                "SELECT u.id, u.name, u.email, u.password, s.branch, s.cgpa, s.skills, s.phone,"
                    + " s.batch, s.resume_url FROM users u JOIN students s ON u.id = s.user_id"
                    + " ORDER BY u.id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(
                        buildStudent(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                rs.getString("password"),
                                rs));
            }
        } catch (SQLException e) {
            System.out.println("DB Load Students Error: " + e.getMessage());
        }
        return list;
    }

    public static List<Recruiter> loadAllRecruiters() {
        List<Recruiter> list = new ArrayList<>();
        String sql =
                "SELECT u.id, u.name, u.email, u.password, r.company_id, r.designation "
                        + "FROM users u JOIN recruiters r ON u.id = r.user_id ORDER BY u.id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(
                        buildRecruiter(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                rs.getString("password"),
                                rs));
            }
        } catch (SQLException e) {
            System.out.println("DB Load Recruiters Error: " + e.getMessage());
        }
        return list;
    }
}
