package CareerCenterStaff;

import CompanyRepresentative.CompanyRepresentative;
import Student.Student;
import Internship.InternshipOpportunity;
import Application.InternshipApplication;
import Utility.InputUtils;
import java.util.List;

/**
 * User Interface class for career center staff portal.
 * Handles all staff interactions with the system including approvals and report generation.
 */
public class StaffUI {
    
    private final StaffController staffController;
    
    /**
     * Constructor for StaffUI
     * @param staffController The controller for staff operations
     */
    public StaffUI(StaffController staffController) {
        this.staffController = staffController;
    }
    
    /**
     * Displays the login screen for staff
     * @param staffRepo The staff repository
     * @return The logged-in staff member, or null if login fails
     */
    public CareerCenterStaff displayLogin(StaffRepo staffRepo) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nCareer Center Staff Portal Login");
            System.out.println("--------------------");
            System.out.println("1. Login");
            System.out.println("2. Forgot Password");
            System.out.println("3. Back to Main Menu");
            System.out.print("Enter your choice (1-3): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> {
                    CareerCenterStaff staff = login(staffRepo);
                    if (staff != null) {
                        return staff;
                    }
                }
                case 2 -> forgetPassword(staffRepo);
                case 3 -> {
                    return null;
                }
                default -> System.out.println("Invalid choice! Please enter 1-3.");
            }
        }
    }
    
    /**
     * Handles the login process
     * @param staffRepo The staff repository
     * @return The logged-in staff member, or null if login fails
     */
    private CareerCenterStaff login(StaffRepo staffRepo) {
        System.out.print("Enter NTU Account ID (e.g., sng001): ");
        String staffId = InputUtils.nextLine().trim().toLowerCase();
        
        CareerCenterStaff staff = staffRepo.getStaff(staffId);
        if (staff == null) {
            System.out.println("Staff ID not found!");
            return null;
        }
        
        System.out.print("Enter Password: ");
        String password = InputUtils.nextLine().trim();
        
        if (!staff.validatePassword(password)) {
            System.out.println("Incorrect password!");
            return null;
        }
        
        System.out.println("\nLogin successful! Welcome, " + staff.getName() + "!");
        return staff;
    }
    
    /**
     * Handles the forgot password process
     * @param staffRepo The staff repository
     */
    private void forgetPassword(StaffRepo staffRepo) {
        System.out.print("Enter NTU Account ID (e.g., sng001): ");
        String staffId = InputUtils.nextLine().trim().toLowerCase();
        
        CareerCenterStaff staff = staffRepo.getStaff(staffId);
        if (staff == null) {
            System.out.println("Staff ID not found!");
            return;
        }
        
        staff.resetPassword();
        staffController.saveData();
        System.out.println("Password has been reset to 'password'. Please login with the new password.");
    }
    
    /**
     * Displays the staff dashboard
     * @param staff The logged-in staff member
     */
    public void displayDashboard(CareerCenterStaff staff) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nCAREER CENTER STAFF DASHBOARD");
            System.out.println("--------------------");
            System.out.printf("Name: %s | Department: %s | Staff ID: %s\n",
                    staff.getName(), staff.getStaffDepartment(), staff.getStaffId());
            
            InputUtils.printSmallDivider();
            System.out.println("=== APPROVALS ===");
            System.out.println("1. View & Approve/Reject Company Representative Accounts");
            System.out.println("2. View & Approve/Reject Internship Opportunities");
            System.out.println("3. View & Process Student Withdrawal Requests");
            
            System.out.println("\n=== REPORTS ===");
            System.out.println("4. Generate Internship Opportunities Report");
            System.out.println("5. Generate Application Statistics Report");
            
            System.out.println("\n=== SYSTEM ===");
            System.out.println("6. Change Password");
            System.out.println("7. Adjust Internship Filters");
            System.out.println("8. View All Internship Opportunities");
            System.out.println("9. Logout");
            
            System.out.print("\nEnter your choice (1-9): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> manageRepresentativeAccounts();
                case 2 -> manageInternshipOpportunities();
                case 3 -> manageWithdrawalRequests();
                case 4 -> generateInternshipReport();
                case 5 -> staffController.generateApplicationReport();
                case 6 -> changePassword(staff);
                case 7 -> configureFilters(staff);
                case 8 -> viewAllOpportunities(staff);
                case 9 -> {
                    staffController.saveData();
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-9.");
            }
        }
    }
    
    /**
     * Manages company representative account approvals
     */
    private void manageRepresentativeAccounts() {
        System.out.println("\n=== Company Representative Account Management ===");
        System.out.println("1. View Pending Accounts");
        System.out.println("2. Approve Account");
        System.out.println("3. Reject Account");
        System.out.println("4. Back");
        System.out.print("Enter choice (1-4): ");
        
        int choice = InputUtils.readInt();
        
        switch (choice) {
            case 1 -> staffController.viewPendingRepresentatives();
            case 2 -> {
                System.out.print("Enter Company Email to approve: ");
                String email = InputUtils.nextLine().trim().toLowerCase();
                staffController.approveRepresentativeAccount(email);
            }
            case 3 -> {
                System.out.print("Enter Company Email to reject: ");
                String email = InputUtils.nextLine().trim().toLowerCase();
                staffController.rejectRepresentativeAccount(email);
            }
            case 4 -> { return; }
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Manages internship opportunity approvals
     */
    private void manageInternshipOpportunities() {
        System.out.println("\n=== Internship Opportunity Management ===");
        System.out.println("1. View Pending Opportunities");
        System.out.println("2. Approve Opportunity");
        System.out.println("3. Reject Opportunity");
        System.out.println("4. Back");
        System.out.print("Enter choice (1-4): ");
        
        int choice = InputUtils.readInt();
        
        switch (choice) {
            case 1 -> staffController.viewPendingOpportunities();
            case 2 -> {
                System.out.print("Enter Opportunity ID to approve: ");
                String oppId = InputUtils.nextLine().trim().toUpperCase();
                staffController.approveInternshipOpportunity(oppId);
            }
            case 3 -> {
                System.out.print("Enter Opportunity ID to reject: ");
                String oppId = InputUtils.nextLine().trim().toUpperCase();
                staffController.rejectInternshipOpportunity(oppId);
            }
            case 4 -> { return; }
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Manages student withdrawal requests
     */
    private void manageWithdrawalRequests() {
        System.out.println("\n=== Withdrawal Request Management ===");
        System.out.println("1. View Pending Withdrawal Requests");
        System.out.println("2. Approve Withdrawal");
        System.out.println("3. Reject Withdrawal");
        System.out.println("4. Back");
        System.out.print("Enter choice (1-4): ");
        
        int choice = InputUtils.readInt();
        
        switch (choice) {
            case 1 -> staffController.viewPendingWithdrawals();
            case 2 -> {
                System.out.print("Enter Application ID to approve withdrawal: ");
                String appId = InputUtils.nextLine().trim().toUpperCase();
                staffController.approveWithdrawalRequest(appId);
            }
            case 3 -> {
                System.out.print("Enter Application ID to reject withdrawal: ");
                String appId = InputUtils.nextLine().trim().toUpperCase();
                staffController.rejectWithdrawalRequest(appId);
            }
            case 4 -> { return; }
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Displays pending company representatives
     * @param representatives List of pending representatives
     */
    public void displayPendingRepresentatives(List<CompanyRepresentative> representatives) {
        if (representatives.isEmpty()) {
            System.out.println("\nNo pending company representative accounts.");
            return;
        }
        
        System.out.println("\n=== Pending Company Representative Accounts ===");
        
        for (CompanyRepresentative rep : representatives) {
            InputUtils.printSmallDivider();
            System.out.println("Name: " + rep.getName());
            System.out.println("Email: " + rep.getCompanyEmail());
            System.out.println("Company: " + rep.getCompanyName());
            System.out.println("Department: " + rep.getDepartment());
            System.out.println("Position: " + rep.getPosition());
            System.out.println("Status: " + rep.getApprovalStatus());
        }
        
        InputUtils.printSmallDivider();
    }
    
    /**
     * Displays pending internship opportunities
     * @param opportunities List of pending opportunities
     */
    public void displayPendingOpportunities(List<InternshipOpportunity> opportunities) {
        if (opportunities.isEmpty()) {
            System.out.println("\nNo pending internship opportunities.");
            return;
        }
        
        System.out.println("\n=== Pending Internship Opportunities ===");
        
        for (InternshipOpportunity opp : opportunities) {
            InputUtils.printSmallDivider();
            System.out.println("ID: " + opp.getOpportunityId());
            System.out.println("Title: " + opp.getTitle());
            System.out.println("Company: " + opp.getCompanyName());
            System.out.println("Level: " + opp.getLevel());
            System.out.println("Description: " + opp.getDescription());
            System.out.println("Preferred Major: " + opp.getPreferredMajor());
            System.out.println("Max Slots: " + opp.getMaxSlots());
            System.out.println("Opening: " + opp.getOpeningDate());
            System.out.println("Closing: " + opp.getClosingDate());
            System.out.println("Status: " + opp.getStatus());
        }
        
        InputUtils.printSmallDivider();
    }

    public void displayOpportunitiesList(String heading, List<InternshipOpportunity> opportunities) {
        if (opportunities == null || opportunities.isEmpty()) {
            System.out.println("\nNo internship opportunities match the selected filters.");
            return;
        }
        System.out.println("\n=== " + heading + " ===");
        for (InternshipOpportunity opp : opportunities) {
            InputUtils.printSmallDivider();
            System.out.println("ID: " + opp.getOpportunityId());
            System.out.println("Title: " + opp.getTitle());
            System.out.println("Company: " + opp.getCompanyName());
            System.out.println("Level: " + opp.getLevel());
            System.out.println("Preferred Major: " + opp.getPreferredMajor());
            System.out.println("Closing Date: " + opp.getClosingDate());
            System.out.println("Status: " + opp.getStatus());
        }
        InputUtils.printSmallDivider();
    }
    
    /**
     * Displays pending withdrawal requests
     * @param withdrawals List of pending withdrawals
     */
    public void displayPendingWithdrawals(List<InternshipApplication> withdrawals) {
        if (withdrawals.isEmpty()) {
            System.out.println("\nNo pending withdrawal requests.");
            return;
        }
        
        System.out.println("\n=== Pending Withdrawal Requests ===");
        
        for (InternshipApplication app : withdrawals) {
            InputUtils.printSmallDivider();
            System.out.println("Application ID: " + app.getApplicationId());
            System.out.println("Student ID: " + app.getStudentId());
            System.out.println("Opportunity ID: " + app.getOpportunityId());
            System.out.println("Reason: " + app.getWithdrawalReason());
            System.out.println("Post-Placement: " + (app.isPostPlacement() ? "Yes" : "No"));
            System.out.println("Status: " + app.getStatus());
        }
        
        InputUtils.printSmallDivider();
    }
    
    /**
     * Generates internship report with filters
     */
    private void generateInternshipReport() {
        System.out.println("\n=== Generate Internship Report ===");
        System.out.println("Apply filters (press Enter to skip):");
        
        System.out.println("Filter by Status:");
        System.out.println("1. PENDING");
        System.out.println("2. APPROVED");
        System.out.println("3. REJECTED");
        System.out.println("4. FILLED");
        System.out.println("5. All (no filter)");
        System.out.print("Enter choice (1-5): ");
        int statusChoice = InputUtils.readInt();
        InternshipOpportunity.Status status = switch (statusChoice) {
            case 1 -> InternshipOpportunity.Status.PENDING;
            case 2 -> InternshipOpportunity.Status.APPROVED;
            case 3 -> InternshipOpportunity.Status.REJECTED;
            case 4 -> InternshipOpportunity.Status.FILLED;
            default -> null;
        };
        
        System.out.println("Filter by Level:");
        System.out.println("1. BASIC");
        System.out.println("2. INTERMEDIATE");
        System.out.println("3. ADVANCED");
        System.out.println("4. All (no filter)");
        System.out.print("Enter choice (1-4): ");
        int levelChoice = InputUtils.readInt();
        InternshipOpportunity.Level level = switch (levelChoice) {
            case 1 -> InternshipOpportunity.Level.BASIC;
            case 2 -> InternshipOpportunity.Level.INTERMEDIATE;
            case 3 -> InternshipOpportunity.Level.ADVANCED;
            default -> null;
        };
        
        System.out.println("Filter by Major:");
        System.out.println("1. Computer Science (CSC)");
        System.out.println("2. Data Science & AI (DSAI)");
        System.out.println("3. Other specific major");
        System.out.println("4. All (no filter)");
        System.out.print("Enter choice (1-4): ");
        int majorChoice = InputUtils.readInt();
        Student.Major major = switch (majorChoice) {
            case 1 -> Student.Major.CSC;
            case 2 -> Student.Major.DSAI;
            case 3 -> Student.Major.OTHER;
            default -> null;
        };
        
        System.out.print("Filter by Company Name (press Enter to skip): ");
        String companyName = InputUtils.nextLine().trim();
        if (companyName.isEmpty()) {
            companyName = null;
        }
        
        staffController.generateInternshipReport(status, level, major, companyName);
        InputUtils.pauseForEnter();
    }
    
    /**
     * Changes password for staff
     * @param staff The staff member
     */
    private void changePassword(CareerCenterStaff staff) {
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
        
        staffController.changePassword(staff, newPassword);
        System.out.println("Password changed successfully!");
        InputUtils.pauseForEnter();
    }

    private void configureFilters(CareerCenterStaff staff) {
        staffController.configureFilters(staff);
        System.out.println("Filter preferences updated!");
        InputUtils.pauseForEnter();
    }

    private void viewAllOpportunities(CareerCenterStaff staff) {
        staffController.viewAllOpportunities(staff);
        InputUtils.pauseForEnter();
    }
}
