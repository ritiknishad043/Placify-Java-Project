package model;

import java.time.LocalDate;
import java.util.LinkedHashSet;

/** Represents a job posting and supports natural ID sorting and applicant tracking. */
public class Job implements Comparable<Job> {
    private int id;
    private int recruiterId;
    private String title;
    private String description;
    private String location;
    private String jobType;
    private double stipend;
    private int openings;
    private double minCgpa;
    private LocalDate deadline;
    private final LinkedHashSet<Integer> applicants = new LinkedHashSet<>();

    public Job(
            int id,
            int recruiterId,
            String title,
            String description,
            String location,
            String jobType,
            double stipend,
            int openings,
            double minCgpa,
            LocalDate deadline) {
        this.id = id;
        this.recruiterId = recruiterId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.jobType = jobType;
        this.stipend = stipend;
        this.openings = openings;
        this.minCgpa = minCgpa;
        this.deadline = deadline;
    }

    public int getId() {
        return id;
    }

    public int getRecruiterId() {
        return recruiterId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getJobType() {
        return jobType;
    }

    public double getStipend() {
        return stipend;
    }

    public int getOpenings() {
        return openings;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String desc) {
        this.description = desc;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public void setStipend(double stipend) {
        this.stipend = stipend;
    }

    public void setOpenings(int openings) {
        this.openings = openings;
    }

    public void setMinCgpa(double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public JobStatus getStatus() {
        return isOpen() ? JobStatus.OPEN : JobStatus.CLOSED;
    }

    public boolean isOpen() {
        return openings > 0 && deadline != null && !LocalDate.now().isAfter(deadline);
    }

    public boolean isEligible(double studentCgpa) {
        return studentCgpa >= minCgpa;
    }

    public void loadApplicant(int studentId) {
        applicants.add(studentId);
    }

    public boolean hasApplicant(int studentId) {
        return applicants.contains(studentId);
    }

    public int getApplicantCount() {
        return applicants.size();
    }

    @Override
    public int compareTo(Job other) {
        return Integer.compare(this.id, other.id);
    }

    public void displayDetails() {
        System.out.println("\n----- Job Details -----");
        System.out.println("Job ID       : " + id);
        System.out.println("Title        : " + title);
        System.out.println("Description  : " + description);
        System.out.println("Location     : " + location);
        System.out.println("Type         : " + jobType);
        System.out.println("Stipend      : Rs. " + String.format("%,.0f", stipend));
        System.out.println("Openings     : " + openings);
        System.out.println("Minimum CGPA : " + minCgpa);
        System.out.println("Deadline     : " + deadline);
        System.out.println("Status       : " + getStatus());
        System.out.println("Applicants   : " + getApplicantCount());
    }

    @Override
    public String toString() {
        return id + " | " + title + " | Stipend: " + stipend + " | Minimum CGPA: " + minCgpa;
    }
}
