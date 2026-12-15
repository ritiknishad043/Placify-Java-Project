package model;

import java.util.LinkedHashSet;

/** Represents a student user with academic profile and ordered unique skills. */
public class Student extends User {
    private String branch;
    private double cgpa;
    private LinkedHashSet<String> skills;
    private String phone;
    private Integer batch;
    private String resumeUrl;

    public Student(int id, String name, String email, String password,
                   String branch, double cgpa){
        super(id, name, email, password, "STUDENT");
        this.branch = branch;
        this.cgpa = cgpa;
        this.skills = new LinkedHashSet<>();
    }

    @Override
    public String getDashboardTitle(){
        return "STUDENT DASHBOARD";
    }

    public String getBranch(){
        return branch;
    }
    public double getCgpa(){
        return cgpa; 
    }
    public LinkedHashSet<String> getSkills(){
        return skills; 
    }

    public String getPhone(){
        return phone;
    }
    public Integer getBatch(){
        return batch;
    }
    public String getResumeUrl(){
        return resumeUrl; 
    }

    public void setPhone(String phone){ 
        this.phone = phone; 
    }
    public void setBatch(Integer batch){ 
        this.batch = batch; 
    }
    public void setResumeUrl(String resumeUrl){ 
        this.resumeUrl = resumeUrl; 
    }

    /** Phone must be 10 digits. */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }

    /** Graduation year must be a plausible 4-digit year. */
    public static boolean isValidBatch(int year) {
        return year >= 2000 && year <= 2100;
    }

    public void setCgpa(double cgpa){ 
        this.cgpa = cgpa; 
    }
    public void setBranch(String branch){ 
        this.branch = branch; 
    }

    public void addSkill(String skill) {
        if (skill == null) return;
        String trimmed = skill.trim();
        if (trimmed.isEmpty()) return;
        for (String existing : skills) {
            if (existing.equalsIgnoreCase(trimmed)) {
                return;
            }
        }
        skills.add(trimmed);
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Branch: " + branch);
        System.out.println("CGPA  : " + cgpa);
        System.out.println("Skills: " + skills);
        System.out.println("Phone : " + (phone == null ? "-" : phone));
        System.out.println("Batch : " + (batch == null ? "-" : batch));
        System.out.println("Resume: " + (resumeUrl == null ? "-" : resumeUrl));
    }
}
