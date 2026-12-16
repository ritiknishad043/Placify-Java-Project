package dao;

import model.Application;
import model.ApplicationStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/** Database access for job applications: apply, withdraw, status changes and listings. */
public class ApplicationDAO {
    private static final ReentrantLock applyLock = new ReentrantLock();

    /**
     * Applies a student to a job in one transaction. The job row is locked (FOR UPDATE) so two
     * students can never take the last opening at the same time; openings drops by 1.
     */
    public static boolean applyForJob(int studentId, int jobId) {
        applyLock.lock();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double cgpa;
                try (PreparedStatement ps =
                        conn.prepareStatement("SELECT cgpa FROM students WHERE user_id = ?")) {
                    ps.setInt(1, studentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Student not found!");
                            conn.rollback();
                            return false;
                        }
                        cgpa = rs.getDouble("cgpa");
                    }
                }

                int openings;
                double minCgpa;
                Date deadline;
                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT openings, min_cgpa, deadline FROM jobs WHERE id = ? FOR"
                                    + " UPDATE")) {
                    ps.setInt(1, jobId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Job not found!");
                            conn.rollback();
                            return false;
                        }
                        openings = rs.getInt("openings");
                        minCgpa = rs.getDouble("min_cgpa");
                        deadline = rs.getDate("deadline");
                    }
                }

                if (openings <= 0
                        || deadline == null
                        || deadline.toLocalDate().isBefore(LocalDate.now())) {
                    System.out.println("Job is closed!");
                    conn.rollback();
                    return false;
                }
                if (cgpa < minCgpa) {
                    System.out.println("You are not eligible for this job!");
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "INSERT INTO applications (student_id, job_id, applied_date,"
                                    + " status) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, jobId);
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.setString(4, ApplicationStatus.APPLIED.name());
                    ps.executeUpdate();
                }
                JobDAO.changeOpenings(conn, jobId, -1);
                conn.commit();
                System.out.println("Application submitted successfully!");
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
                System.out.println("You have already applied for this job!");
            } else {
                System.out.println("Application failed: " + e.getMessage());
            }
            return false;
        } finally {
            applyLock.unlock();
        }
    }

    public static boolean withdrawApplication(int applicationId, int studentId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int jobId = -1;
                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT job_id FROM applications WHERE id = ? AND student_id = ?"
                                    + " AND status = 'APPLIED'")) {
                    ps.setInt(1, applicationId);
                    ps.setInt(2, studentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) jobId = rs.getInt("job_id");
                    }
                }
                if (jobId == -1) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps =
                        conn.prepareStatement("DELETE FROM applications WHERE id = ?")) {
                    ps.setInt(1, applicationId);
                    ps.executeUpdate();
                }
                JobDAO.changeOpenings(conn, jobId, 1);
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
            System.out.println("Withdraw error: " + e.getMessage());
            return false;
        }
    }

    /** Every listing joins student and job details so menus can show names instead of bare IDs. */
    private static final String APPLICATION_SELECT =
            "SELECT a.*, u.name AS student_name, s.branch, s.cgpa, s.skills, s.resume_url, j.title"
                + " AS job_title FROM applications a JOIN users u ON a.student_id = u.id JOIN"
                + " students s ON s.user_id = u.id JOIN jobs j ON a.job_id = j.id ";

    private static Application readApplication(ResultSet rs) throws SQLException {
        Date appliedDate = rs.getDate("applied_date");
        Application app =
                new Application(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("job_id"),
                        appliedDate != null ? appliedDate.toLocalDate() : LocalDate.now(),
                        ApplicationStatus.valueOf(rs.getString("status")));
        app.setDetails(
                rs.getString("student_name"),
                rs.getString("branch"),
                rs.getDouble("cgpa"),
                rs.getString("skills"),
                rs.getString("resume_url"),
                rs.getString("job_title"));
        return app;
    }

    public static List<Application> loadStudentApplications(int studentId) {
        List<Application> list = new ArrayList<>();
        String sql = APPLICATION_SELECT + "WHERE a.student_id = ? ORDER BY a.id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch applications: " + e.getMessage());
        }
        return list;
    }

    public static List<Application> loadJobApplicants(int jobId, int recruiterId) {
        List<Application> list = new ArrayList<>();
        String sql = APPLICATION_SELECT + "WHERE a.job_id = ? AND j.recruiter_id = ? ORDER BY a.id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readApplication(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch applicants: " + e.getMessage());
        }
        return list;
    }

    public static List<Application> loadAllApplications() {
        List<Application> list = new ArrayList<>();
        String sql = APPLICATION_SELECT + "ORDER BY a.id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(readApplication(rs));
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch applications: " + e.getMessage());
        }
        return list;
    }

    public static boolean updateApplicationStatus(
            int applicationId, int recruiterId, ApplicationStatus status) {
        if (status != ApplicationStatus.SHORTLISTED && status != ApplicationStatus.REJECTED) {
            System.out.println("Invalid status!");
            return false;
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int jobId = -1;
                String oldStatus = null;
                try (PreparedStatement ps =
                        conn.prepareStatement(
                                "SELECT a.job_id, a.status FROM applications a JOIN jobs j ON"
                                    + " a.job_id = j.id WHERE a.id = ? AND j.recruiter_id = ? FOR"
                                    + " UPDATE")) {
                    ps.setInt(1, applicationId);
                    ps.setInt(2, recruiterId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            jobId = rs.getInt("job_id");
                            oldStatus = rs.getString("status");
                        }
                    }
                }
                if (jobId == -1) {
                    conn.rollback();
                    return false;
                }
                if ("REJECTED".equals(oldStatus)) {
                    System.out.println(
                            "This application was already rejected and cannot be changed.");
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps =
                        conn.prepareStatement("UPDATE applications SET status = ? WHERE id = ?")) {
                    ps.setString(1, status.name());
                    ps.setInt(2, applicationId);
                    ps.executeUpdate();
                }
                // A rejected candidate no longer holds a slot, and a rejection is final (checked
                // above).
                if (status == ApplicationStatus.REJECTED && !"REJECTED".equals(oldStatus)) {
                    JobDAO.changeOpenings(conn, jobId, 1);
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
            System.out.println("Status update failed: " + e.getMessage());
            return false;
        }
    }
}
