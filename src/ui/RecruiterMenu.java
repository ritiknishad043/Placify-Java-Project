package ui;

import dao.ApplicationDAO;
import dao.UserDAO;

import exception.InvalidInputException;
import exception.JobNotFoundException;

import model.Application;
import model.ApplicationStatus;
import model.Recruiter;
import model.User;

import service.JobService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console portal and dashboard for recruiter users. */
public class RecruiterMenu {

    public static void showPortal(Scanner sc, JobService jobService) {
        while (true) {
            System.out.println("\n----- RECRUITER PORTAL -----");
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
                    User user = Main.login("RECRUITER");
                    if (user instanceof Recruiter) {
                        showDashboard(sc, (Recruiter) user, jobService);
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
        String name = Main.promptRequired("Enter name: ", "Name");
        if (name == null) return;

        String email = Main.promptEmail();
        if (email == null) return;

        String password = Main.promptPassword();
        if (password == null) return;

        AdminMenu.viewCompanies();
        int companyId =
                Main.promptPositiveInt(
                        "Enter your Company ID from the list above: ", "Invalid Company ID!");
        if (companyId == -1) return;

        String designation = Main.promptRequired("Enter designation: ", "Designation");
        if (designation == null) return;

        Recruiter recruiter = new Recruiter(0, name, email, password, companyId, designation);
        if (UserDAO.registerRecruiter(recruiter)) {
            System.out.println("Recruiter registered successfully!");
        }
    }

    private static void showDashboard(Scanner sc, Recruiter recruiter, JobService jobService) {
        while (true) {
            System.out.println("\n===== " + recruiter.getDashboardTitle() + " =====");
            System.out.println("1. My Profile");
            System.out.println("2. Post Job");
            System.out.println("3. View My Posted Jobs");
            System.out.println("4. Edit Job");
            System.out.println("5. Delete Job");
            System.out.println("6. View Job Applicants");
            System.out.println("7. Update Application Status");
            System.out.println("8. Logout");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    if (AccountMenu.show(sc, recruiter)) {
                        return;
                    }
                    break;
                case "2":
                    saveOrUpdateJob(sc, recruiter, jobService, -1);
                    break;
                case "3":
                    jobService.displayRecruiterJobs(recruiter.getId());
                    break;
                case "4":
                    int editId =
                            Main.promptPositiveInt("Enter Job ID to edit: ", "Invalid Job ID!");
                    if (editId != -1) saveOrUpdateJob(sc, recruiter, jobService, editId);
                    break;
                case "5":
                    deleteJob(recruiter, jobService);
                    break;
                case "6":
                    viewJobApplicants(sc, recruiter);
                    break;
                case "7":
                    updateApplicationStatus(sc, recruiter);
                    break;
                case "8":
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void saveOrUpdateJob(
            Scanner sc, Recruiter recruiter, JobService jobService, int editJobId) {
        try {
            String title = Main.promptRequired("Enter job title: ", "Job title");
            if (title == null) return;

            String description = Main.promptRequired("Enter job description: ", "Job description");
            if (description == null) return;

            String location =
                    Main.promptRequired("Enter location (e.g. Remote, Pune): ", "Location");
            if (location == null) return;

            System.out.println("Job type: 1. Internship  2. Full-time  3. Part-time");
            System.out.print("Enter choice: ");
            String jobType;
            switch (sc.nextLine().trim()) {
                case "1":
                    jobType = "Internship";
                    break;
                case "2":
                    jobType = "Full-time";
                    break;
                case "3":
                    jobType = "Part-time";
                    break;
                default:
                    throw new InvalidInputException("Invalid job type choice!");
            }

            System.out.print("Enter stipend: ");
            double stipend = Double.parseDouble(sc.nextLine().trim());
            if (Double.isNaN(stipend) || Double.isInfinite(stipend) || stipend < 0) {
                throw new InvalidInputException("Stipend cannot be negative!");
            }

            System.out.print(
                    editJobId == -1 ? "Enter openings: " : "Enter openings still available: ");
            int openings = Integer.parseInt(sc.nextLine().trim());
            if (editJobId == -1 && openings <= 0) {
                throw new InvalidInputException("Openings must be greater than 0!");
            }
            if (openings < 0) {
                throw new InvalidInputException("Openings cannot be negative!");
            }

            System.out.print("Enter minimum CGPA: ");
            double minCgpa = Double.parseDouble(sc.nextLine().trim());
            if (Double.isNaN(minCgpa) || minCgpa < 0 || minCgpa > 10) {
                throw new InvalidInputException("Minimum CGPA must be between 0 and 10!");
            }
            minCgpa = Main.round2(minCgpa);

            System.out.print("Enter deadline (YYYY-MM-DD): ");
            LocalDate deadline = LocalDate.parse(sc.nextLine().trim());
            if (editJobId == -1 && deadline.isBefore(LocalDate.now())) {
                throw new InvalidInputException("Deadline cannot be in the past!");
            }

            if (editJobId == -1) {
                if (jobService.createJob(
                        recruiter.getId(),
                        title,
                        description,
                        location,
                        jobType,
                        stipend,
                        openings,
                        minCgpa,
                        deadline)) {
                    System.out.println("Job posted successfully!");
                }
            } else {
                if (jobService.updateJob(
                        editJobId,
                        recruiter.getId(),
                        title,
                        description,
                        location,
                        jobType,
                        stipend,
                        openings,
                        minCgpa,
                        deadline)) {
                    System.out.println("Job updated successfully!");
                } else {
                    System.out.println("Unable to update job (job may not belong to you).");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format! Use YYYY-MM-DD.");
        } catch (InvalidInputException | JobNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void deleteJob(Recruiter recruiter, JobService jobService) {
        int jobId = Main.promptPositiveInt("Enter Job ID to delete: ", "Invalid Job ID!");
        if (jobId == -1) return;

        try {
            int applicants = jobService.countApplicants(jobId);
            if (applicants > 0) {
                System.out.println(
                        "WARNING: "
                                + applicants
                                + " application(s) for this job will be deleted too.");
                System.out.print("Type 'DELETE' to confirm: ");
                if (!Main.sc.nextLine().trim().equals("DELETE")) {
                    System.out.println("Cancelled.");
                    return;
                }
            }
            if (jobService.deleteJob(jobId, recruiter.getId())) {
                System.out.println("Job deleted successfully!");
            } else {
                System.out.println("Unable to delete job (job does not belong to you).");
            }
        } catch (JobNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewJobApplicants(Scanner sc, Recruiter recruiter) {
        int jobId = Main.promptPositiveInt("Enter Job ID: ", "Invalid Job ID!");
        if (jobId == -1) return;

        List<Application> applicants = ApplicationDAO.loadJobApplicants(jobId, recruiter.getId());
        if (applicants.isEmpty()) {
            System.out.println("No applicants found (or job does not belong to you)!");
            return;
        }
        System.out.print("Filter by status? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            Main.displayApplicationsFiltered(sc, applicants);
            return;
        }
        for (Application app : applicants) {
            app.displayDetails();
        }
    }

    private static void updateApplicationStatus(Scanner sc, Recruiter recruiter) {
        int applicationId =
                Main.promptPositiveInt("Enter Application ID: ", "Invalid Application ID!");
        if (applicationId == -1) return;

        System.out.println("1. Shortlist");
        System.out.println("2. Reject");
        System.out.print("Enter choice: ");
        String choice = sc.nextLine().trim();

        ApplicationStatus status;
        if (choice.equals("1")) {
            status = ApplicationStatus.SHORTLISTED;
        } else if (choice.equals("2")) {
            status = ApplicationStatus.REJECTED;
        } else {
            System.out.println("Invalid choice!");
            return;
        }

        if (ApplicationDAO.updateApplicationStatus(applicationId, recruiter.getId(), status)) {
            System.out.println("Application status updated!");
        } else {
            System.out.println("Application status was not changed.");
        }
    }
}
