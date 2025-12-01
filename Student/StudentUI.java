package Student;

import Internship.*;
import Application.*;
import Utility.InputUtils;
import java.util.List;

/**
 * User Interface class for student portal.
 * Handles all student interactions with the system.
 */
public class StudentUI {
    
    private final StudentController studentController;
    
    /**
     * Constructor for StudentUI
     * @param studentController The controller for student operations
     */
    public StudentUI(StudentController studentController) {
        this.studentController = studentController;
    }
    
    /**
     * Displays the login screen for students
     * @param studentRepo The student repository
     * @return The logged-in student, or null if login fails
     */
    public Student displayLogin(StudentRepo studentRepo) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nStudent Portal Login");
            System.out.println("--------------------");
            System.out.println("1. Login");
            System.out.println("2. Forgot Password");
            System.out.println("3. Back to Main Menu");
            System.out.print("Enter your choice (1-3): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> {
                    Student student = login(studentRepo);
                    if (student != null) {
                        return student;
                    }
                }
                case 2 -> forgetPassword(studentRepo);
                case 3 -> {
                    return null;
                }
                default -> System.out.println("Invalid choice! Please enter 1-3.");
            }
        }
    }
    
    /**
     * Handles the login process
     * @param studentRepo The student repository
     * @return The logged-in student, or null if login fails
     */
    private Student login(StudentRepo studentRepo) {
        System.out.print("Enter Student ID (e.g., U1234567A): ");
        String studentId = InputUtils.nextLine().trim().toUpperCase();
        
        if (!InputUtils.isValidStudentId(studentId)) {
            System.out.println("Invalid student ID format!");
            return null;
        }
        
        Student student = studentRepo.getStudent(studentId);
        if (student == null) {
            System.out.println("Student ID not found!");
            return null;
        }
        
        System.out.print("Enter Password: ");
        String password = InputUtils.nextLine().trim();
        
        if (!student.validatePassword(password)) {
            System.out.println("Incorrect password!");
            return null;
        }
        
        System.out.println("\nLogin successful! Welcome, " + student.getName() + "!");
        return student;
    }
    
    /**
     * Handles the forgot password process
     * @param studentRepo The student repository
     */
    private void forgetPassword(StudentRepo studentRepo) {
        System.out.print("Enter Student ID (e.g., U1234567A): ");
        String studentId = InputUtils.nextLine().trim().toUpperCase();
        
        if (!InputUtils.isValidStudentId(studentId)) {
            System.out.println("Invalid student ID format!");
            return;
        }
        
        Student student = studentRepo.getStudent(studentId);
        if (student == null) {
            System.out.println("Student ID not found!");
            return;
        }
        
        student.resetPassword();
        studentController.saveData();
        System.out.println("Password has been reset to 'password'. Please login with the new password.");
    }
    
    /**
     * Displays the student dashboard
     * @param student The logged-in student
     */
    public void displayDashboard(Student student) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nSTUDENT DASHBOARD");
            System.out.println("--------------------");
            System.out.printf("Name: %s | ID: %s | Year %d | Major: %s\n",
                    student.getName(), student.getUserId(), 
                    student.getYearOfStudy(), student.getMajor());
            
            if (student.hasAcceptedPlacement()) {
                System.out.println("*** You have accepted an internship placement ***");
            }
            
            InputUtils.printSmallDivider();
            System.out.println("1. View Available Internship Opportunities");
            System.out.println("2. Adjust Internship Filters");
            System.out.println("3. View My Applications");
            System.out.println("4. Apply for Internship");
            System.out.println("5. Accept Placement Offer");
            System.out.println("6. Request Application Withdrawal");
            System.out.println("7. Change Password");
            System.out.println("8. Logout");
            System.out.print("Enter your choice (1-8): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> studentController.viewInternshipOpportunities(student);
                case 2 -> configureFilters(student);
                case 3 -> studentController.viewApplications(student);
                case 4 -> applyForInternship(student);
                case 5 -> acceptPlacement(student);
                case 6 -> requestWithdrawal(student);
                case 7 -> changePassword(student);
                case 8 -> {
                    studentController.saveData();
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-8.");
            }
        }
    }
    
    /**
     * Displays internship opportunities
     * @param opportunities List of opportunities
     * @param student The student viewing
     */
    public void displayOpportunities(List<InternshipOpportunity> opportunities, Student student) {
        if (opportunities.isEmpty()) {
            System.out.println("\nNo internship opportunities available for your profile.");
            return;
        }
        
        System.out.println("\n=== Available Internship Opportunities ===");
        System.out.println("(Based on your Year " + student.getYearOfStudy() + 
                         " status and " + student.getMajor() + " major)");
        
        for (InternshipOpportunity opp : opportunities) {
            InputUtils.printSmallDivider();
            System.out.println("ID: " + opp.getOpportunityId());
            System.out.println("Title: " + opp.getTitle());
            System.out.println("Company: " + opp.getCompanyName());
            System.out.println("Description: " + opp.getDescription());
            System.out.println("Level: " + opp.getLevel());
            System.out.println("Preferred Major: " + opp.getPreferredMajor());
            System.out.println("Opening Date: " + opp.getOpeningDate());
            System.out.println("Closing Date: " + opp.getClosingDate());
            System.out.println("Available Slots: " + opp.getAvailableSlots() + "/" + opp.getMaxSlots());
        }
        
        InputUtils.printSmallDivider();
        InputUtils.pauseForEnter();
    }
    
    /**
     * Displays student's applications
     * @param applications List of applications
     * @param internshipController Controller for getting internship details
     */
    public void displayApplications(List<InternshipApplication> applications, 
                                   InternshipController internshipController) {
        if (applications.isEmpty()) {
            System.out.println("\nYou have not applied for any internships yet.");
            return;
        }
        
        System.out.println("\n=== My Internship Applications ===");
        
        for (InternshipApplication app : applications) {
            InputUtils.printSmallDivider();
            System.out.println("Application ID: " + app.getApplicationId());
            System.out.println("Opportunity ID: " + app.getOpportunityId());
            
            InternshipOpportunity opp = internshipController.getOpportunity(app.getOpportunityId());
            if (opp != null) {
                System.out.println("Position: " + opp.getTitle());
                System.out.println("Company: " + opp.getCompanyName());
            }
            
            System.out.println("Application Date: " + app.getApplicationDate());
            System.out.println("Status: " + app.getStatus());
            
            if (app.getStatus() == InternshipApplication.Status.SUCCESSFUL) {
                System.out.println("*** You can accept this placement offer! ***");
            }
        }
        
        InputUtils.printSmallDivider();
        InputUtils.pauseForEnter();
    }
    
    /**
     * Handles internship application process
     * @param student The student applying
     */
    private void applyForInternship(Student student) {
        System.out.print("\nEnter Internship Opportunity ID (e.g., INT-1001): ");
        String opportunityId = InputUtils.nextLine().trim().toUpperCase();
        
        if (studentController.applyForInternship(student, opportunityId)) {
            System.out.println("Application submitted successfully!");
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Allows students to edit their filter preferences.
     */
    private void configureFilters(Student student) {
        studentController.configureFilters(student);
        System.out.println("Filter preferences updated!");
        InputUtils.pauseForEnter();
    }
    
    /**
     * Handles placement acceptance
     * @param student The student
     */
    private void acceptPlacement(Student student) {
        System.out.print("\nEnter Application ID to accept (e.g., APP-0001): ");
        String applicationId = InputUtils.nextLine().trim().toUpperCase();
        
        if (studentController.acceptPlacement(student, applicationId)) {
            System.out.println("Placement accepted successfully!");
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Handles withdrawal request
     * @param student The student
     */
    private void requestWithdrawal(Student student) {
        System.out.print("\nEnter Application ID to withdraw (e.g., APP-0001): ");
        String applicationId = InputUtils.nextLine().trim().toUpperCase();
        
        System.out.print("Enter reason for withdrawal: ");
        String reason = InputUtils.nextLine().trim();
        
        if (studentController.requestWithdrawal(student, applicationId, reason)) {
            System.out.println("Withdrawal request submitted successfully!");
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Handles password change
     * @param student The student
     */
    private void changePassword(Student student) {
        System.out.println("\nChange Password");
        System.out.print("Enter new password (min 8 characters): ");
        String newPassword = InputUtils.nextLine().trim();
        
        if (newPassword.length() < 8) {
            System.out.println("Password must be at least 8 characters long!");
            return;
        }
        
        System.out.print("Confirm new password: ");
        String confirmPassword = InputUtils.nextLine().trim();
        
        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match!");
            return;
        }
        
        studentController.changePassword(student, newPassword);
        System.out.println("Password changed successfully!");
        InputUtils.pauseForEnter();
    }
}
