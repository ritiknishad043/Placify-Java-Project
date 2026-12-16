package ui;

import dao.DBConnection;
import dao.UserDAO;

import model.Application;
import model.ApplicationStatus;
import model.User;

import service.JobRepository;
import service.JobService;

import java.util.List;
import java.util.Scanner;

/** Entry point and shared console helpers for the Placify application. */
public class Main {
    static Scanner sc = new Scanner(System.in);
    static JobRepository jobRepo = new JobRepository();
    static JobService jobService = new JobService(jobRepo);

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("       WELCOME TO PLACIFY       ");
        System.out.println("================================");

        try {
            DBConnection.getConnection().close();
        } catch (java.sql.SQLException e) {
            System.out.println("Cannot connect to MySQL: " + e.getMessage());
            System.out.println(
                    "Check config/db.properties and run sql/schema.sql + sql/seed.sql first.");
            return;
        }

        try {
            runMainMenu();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    private static void runMainMenu() {
        while (true) {
            System.out.println("\n1. Student");
            System.out.println("2. Recruiter");
            System.out.println("3. Admin");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    StudentMenu.showPortal(sc, jobService);
                    break;
                case "2":
                    RecruiterMenu.showPortal(sc, jobService);
                    break;
                case "3":
                    AdminMenu.showPortal(sc, jobService);
                    break;
                case "4":
                    System.out.println("Thank you for using Placify!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    public static User login(String expectedRole) {
        System.out.print("Enter email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (email.isEmpty() || password.trim().isEmpty()) {
            System.out.println("Email and password cannot be empty!");
            return null;
        }

        User user = UserDAO.login(email, password);
        if (user != null && user.getRole().equals(expectedRole)) {
            System.out.println("Login successful!");
            System.out.println("Welcome " + user.getName());
            return user;
        }

        System.out.println("Invalid email, password or role!");
        return null;
    }

    public static void sortJobsMenu(Scanner sc, JobService service) {
        System.out.println("\n1. Sort by ID\n2. Sort by Stipend\n3. Sort by Deadline");
        System.out.print("Enter choice: ");
        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1":
                service.sortById();
                break;
            case "2":
                service.sortByStipend();
                break;
            case "3":
                service.sortByDeadline();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    public static void displayApplicationsFiltered(Scanner sc, List<Application> apps) {
        if (apps.isEmpty()) {
            System.out.println("No applications found!");
            return;
        }
        System.out.print("Enter status (APPLIED/SHORTLISTED/REJECTED): ");
        try {
            ApplicationStatus target =
                    ApplicationStatus.valueOf(sc.nextLine().trim().toUpperCase());
            boolean found = false;
            for (Application app : apps) {
                if (app.getStatus() == target) {
                    app.displayDetails();
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No applications with status " + target + ".");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status!");
        }
    }

    public static String promptRequired(String prompt, String fieldName) {
        System.out.print(prompt);
        String value = sc.nextLine().trim();
        if (value.isEmpty()) {
            System.out.println(fieldName + " cannot be empty!");
            return null;
        }
        return value;
    }

    public static String promptPassword() {
        System.out.print("Enter password: ");
        String password = sc.nextLine();
        if (password.trim().isEmpty()) {
            System.out.println("Password cannot be empty!");
            return null;
        }
        return password;
    }

    public static String promptEmail() {
        String email = promptRequired("Enter email: ", "Email");
        if (email == null) {
            return null;
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")) {
            System.out.println("Invalid email format!");
            return null;
        }
        return email.toLowerCase();
    }

    /** The database stores CGPA with 2 decimals, so round what the user types the same way. */
    public static double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public static int promptPositiveInt(String prompt, String invalidMessage) {
        System.out.print(prompt);
        try {
            int value = Integer.parseInt(sc.nextLine().trim());
            if (value <= 0) {
                System.out.println(invalidMessage);
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
            return -1;
        }
    }
}
