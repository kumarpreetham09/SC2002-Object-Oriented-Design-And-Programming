package CompanyRepresentative;

import Application.*;
import Internship.*;
import Student.Student;
import Utility.InputUtils;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * User Interface class for company representative portal.
 * Handles all company representative interactions with the system.
 */
public class CompanyRepUI {
    
    private final CompanyRepController companyRepController;
    
    /**
     * Constructor for CompanyRepUI
     * @param companyRepController The controller for company representative operations
     */
    public CompanyRepUI(CompanyRepController companyRepController) {
        this.companyRepController = companyRepController;
    }
    
    /**
     * Displays login or registration screen
     * @param companyRepRepo The repository
     * @return The logged-in representative, or null if fails
     */
    public CompanyRepresentative displayLoginOrRegister(CompanyRepRepo companyRepRepo) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nCompany Representative Portal");
            System.out.println("--------------------");
            System.out.println("1. Login");
            System.out.println("2. Register New Account");
            System.out.println("3. Forgot Password");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter your choice (1-4): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> {
                    CompanyRepresentative rep = login(companyRepRepo);
                    if (rep != null) {
                        return rep;
                    }
                }
                case 2 -> register();
                case 3 -> forgetPassword(companyRepRepo);
                case 4 -> {
                    return null;
                }
                default -> System.out.println("Invalid choice! Please enter 1-4.");
            }
        }
    }
    
    /**
     * Handles the login process
     * @param companyRepRepo The repository
     * @return The logged-in representative, or null if fails
     */
    private CompanyRepresentative login(CompanyRepRepo companyRepRepo) {
        System.out.print("Enter Company Email: ");
        String email = InputUtils.nextLine().trim().toLowerCase();
        
        if (!InputUtils.isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return null;
        }
        
        CompanyRepresentative rep = companyRepRepo.getRepresentative(email);
        if (rep == null) {
            System.out.println("Email not registered!");
            return null;
        }
        
        System.out.print("Enter Password: ");
        String password = InputUtils.nextLine().trim();
        
        if (!rep.validatePassword(password)) {
            System.out.println("Incorrect password!");
            return null;
        }
        
        if (rep.getApprovalStatus() == CompanyRepresentative.ApprovalStatus.REJECTED) {
            System.out.println("Your account registration has been rejected.");
            return null;
        }
        
        System.out.println("\nLogin successful! Welcome, " + rep.getName() + "!");
        return rep;
    }
    
    /**
     * Handles the registration process
     */
    private void register() {
        System.out.println("\n=== Company Representative Registration ===");
        
        System.out.print("Enter Your Name: ");
        String name = InputUtils.nextLine().trim();
        
        System.out.print("Enter Company Email: ");
        String email = InputUtils.nextLine().trim().toLowerCase();
        
        if (!InputUtils.isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }
        
        System.out.print("Enter Company Name: ");
        String companyName = InputUtils.nextLine().trim();
        
        System.out.print("Enter Department: ");
        String department = InputUtils.nextLine().trim();
        
        System.out.print("Enter Your Position: ");
        String position = InputUtils.nextLine().trim();
        
        System.out.print("Create Password (min 8 characters): ");
        String password = InputUtils.nextLine().trim();
        
        if (password.length() < 8) {
            System.out.println("Password must be at least 8 characters!");
            return;
        }
        
        companyRepController.registerRepresentative(
            name, email, password, companyName, department, position
        );
    }
    
    /**
     * Handles forgot password process
     * @param companyRepRepo The repository
     */
    private void forgetPassword(CompanyRepRepo companyRepRepo) {
        System.out.print("Enter Company Email: ");
        String email = InputUtils.nextLine().trim().toLowerCase();
        
        if (!InputUtils.isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }
        
        CompanyRepresentative rep = companyRepRepo.getRepresentative(email);
        if (rep == null) {
            System.out.println("Email not found!");
            return;
        }
        
        rep.resetPassword();
        companyRepController.saveData();
        System.out.println("Password has been reset to 'password'. Please login with the new password.");
    }
    
    /**
     * Displays the company representative dashboard
     * @param rep The logged-in representative
     */
    public void displayDashboard(CompanyRepresentative rep) {
        while (true) {
            InputUtils.printBigDivider();
            System.out.println("\nCOMPANY REPRESENTATIVE DASHBOARD");
            System.out.println("--------------------");
            System.out.printf("Name: %s | Company: %s | Department: %s\n",
                    rep.getName(), rep.getCompanyName(), rep.getDepartment());
            // Get actual count from repository
            int actualCount = companyRepController.getOpportunityCount(rep.getCompanyEmail());
            System.out.printf("Opportunities Created: %d/5\n", actualCount);
            
            InputUtils.printSmallDivider();
            System.out.println("1. Create New Internship Opportunity");
            System.out.println("2. View My Internship Opportunities");
            System.out.println("3. View Applications for an Opportunity");
            System.out.println("4. Approve/Reject Applications");
            System.out.println("5. Toggle Opportunity Visibility");
            System.out.println("6. Edit Pending Opportunity");
            System.out.println("7. Delete Pending Opportunity");
            System.out.println("8. Generate Company Report");
            System.out.println("9. Adjust Internship Filters");
            System.out.println("10. Change Password");
            System.out.println("11. Logout");
            System.out.print("Enter your choice (1-11): ");
            
            int choice = InputUtils.readInt();
            
            switch (choice) {
                case 1 -> createInternshipOpportunity(rep);
                case 2 -> companyRepController.viewMyOpportunities(rep);
                case 3 -> viewApplicationsForOpportunity();
                case 4 -> processApplications();
                case 5 -> toggleVisibility();
                case 6 -> editOpportunity();
                case 7 -> deleteOpportunity(rep);
                case 8 -> companyRepController.generateCompanyReport(rep.getCompanyName());
                case 9 -> configureFilters(rep);
                case 10 -> changePassword(rep);
                case 11 -> {
                    companyRepController.saveData();
                    System.out.println("Logged out successfully!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-11.");
            }
        }
    }
    
    /**
     * Creates a new internship opportunity
     * @param rep The company representative
     */
    private void createInternshipOpportunity(CompanyRepresentative rep) {
        System.out.println("\n=== Create New Internship Opportunity ===");

        try {
            System.out.print("Enter Title: ");
            String title = InputUtils.nextLine().trim();
            if (title.isEmpty()) {
                System.out.println("Title cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            System.out.print("Enter Description: ");
            String description = InputUtils.nextLine().trim();
            if (description.isEmpty()) {
                System.out.println("Description cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            System.out.println("Select Level:");
            System.out.println("1. BASIC");
            System.out.println("2. INTERMEDIATE");
            System.out.println("3. ADVANCED");
            System.out.print("Enter choice (1-3): ");
            String levelInput = InputUtils.nextLine().trim();
            if (levelInput.isEmpty()) {
                System.out.println("Level cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            int levelChoice;
            try {
                levelChoice = Integer.parseInt(levelInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            if (levelChoice < 1 || levelChoice > 3) {
                System.out.println("Invalid choice! Please enter 1-3. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            InternshipOpportunity.Level level = switch (levelChoice) {
                case 1 -> InternshipOpportunity.Level.BASIC;
                case 2 -> InternshipOpportunity.Level.INTERMEDIATE;
                case 3 -> InternshipOpportunity.Level.ADVANCED;
                default -> InternshipOpportunity.Level.BASIC;
            };

            System.out.println("Select Preferred Major:");
            System.out.println("1. Computer Science (CSC)");
            System.out.println("2. Electrical & Electronic Engineering (EEE)");
            System.out.println("3. Mechanical & Aerospace Engineering (MAE)");
            System.out.println("4. Data Science & AI (DSAI)");
            System.out.println("5. Other/Any");
            System.out.print("Enter choice (1-5): ");
            String majorInput = InputUtils.nextLine().trim();
            if (majorInput.isEmpty()) {
                System.out.println("Major cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            int majorChoice;
            try {
                majorChoice = Integer.parseInt(majorInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            if (majorChoice < 1 || majorChoice > 5) {
                System.out.println("Invalid choice! Please enter 1-5. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            Student.Major major = switch (majorChoice) {
                case 1 -> Student.Major.CSC;
                case 2 -> Student.Major.EEE;
                case 3 -> Student.Major.MAE;
                case 4 -> Student.Major.DSAI;
                default -> Student.Major.OTHER;
            };

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            System.out.print("Enter Opening Date (yyyy-MM-dd): ");
            String openingDateInput = InputUtils.nextLine().trim();
            if (openingDateInput.isEmpty()) {
                System.out.println("Opening Date cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            LocalDate openingDate;
            try {
                openingDate = LocalDate.parse(openingDateInput, formatter);
            } catch (Exception e) {
                System.out.println("Invalid date format! Please use yyyy-MM-dd. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            System.out.print("Enter Closing Date (yyyy-MM-dd): ");
            String closingDateInput = InputUtils.nextLine().trim();
            if (closingDateInput.isEmpty()) {
                System.out.println("Closing Date cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            LocalDate closingDate;
            try {
                closingDate = LocalDate.parse(closingDateInput, formatter);
            } catch (Exception e) {
                System.out.println("Invalid date format! Please use yyyy-MM-dd. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            if (closingDate.isBefore(openingDate)) {
                System.out.println("Closing date cannot be before opening date! Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            System.out.print("Enter Maximum Slots (max 10): ");
            String maxSlotsInput = InputUtils.nextLine().trim();
            if (maxSlotsInput.isEmpty()) {
                System.out.println("Maximum Slots cannot be empty. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            int maxSlots;
            try {
                maxSlots = Integer.parseInt(maxSlotsInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number. Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }
            if (maxSlots < 1 || maxSlots > 10) {
                System.out.println("Maximum slots must be between 1 and 10! Returning to menu.");
                InputUtils.pauseForEnter();
                return;
            }

            companyRepController.createInternshipOpportunity(
                rep, title, description, level, major, openingDate, closingDate, maxSlots
            );

            InputUtils.pauseForEnter();
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            System.out.println("Returning to menu.");
            InputUtils.pauseForEnter();
        }
    }

    /**
     * Deletes a pending opportunity
     * @param rep The company representative
     */
    private void deleteOpportunity(CompanyRepresentative rep) {
        System.out.print("\nEnter Opportunity ID to delete: ");
        String opportunityId = InputUtils.nextLine().trim().toUpperCase();
        
        if (opportunityId.isEmpty()) {
            System.out.println("Opportunity ID cannot be empty.");
            InputUtils.pauseForEnter();
            return;
        }
        
        System.out.println("Only pending opportunities without applications can be deleted.");
        System.out.print("Confirm deletion? (Y/N): ");
        String confirm = InputUtils.nextLine().trim().toUpperCase();
        
        if (!confirm.equals("Y")) {
            System.out.println("Deletion cancelled.");
            InputUtils.pauseForEnter();
            return;
        }
        
        companyRepController.deleteOpportunity(rep, opportunityId);
        InputUtils.pauseForEnter();
    }

    private void configureFilters(CompanyRepresentative rep) {
        companyRepController.configureFilters(rep);
        System.out.println("Filter preferences updated!");
        InputUtils.pauseForEnter();
    }
    
    /**
     * Displays internship opportunities
     * @param opportunities List of opportunities
     */
    public void displayOpportunities(List<InternshipOpportunity> opportunities) {
        if (opportunities.isEmpty()) {
            System.out.println("\nNo internship opportunities created yet.");
            return;
        }
        
        System.out.println("\n=== My Internship Opportunities ===");
        
        for (InternshipOpportunity opp : opportunities) {
            InputUtils.printSmallDivider();
            System.out.println("ID: " + opp.getOpportunityId());
            System.out.println("Title: " + opp.getTitle());
            System.out.println("Level: " + opp.getLevel());
            System.out.println("Status: " + opp.getStatus());
            System.out.println("Visibility: " + (opp.isVisible() ? "ON" : "OFF"));
            System.out.println("Slots: " + opp.getFilledSlots() + "/" + opp.getMaxSlots());
            System.out.println("Opening: " + opp.getOpeningDate());
            System.out.println("Closing: " + opp.getClosingDate());
        }
        
        InputUtils.printSmallDivider();
        InputUtils.pauseForEnter();
    }
    
    /**
     * Views applications for a specific opportunity
     */
    private void viewApplicationsForOpportunity() {
        System.out.print("\nEnter Opportunity ID: ");
        String opportunityId = InputUtils.nextLine().trim().toUpperCase();
        companyRepController.viewApplicationsForOpportunity(opportunityId);
        InputUtils.pauseForEnter();
    }
    
    /**
     * Displays applications
     * @param applications List of applications
     */
    public void displayApplications(List<InternshipApplication> applications) {
        if (applications.isEmpty()) {
            System.out.println("\nNo applications received yet.");
            return;
        }
        
        System.out.println("\n=== Applications ===");
        
        for (InternshipApplication app : applications) {
            InputUtils.printSmallDivider();
            System.out.println("Application ID: " + app.getApplicationId());
            System.out.println("Student ID: " + app.getStudentId());
            System.out.println("Application Date: " + app.getApplicationDate());
            System.out.println("Status: " + app.getStatus());
        }
        
        InputUtils.printSmallDivider();
    }
    
    /**
     * Processes applications (approve/reject)
     */
    private void processApplications() {
        System.out.println("\n1. Approve Application");
        System.out.println("2. Reject Application");
        System.out.print("Enter choice (1-2): ");
        int choice = InputUtils.readInt();
        
        System.out.print("Enter Application ID: ");
        String applicationId = InputUtils.nextLine().trim().toUpperCase();
        
        if (choice == 1) {
            companyRepController.approveApplication(applicationId);
        } else if (choice == 2) {
            companyRepController.rejectApplication(applicationId);
        }
        
        InputUtils.pauseForEnter();
    }
    
    /**
     * Toggles opportunity visibility
     */
    private void toggleVisibility() {
        System.out.print("\nEnter Opportunity ID to toggle visibility: ");
        String opportunityId = InputUtils.nextLine().trim().toUpperCase();
        companyRepController.toggleOpportunityVisibility(opportunityId);
        InputUtils.pauseForEnter();
    }
    
    /**
     * Edits a pending opportunity
     */
    private void editOpportunity() {
        System.out.print("\nEnter Opportunity ID to edit (only pending opportunities can be edited): ");
        String opportunityId = InputUtils.nextLine().trim().toUpperCase();

        // Get the opportunity from the controller
        InternshipOpportunity opportunity = companyRepController.getOpportunity(opportunityId);

        if (opportunity == null) {
            System.out.println("Opportunity not found!");
            InputUtils.pauseForEnter();
            return;
        }

        if (opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            System.out.println("Only pending opportunities can be edited!");
            System.out.println("Current status: " + opportunity.getStatus());
            InputUtils.pauseForEnter();
            return;
        }

        try {
            System.out.println("\n=== Edit Internship Opportunity ===");
            System.out.println("Press Enter to keep existing value");
            InputUtils.printSmallDivider();

            // Edit Title
            System.out.println("Current Title: " + opportunity.getTitle());
            System.out.print("New Title (or press Enter to keep): ");
            String titleInput = InputUtils.nextLine().trim();
            String title = titleInput.isEmpty() ? opportunity.getTitle() : titleInput;

            // Edit Description
            System.out.println("Current Description: " + opportunity.getDescription());
            System.out.print("New Description (or press Enter to keep): ");
            String descriptionInput = InputUtils.nextLine().trim();
            String description = descriptionInput.isEmpty() ? opportunity.getDescription() : descriptionInput;

            // Edit Level
            System.out.println("Current Level: " + opportunity.getLevel());
            System.out.println("Select New Level (or press Enter to keep):");
            System.out.println("1. BASIC");
            System.out.println("2. INTERMEDIATE");
            System.out.println("3. ADVANCED");
            System.out.print("Enter choice (1-3 or Enter to keep): ");
            String levelInput = InputUtils.nextLine().trim();
            InternshipOpportunity.Level level = opportunity.getLevel();
            if (!levelInput.isEmpty()) {
                int levelChoice;
                try {
                    levelChoice = Integer.parseInt(levelInput);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number. Keeping existing value.");
                    levelChoice = 0; // Will keep existing
                }
                if (levelChoice >= 1 && levelChoice <= 3) {
                    level = switch (levelChoice) {
                        case 1 -> InternshipOpportunity.Level.BASIC;
                        case 2 -> InternshipOpportunity.Level.INTERMEDIATE;
                        case 3 -> InternshipOpportunity.Level.ADVANCED;
                        default -> opportunity.getLevel();
                    };
                } else if (levelChoice != 0) {
                    System.out.println("Invalid choice! Keeping existing value.");
                }
            }

            // Edit Preferred Major
            System.out.println("Current Preferred Major: " + opportunity.getPreferredMajor());
            System.out.println("Select New Preferred Major (or press Enter to keep):");
            System.out.println("1. Computer Science (CSC)");
            System.out.println("2. Electrical & Electronic Engineering (EEE)");
            System.out.println("3. Mechanical & Aerospace Engineering (MAE)");
            System.out.println("4. Data Science & AI (DSAI)");
            System.out.println("5. Other/Any");
            System.out.print("Enter choice (1-5 or Enter to keep): ");
            String majorInput = InputUtils.nextLine().trim();
            Student.Major major = opportunity.getPreferredMajor();
            if (!majorInput.isEmpty()) {
                int majorChoice;
                try {
                    majorChoice = Integer.parseInt(majorInput);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number. Keeping existing value.");
                    majorChoice = 0; // Will keep existing
                }
                if (majorChoice >= 1 && majorChoice <= 5) {
                    major = switch (majorChoice) {
                        case 1 -> Student.Major.CSC;
                        case 2 -> Student.Major.EEE;
                        case 3 -> Student.Major.MAE;
                        case 4 -> Student.Major.DSAI;
                        default -> Student.Major.OTHER;
                    };
                } else if (majorChoice != 0) {
                    System.out.println("Invalid choice! Keeping existing value.");
                }
            }

            // Edit Opening Date
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            System.out.println("Current Opening Date: " + opportunity.getOpeningDate());
            System.out.print("New Opening Date (yyyy-MM-dd or Enter to keep): ");
            String openingDateInput = InputUtils.nextLine().trim();
            LocalDate openingDate = opportunity.getOpeningDate();
            if (!openingDateInput.isEmpty()) {
                try {
                    openingDate = LocalDate.parse(openingDateInput, formatter);
                } catch (Exception e) {
                    System.out.println("Invalid date format! Keeping existing value.");
                }
            }

            // Edit Closing Date
            System.out.println("Current Closing Date: " + opportunity.getClosingDate());
            System.out.print("New Closing Date (yyyy-MM-dd or Enter to keep): ");
            String closingDateInput = InputUtils.nextLine().trim();
            LocalDate closingDate = opportunity.getClosingDate();
            if (!closingDateInput.isEmpty()) {
                try {
                    closingDate = LocalDate.parse(closingDateInput, formatter);
                } catch (Exception e) {
                    System.out.println("Invalid date format! Keeping existing value.");
                }
            }

            if (closingDate.isBefore(openingDate)) {
                System.out.println("Warning: Closing date is before opening date! Keeping existing dates.");
                openingDate = opportunity.getOpeningDate();
                closingDate = opportunity.getClosingDate();
            }

            // Edit Max Slots
            System.out.println("Current Max Slots: " + opportunity.getMaxSlots());
            System.out.print("New Max Slots (max 10, or Enter to keep): ");
            String maxSlotsInput = InputUtils.nextLine().trim();
            int maxSlots = opportunity.getMaxSlots();
            if (!maxSlotsInput.isEmpty()) {
                try {
                    maxSlots = Integer.parseInt(maxSlotsInput);
                    if (maxSlots < 1 || maxSlots > 10) {
                        System.out.println("Maximum slots must be between 1 and 10! Keeping existing value.");
                        maxSlots = opportunity.getMaxSlots();
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Keeping existing value.");
                }
            }

            // Confirm update
            System.out.println("\n=== Confirm Changes ===");
            System.out.println("Title: " + title);
            System.out.println("Description: " + description);
            System.out.println("Level: " + level);
            System.out.println("Preferred Major: " + major);
            System.out.println("Opening Date: " + openingDate);
            System.out.println("Closing Date: " + closingDate);
            System.out.println("Max Slots: " + maxSlots);
            System.out.print("\nProceed with update? (Y/N): ");
            String confirm = InputUtils.nextLine().trim().toUpperCase();

            if (confirm.equals("Y")) {
                companyRepController.updateOpportunity(
                    opportunityId, title, description, level, major,
                    openingDate, closingDate, maxSlots
                );
            } else {
                System.out.println("Update cancelled.");
            }

            InputUtils.pauseForEnter();
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            System.out.println("Returning to menu.");
            InputUtils.pauseForEnter();
        }
    }
    
    /**
     * Changes password
     * @param rep The representative
     */
    private void changePassword(CompanyRepresentative rep) {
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
        
        companyRepController.changePassword(rep, newPassword);
        System.out.println("Password changed successfully!");
        InputUtils.pauseForEnter();
    }
}
