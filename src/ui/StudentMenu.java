package ui;

import dao.ApplicationDAO;
import dao.UserDAO;

import exception.IneligibleException;
import exception.InvalidInputException;
import exception.JobClosedException;
import exception.JobNotFoundException;

import model.Application;
import model.Student;
import model.User;

import service.ApplicationQueue;
import service.ApplicationTask;
import service.JobService;

import java.util.List;
import java.util.Scanner;

/** Console portal and dashboard for student users. */
public class StudentMenu {
    private static ApplicationQueue applicationQueue = new ApplicationQueue();

    public static void showPortal(Scanner sc, JobService jobService) {
        while (true) {
            System.out.println("\n----- STUDENT PORTAL -----");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    register(sc);
                    break;
                case "2":
                    User user = Main.login("STUDENT");
                    if (user instanceof Student) {
                        showDashboard(sc, (Student) user, jobService);
                    }
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void register(Scanner sc) {
        try {
            String name = Main.promptRequired("Enter name: ", "Name");
            if (name == null) return;

            String email = Main.promptEmail();
            if (email == null) return;

            String password = Main.promptPassword();
            if (password == null) return;

            String branch = Main.promptRequired("Enter branch (e.g. CSE): ", "Branch");
            if (branch == null) return;
            branch = branch.toUpperCase();

            System.out.print("Enter CGPA: ");
            double cgpa = Double.parseDouble(sc.nextLine().trim());
            if (Double.isNaN(cgpa) || cgpa < 0 || cgpa > 10) {
                throw new InvalidInputException("Invalid CGPA! Must be between 0 and 10.");
            }
            cgpa = Main.round2(cgpa);

            Student student = new Student(0, name, email, password, branch, cgpa);

            System.out.print("Enter 10-digit phone: ");
            String phone = sc.nextLine().trim();
            if (!Student.isValidPhone(phone)) {
                throw new InvalidInputException("Phone must be exactly 10 digits!");
            }
            student.setPhone(phone);

            System.out.print("Enter graduation year (e.g. 2027): ");
            int batch = Integer.parseInt(sc.nextLine().trim());
            if (!Student.isValidBatch(batch)) {
                throw new InvalidInputException("Invalid graduation year!");
            }
            student.setBatch(batch);

            System.out.print("Enter resume link (blank to skip): ");
            String resume = sc.nextLine().trim();
            student.setResumeUrl(resume.isEmpty() ? null : resume);

            System.out.print("Enter skills separated by commas: ");
            for (String skill : sc.nextLine().split(",")) {
                student.addSkill(skill);
            }

            if (UserDAO.registerStudent(student)) {
                System.out.println("Student registered successfully!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
        } catch (InvalidInputException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showDashboard(Scanner sc, Student student, JobService jobService) {
        while (true) {
            double latestCgpa = UserDAO.loadCgpa(student.getId());
            if (latestCgpa >= 0) {
                student.setCgpa(latestCgpa); // the admin may have changed it since login
            }
            System.out.println("\n===== " + student.getDashboardTitle() + " =====");
            System.out.println("1. My Profile");
            System.out.println("2. View Jobs (sort by ID / stipend / deadline)");
            System.out.println("3. View Eligible Open Jobs");
            System.out.println("4. Search Jobs by Keyword");
            System.out.println("5. Apply for Job");
            System.out.println("6. View My Applications");
            System.out.println("7. Withdraw Application");
            System.out.println("8. Logout");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    if (AccountMenu.show(sc, student)) {
                        return;
                    }
                    break;
                case "2":
                    Main.sortJobsMenu(sc, jobService);
                    break;
                case "3":
                    jobService.filterEligibleJobs(student);
                    break;
                case "4":
                    String kw = Main.promptRequired("Enter keyword: ", "Keyword");
                    if (kw != null) jobService.searchByKeyword(kw);
                    break;
                case "5":
                    applyForJob(sc, student, jobService);
                    break;
                case "6":
                    viewMyApplications(student);
                    break;
                case "7":
                    withdrawApplication(student);
                    break;
                case "8":
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void applyForJob(Scanner sc, Student student, JobService jobService) {
        int jobId = Main.promptPositiveInt("Enter Job ID: ", "Invalid Job ID!");
        if (jobId == -1) return;

        try {
            jobService.validateForApplication(jobId, student);
        } catch (JobNotFoundException
                | JobClosedException
                | IneligibleException
                | InvalidInputException e) {
            System.out.println(e.getMessage());
            return;
        }

        ApplicationTask task = new ApplicationTask(applicationQueue);
        Thread worker = new Thread(task, "Worker-" + student.getId());
        worker.start();
        applicationQueue.produce(student.getId() + "|" + jobId);

        try {
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Application task interrupted!");
            return;
        }

        if (task.isSuccess()) {
            System.out.println(
                    "Application processed successfully for Student ID: " + student.getId());
        } else {
            System.out.println("Application processing failed for Student ID: " + student.getId());
        }
    }

    private static void viewMyApplications(Student student) {
        List<Application> applications = ApplicationDAO.loadStudentApplications(student.getId());
        if (applications.isEmpty()) {
            System.out.println("No applications found!");
            return;
        }
        for (Application app : applications) {
            app.displayForStudent();
        }
    }

    private static void withdrawApplication(Student student) {
        int appId =
                Main.promptPositiveInt(
                        "Enter Application ID to withdraw: ", "Invalid Application ID!");
        if (appId == -1) return;

        if (ApplicationDAO.withdrawApplication(appId, student.getId())) {
            System.out.println("Application withdrawn successfully!");
        } else {
            System.out.println("Unable to withdraw (not found, not yours, or already processed).");
        }
    }
}
