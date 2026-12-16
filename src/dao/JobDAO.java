package dao;

import model.Job;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Database access for job postings. */
public class JobDAO {
    public static boolean saveJob(Job job) {
        if (job.getDeadline() == null) {
            System.out.println("Job posting failed: Deadline cannot be null!");
            return false;
        }
        String sql =
                "INSERT INTO jobs (recruiter_id, title, description, location, job_type, stipend,"
                    + " openings, min_cgpa, deadline) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps =
                        conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, job.getRecruiterId());
            ps.setString(2, job.getTitle());
            ps.setString(3, job.getDescription());
            ps.setString(4, job.getLocation());
            ps.setString(5, job.getJobType());
            ps.setDouble(6, job.getStipend());
            ps.setInt(7, job.getOpenings());
            ps.setDouble(8, job.getMinCgpa());
            ps.setDate(9, Date.valueOf(job.getDeadline()));
            int rows = ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    job.setId(rs.getInt(1));
                }
            }
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Job posting failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateJob(Job job) {
        String sql =
                "UPDATE jobs SET title = ?, description = ?, location = ?, job_type = ?, stipend ="
                    + " ?, openings = ?, min_cgpa = ?, deadline = ? WHERE id = ? AND recruiter_id ="
                    + " ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, job.getTitle());
            ps.setString(2, job.getDescription());
            ps.setString(3, job.getLocation());
            ps.setString(4, job.getJobType());
            ps.setDouble(5, job.getStipend());
            ps.setInt(6, job.getOpenings());
            ps.setDouble(7, job.getMinCgpa());
            ps.setDate(8, Date.valueOf(job.getDeadline()));
            ps.setInt(9, job.getId());
            ps.setInt(10, job.getRecruiterId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DB Job Update Error: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteJob(int jobId, int recruiterId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement check =
                        conn.prepareStatement(
                                "SELECT id FROM jobs WHERE id = ? AND recruiter_id = ?")) {
                    check.setInt(1, jobId);
                    check.setInt(2, recruiterId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }
                try (PreparedStatement delApps =
                        conn.prepareStatement("DELETE FROM applications WHERE job_id = ?")) {
                    delApps.setInt(1, jobId);
                    delApps.executeUpdate();
                }
                int deleted;
                try (PreparedStatement delJob =
                        conn.prepareStatement(
                                "DELETE FROM jobs WHERE id = ? AND recruiter_id = ?")) {
                    delJob.setInt(1, jobId);
                    delJob.setInt(2, recruiterId);
                    deleted = delJob.executeUpdate();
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
            System.out.println("DB Job Delete Error: " + e.getMessage());
            return false;
        }
    }

    public static List<Job> loadJobs() {
        List<Job> jobs = new ArrayList<>();
        Map<Integer, Job> byId = new HashMap<>();
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM jobs ORDER BY id")) {
                while (rs.next()) {
                    Date deadlineDate = rs.getDate("deadline");
                    Job job =
                            new Job(
                                    rs.getInt("id"),
                                    rs.getInt("recruiter_id"),
                                    rs.getString("title"),
                                    rs.getString("description"),
                                    rs.getString("location"),
                                    rs.getString("job_type"),
                                    rs.getDouble("stipend"),
                                    rs.getInt("openings"),
                                    rs.getDouble("min_cgpa"),
                                    deadlineDate != null ? deadlineDate.toLocalDate() : null);
                    jobs.add(job);
                    byId.put(job.getId(), job);
                }
            }
            try (ResultSet rs =
                    stmt.executeQuery("SELECT job_id, student_id FROM applications ORDER BY id")) {
                while (rs.next()) {
                    Job job = byId.get(rs.getInt("job_id"));
                    if (job != null) {
                        job.loadApplicant(rs.getInt("student_id"));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Unable to fetch jobs: " + e.getMessage());
        }
        return jobs;
    }

    /** Adds delta (+1 or -1) to a job's openings, never below zero. */
    static void changeOpenings(Connection conn, int jobId, int delta) throws SQLException {
        try (PreparedStatement ps =
                conn.prepareStatement(
                        "UPDATE jobs SET openings = GREATEST(openings + ?, 0) WHERE id = ?")) {
            ps.setInt(1, delta);
            ps.setInt(2, jobId);
            ps.executeUpdate();
        }
    }
}
