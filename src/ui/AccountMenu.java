package ui;

import dao.UserDAO;

import model.Recruiter;
import model.Student;
import model.User;

import java.util.Scanner;

/** Shared account management menu for logged-in students and recruiters. */
public class AccountMenu {

    public static boolean show(Scanner sc, User user) {
        while (true) {
            System.out.println("\n===== MY ACCOUNT (" + user.getDashboardTitle() + ") =====");
            user.displayDetails();
            System.out.println("----------------------");
            System.out.println("1. Edit Name");
            System.out.println("2. Change Password");
            System.out.println("3. Update Profile Details");
            System.out.println("4. Delete My Account");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    editName(sc, user);
                    break;
                case "2":
                    changePassword(sc, user);
                    break;
                case "3":
                    updateProfileDetails(sc, user);
                    break;
                case "4":
                    if (deleteMyAccount(sc, user)) {
                        return true;
                    }
                    break;
                case "5":
                    return false;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void editName(Scanner sc, User user) {
        String name = Main.promptRequired("New name: ", "Name");
        if (name == null) return;
        if (UserDAO.updateUserName(user.getId(), name)) {
            user.setName(name);
            System.out.println("Name updated.");
        }
    }

    private static void changePassword(Scanner sc, User user) {
        System.out.print("Current password: ");
        String current = sc.nextLine();
        if (!user.checkPassword(current)) {
            System.out.println("Incorrect current password.");
            return;
        }

        String newPass = Main.promptPassword();
        if (newPass == null) return;

        System.out.print("Confirm new password: ");
        String confirm = sc.nextLine();
        if (!newPass.equals(confirm)) {
            System.out.println("Passwords do not match.");
            return;
        }

        if (UserDAO.updatePassword(user.getId(), newPass)) {
            user.setPassword(newPass);
            System.out.println("Password changed.");
        }
    }

    private static void updateProfileDetails(Scanner sc, User user) {
        if (user instanceof Student) {
            Student student = (Student) user;
            System.out.println("(CGPA can only be changed by the placement admin.)");
            System.out.print("New branch (blank to keep): ");
            String branch = sc.nextLine().trim().toUpperCase();

            System.out.print("New 10-digit phone (blank to keep): ");
            String phone = sc.nextLine().trim();
            if (!phone.isEmpty() && !Student.isValidPhone(phone)) {
                System.out.println("Phone must be exactly 10 digits!");
                return;
            }

            System.out.print("New graduation year (blank to keep): ");
            String batchText = sc.nextLine().trim();
            Integer batch = student.getBatch();
            if (!batchText.isEmpty()) {
                try {
                    batch = Integer.parseInt(batchText);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number!");
                    return;
                }
                if (!Student.isValidBatch(batch)) {
                    System.out.println("Invalid graduation year!");
                    return;
                }
            }

            System.out.print("New resume link (blank to keep): ");
            String resume = sc.nextLine().trim();

            System.out.print(
                    "Skills, comma-separated (replaces your current list, blank to keep): ");
            String skillLine = sc.nextLine().trim();
            if (!skillLine.isEmpty()) {
                student.getSkills().clear();
                for (String skill : skillLine.split(",")) {
                    student.addSkill(skill);
                }
            }

            if (!branch.isEmpty()) student.setBranch(branch);
            if (!phone.isEmpty()) student.setPhone(phone);
            student.setBatch(batch);
            if (!resume.isEmpty()) student.setResumeUrl(resume);
            if (UserDAO.updateStudentProfile(student)) {
                System.out.println("Student profile updated.");
            }
        } else if (user instanceof Recruiter) {
            Recruiter recruiter = (Recruiter) user;
            System.out.print("New designation (blank to keep): ");
            String designation = sc.nextLine().trim();
            if (designation.isEmpty()) {
                System.out.println("Nothing changed.");
                return;
            }

            recruiter.setDesignation(designation);
            if (UserDAO.updateRecruiterProfile(recruiter)) {
                System.out.println("Recruiter profile updated.");
            }
        }
    }

    private static boolean deleteMyAccount(Scanner sc, User user) {
        System.out.println("\nWARNING: This will permanently delete your account.");
        System.out.print("Type 'DELETE' to confirm: ");
        String confirm = sc.nextLine().trim();
        if (!confirm.equals("DELETE")) {
            System.out.println("Cancelled.");
            return false;
        }
        if (UserDAO.deleteAccount(user.getId())) {
            System.out.println("Account deleted. Logging out...");
            return true;
        }
        return false;
    }
}
