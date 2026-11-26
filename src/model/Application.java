package model;

import java.time.LocalDate;

/** Represents a student's application to a job posting. */
public class Application {
    private int id;
    private int studentId;
    private int jobId;
    private LocalDate appliedDate;
    private ApplicationStatus status;

    // Display details filled in by ApplicationDAO (not stored on the applications table itself).
    private String studentName;
    private String studentBranch;
    private double studentCgpa;
    private String studentSkills;
    private String resumeUrl;
    private String jobTitle;

    public Application(
            int id, int studentId, int jobId, LocalDate appliedDate, ApplicationStatus status) {
        this.id = id;
        this.studentId = studentId;
        this.jobId = jobId;
        this.appliedDate = appliedDate != null ? appliedDate : LocalDate.now();
        this.status = status != null ? status : ApplicationStatus.APPLIED;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getJobId() {
        return jobId;
    }

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setDetails(
            String studentName,
            String branch,
            double cgpa,
            String skills,
            String resumeUrl,
            String jobTitle) {
        this.studentName = studentName;
        this.studentBranch = branch;
        this.studentCgpa = cgpa;
        this.studentSkills = skills;
        this.resumeUrl = resumeUrl;
        this.jobTitle = jobTitle;
    }

    /** Counts how many applications in the list have the given status. */
    public static int countByStatus(java.util.List<Application> apps, ApplicationStatus status) {
        int count = 0;
        for (Application app : apps) {
            if (app.getStatus() == status) count++;
        }
        return count;
    }

    /** Compact view for the student who owns the application. */
    public void displayForStudent() {
        System.out.println("\n----- Application -----");
        System.out.println("Application ID : " + id);
        System.out.println(
                "Job            : "
                        + (jobTitle != null ? jobTitle + " (ID " + jobId + ")" : "ID " + jobId));
        System.out.println("Applied Date   : " + appliedDate);
        System.out.println("Status         : " + status);
    }

    /** Full view for recruiters, including the applicant's details. */
    public void displayDetails() {
        System.out.println("\n----- Application Details -----");
        System.out.println("Application ID : " + id);
        if (studentName != null) {
            System.out.println("Student        : " + studentName + " (ID " + studentId + ")");
            System.out.println("Branch / CGPA  : " + studentBranch + " / " + studentCgpa);
            System.out.println(
                    "Skills         : "
                            + (studentSkills == null || studentSkills.isEmpty()
                                    ? "-"
                                    : studentSkills));
            System.out.println("Resume         : " + (resumeUrl == null ? "-" : resumeUrl));
        } else {
            System.out.println("Student ID     : " + studentId);
        }
        System.out.println(
                "Job            : "
                        + (jobTitle != null ? jobTitle + " (ID " + jobId + ")" : "ID " + jobId));
        System.out.println("Applied Date   : " + appliedDate);
        System.out.println("Status         : " + status);
    }

    @Override
    public String toString() {
        return "Application ID: "
                + id
                + " | Job: "
                + (jobTitle != null ? jobTitle : "ID " + jobId)
                + " | Status: "
                + status;
    }
}
