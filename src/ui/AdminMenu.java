package ui;

import dao.ActivityLogDAO;
import dao.ApplicationDAO;
import dao.CompanyDAO;
import dao.JobDAO;
import dao.UserDAO;

import model.Application;
import model.ApplicationStatus;
import model.Company;
import model.Job;
import model.Recruiter;
import model.Student;

import service.JobService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Admin menu for inspecting users, companies, placement stats, and reports. */
public class AdminMenu {
    private static final String ADMIN_EMAIL = "admin@placify.com";
    private static final String ADMIN_PASS = "admin123";

    public static void showPortal(Scanner sc, JobService jobService) {
        System.out.println("\n----- ADMIN LOGIN -----");
        System.out.print("Admin email: ");
        String email = sc.nextLine().trim();
        System.out.print("Admin password: ");
        String password = sc.nextLine();

        if (!ADMIN_EMAIL.equals(email) || !ADMIN_PASS.equals(password)) {
            System.out.println("Invalid admin credentials!");
            return;
        }

        addActivity("Admin logged in");
        showDashboard(sc, jobService);
    }

    private static void showDashboard(Scanner sc, JobService jobService) {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View All Students");
            System.out.println("2. View All Recruiters");
            System.out.println("3. View Companies");
            System.out.println("4. Add Company");
            System.out.println("5. View All Jobs");
            System.out.println("6. Placement Stats");
            System.out.println("7. Top Applied Jobs");
            System.out.println("8. Inactive Students Report");
            System.out.println("9. Recent Applications");
            System.out.println("10. View Activity Log");
            System.out.println("11. Remove User Account");
            System.out.println("12. Update Student CGPA");
            System.out.println("13. Logout");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    viewAllStudents();
                    break;
                case "2":
                    viewAllRecruiters();
                    break;
                case "3":
                    viewCompanies();
                    break;
                case "4":
                    addCompany(sc);
                    break;
                case "5":
                    jobService.displayAllJobs();
                    break;
                case "6":
                    viewPlacementStats();
                    break;
                case "7":
                    jobService.showTopAppliedJobs();
                    break;
                case "8":
                    viewInactiveStudents();
                    break;
                case "9":
                    viewRecentApplications();
                    break;
                case "10":
                    viewActivityLog();
                    break;
                case "11":
                    removeUser();
                    break;
                case "12":
                    updateStudentCgpa();
                    break;
                case "13":
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void viewAllStudents() {
        List<Student> students = UserDAO.loadAllStudents();
        System.out.println("\n===== ALL STUDENTS (" + students.size() + ") =====");
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        System.out.printf(
                "%-4s %-18s %-24s %-8s %-6s %s%n",
                "ID", "Name", "Email", "Branch", "CGPA", "Skills");
        for (Student s : students) {
            System.out.printf(
                    "%-4d %-18s %-24s %-8s %-6.2f %s%n",
                    s.getId(),
                    s.getName(),
                    s.getEmail(),
                    s.getBranch(),
                    s.getCgpa(),
                    s.getSkills());
        }
    }

    private static void viewAllRecruiters() {
        List<Recruiter> recruiters = UserDAO.loadAllRecruiters();
        System.out.println("\n===== ALL RECRUITERS (" + recruiters.size() + ") =====");
        if (recruiters.isEmpty()) {
            System.out.println("No recruiters registered.");
            return;
        }
        System.out.printf(
                "%-4s %-18s %-24s %-10s %s%n", "ID", "Name", "Email", "CompanyID", "Designation");
        for (Recruiter r : recruiters) {
            System.out.printf(
                    "%-4d %-18s %-24s %-10d %s%n",
                    r.getId(), r.getName(), r.getEmail(), r.getCompanyId(), r.getDesignation());
        }
    }

    public static void viewCompanies() {
        List<Company> companies = CompanyDAO.loadCompanies();
        System.out.println("\n===== COMPANIES (" + companies.size() + ") =====");
        if (companies.isEmpty()) {
            System.out.println("No companies found.");
            return;
        }
        for (Company c : companies) {
            c.displayDetails();
        }
    }

    private static void addCompany(Scanner sc) {
        String name = Main.promptRequired("Company name: ", "Company name");
        if (name == null) return;
        String location = Main.promptRequired("Location: ", "Location");
        if (location == null) return;
        String description = Main.promptRequired("Description: ", "Description");
        if (description == null) return;

        Company company = new Company(0, name, location, description);
        if (CompanyDAO.addCompany(company)) {
            System.out.println("Company added successfully!");
            addActivity("Added company: " + name);
        }
    }

    private static void viewPlacementStats() {
        List<Student> students = UserDAO.loadAllStudents();
        List<Recruiter> recruiters = UserDAO.loadAllRecruiters();
        List<Company> companies = CompanyDAO.loadCompanies();
        List<Job> jobs = JobDAO.loadJobs();
        List<Application> apps = ApplicationDAO.loadAllApplications();

        int openJobs = 0, closedJobs = 0;
        for (Job j : jobs) {
            if (j.isOpen()) openJobs++;
            else closedJobs++;
        }

        int applied = Application.countByStatus(apps, ApplicationStatus.APPLIED);
        int shortlisted = Application.countByStatus(apps, ApplicationStatus.SHORTLISTED);
        int rejected = Application.countByStatus(apps, ApplicationStatus.REJECTED);

        System.out.println("\n===== PLACEMENT STATS =====");
        System.out.println("Students       : " + students.size());
        System.out.println("Recruiters     : " + recruiters.size());
        System.out.println("Companies      : " + companies.size());
        System.out.println(
                "Total Jobs     : "
                        + jobs.size()
                        + " (Open: "
                        + openJobs
                        + ", Closed: "
                        + closedJobs
                        + ")");
        System.out.println(
                "Applications   : "
                        + apps.size()
                        + " (Applied: "
                        + applied
                        + ", Shortlisted: "
                        + shortlisted
                        + ", Rejected: "
                        + rejected
                        + ")");
    }

    private static void viewInactiveStudents() {
        List<Student> students = UserDAO.loadAllStudents();
        List<Application> apps = ApplicationDAO.loadAllApplications();
        Map<Integer, Integer> appCounts = new HashMap<>();
        for (Application app : apps) {
            appCounts.put(app.getStudentId(), appCounts.getOrDefault(app.getStudentId(), 0) + 1);
        }

        System.out.println("\n===== INACTIVE STUDENTS (0 Applications) =====");
        boolean any = false;
        for (Student s : students) {
            if (appCounts.getOrDefault(s.getId(), 0) == 0) {
                System.out.println(
                        "  ["
                                + s.getId()
                                + "] "
                                + s.getName()
                                + " ("
                                + s.getBranch()
                                + ", CGPA "
                                + s.getCgpa()
                                + ")");
                any = true;
            }
        }
        if (!any) {
            System.out.println("  (none - all students have applied)");
        }
    }

    private static void viewRecentApplications() {
        List<Application> apps = ApplicationDAO.loadAllApplications();
        System.out.println("\n===== RECENT APPLICATIONS (Last 5) =====");
        if (apps.isEmpty()) {
            System.out.println("No applications yet.");
        } else {
            int count = 0;
            for (int i = apps.size() - 1; i >= 0 && count < 5; i--, count++) {
                Application app = apps.get(i);
                System.out.println(
                        "  [App #"
                                + app.getId()
                                + "] "
                                + app.getStudentName()
                                + " -> "
                                + app.getJobTitle()
                                + " ("
                                + app.getStatus()
                                + ") on "
                                + app.getAppliedDate());
            }
        }
    }

    private static void viewActivityLog() {
        System.out.println("\n===== ADMIN ACTIVITY LOG =====");
        List<String> activityLog = ActivityLogDAO.loadActivityLog();
        if (activityLog.isEmpty()) {
            System.out.println("No activities recorded yet.");
            return;
        }
        for (String entry : activityLog) {
            System.out.println(entry);
        }
    }

    private static void updateStudentCgpa() {
        int studentId = Main.promptPositiveInt("Enter Student ID: ", "Invalid Student ID!");
        if (studentId == -1) return;

        Student target = null;
        for (Student s : UserDAO.loadAllStudents()) {
            if (s.getId() == studentId) target = s;
        }
        if (target == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Student: " + target.getName() + " | current CGPA: " + target.getCgpa());
        System.out.print("Enter new CGPA (0-10): ");
        try {
            double cgpa = Double.parseDouble(Main.sc.nextLine().trim());
            if (Double.isNaN(cgpa) || cgpa < 0 || cgpa > 10) {
                System.out.println("Invalid CGPA! Must be between 0 and 10.");
                return;
            }
            cgpa = Main.round2(cgpa);
            if (UserDAO.updateStudentCgpa(studentId, cgpa)) {
                System.out.println("CGPA updated.");
                addActivity(
                        "Changed CGPA of student "
                                + studentId
                                + " ("
                                + target.getName()
                                + ") from "
                                + target.getCgpa()
                                + " to "
                                + cgpa);
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
        }
    }

    private static void removeUser() {
        int userId = Main.promptPositiveInt("Enter User ID to remove: ", "Invalid User ID!");
        if (userId == -1) return;

        String who = UserDAO.describeUser(userId);
        if (who == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.println(
                "This will permanently remove " + who + " and all their applications/jobs.");
        System.out.print("Type 'DELETE' to confirm: ");
        if (!Main.sc.nextLine().trim().equals("DELETE")) {
            System.out.println("Cancelled.");
            return;
        }

        if (UserDAO.deleteAccount(userId)) {
            System.out.println("User removed.");
            addActivity("Removed user account ID " + userId + ": " + who);
        } else {
            System.out.println("User not found.");
        }
    }

    private static void addActivity(String action) {
        ActivityLogDAO.logActivity(action);
    }
}
