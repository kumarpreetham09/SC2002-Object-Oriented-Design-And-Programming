package CompanyRepresentative;

import Application.*;
import Internship.*;
import Report.*;
import Student.Student;
import Utility.FilterInputHelper;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller class for managing company representative operations.
 * Handles business logic for company representatives including creating internships
 * and managing applications.
 */
public class CompanyRepController {
    
    private final CompanyRepUI companyRepUI;
    private final CompanyRepRepo companyRepRepo;
    private final InternshipController internshipController;
    private final ApplicationController applicationController;
    private final ReportController reportController;
    
    /**
     * Constructor for CompanyRepController
     * @param internshipController Controller for internship operations
     * @param applicationController Controller for application operations
     * @param reportController Controller for report operations
     */
    public CompanyRepController(InternshipController internshipController,
                                ApplicationController applicationController,
                                ReportController reportController) {
        this.internshipController = internshipController;
        this.applicationController = applicationController;
        this.reportController = reportController;
        this.companyRepRepo = new CompanyRepRepo();
        this.companyRepUI = new CompanyRepUI(this);
    }
    
    /**
     * Runs the company representative portal
     */
    public void runPortal() {
        CompanyRepresentative currentRep = companyRepUI.displayLoginOrRegister(companyRepRepo);
        if (currentRep != null && currentRep.isApproved()) {
            companyRepUI.displayDashboard(currentRep);
        } else if (currentRep != null) {
            System.out.println("\nYour account is pending approval from Career Center Staff.");
            System.out.println("Please try again later.");
        }
    }
    
    /**
     * Registers a new company representative
     * @param name Representative name
     * @param email Company email
     * @param password Password
     * @param companyName Company name
     * @param department Department
     * @param position Position
     * @return true if registration successful
     */
    public boolean registerRepresentative(String name, String email, String password,
                                         String companyName, String department, String position) {
        if (companyRepRepo.emailExists(email)) {
            System.out.println("Email already registered!");
            return false;
        }
        
        CompanyRepresentative newRep = new CompanyRepresentative(
            name, email, password, companyName, department, position
        );
        
        companyRepRepo.addRepresentative(newRep);
        saveData();
        System.out.println("Registration successful! Pending approval from Career Center Staff.");
        return true;
    }
    
    /**
     * Creates a new internship opportunity
     * @param rep The company representative creating the opportunity
     * @param title Internship title
     * @param description Description
     * @param level Level
     * @param preferredMajor Preferred major
     * @param openingDate Opening date
     * @param closingDate Closing date
     * @param maxSlots Maximum slots
     * @return true if created successfully
     */
    public boolean createInternshipOpportunity(CompanyRepresentative rep, String title,
                                              String description, InternshipOpportunity.Level level,
                                              Student.Major preferredMajor,
                                              LocalDate openingDate, LocalDate closingDate,
                                              int maxSlots) {
        int currentCount = getOpportunityCount(rep.getCompanyEmail());
        if (currentCount >= 5) {
            System.out.println("You have reached the maximum limit of 5 internship opportunities.");
            return false;
        }
        
        InternshipOpportunity opportunity = internshipController.createOpportunity(
            title, description, level, preferredMajor, openingDate, closingDate,
            rep.getCompanyName(), rep.getCompanyEmail(), maxSlots
        );
        
        if (opportunity != null) {
            rep.addCreatedOpportunity(opportunity);
            saveData();
            System.out.println("Internship opportunity created successfully! Pending approval.");
            return true;
        }
        
        return false;
    }
    
    /**
     * Views internship opportunities created by a representative
     * @param rep The company representative
     */
    public void viewMyOpportunities(CompanyRepresentative rep) {
        List<InternshipOpportunity> opportunities = 
            internshipController.getOpportunitiesByRepresentative(rep.getCompanyEmail());
        opportunities = internshipController.applyFilters(opportunities, rep.getFilterOptions());
        companyRepUI.displayOpportunities(opportunities);
    }
    
    /**
     * Views applications for a specific opportunity
     * @param opportunityId The opportunity ID
     */
    public void viewApplicationsForOpportunity(String opportunityId) {
        List<InternshipApplication> applications = 
            applicationController.getApplicationsByOpportunity(opportunityId);
        companyRepUI.displayApplications(applications);
    }
    
    /**
     * Approves an application
     * @param applicationId The application ID
     * @return true if approved successfully
     */
    public boolean approveApplication(String applicationId) {
        boolean result = applicationController.approveApplication(applicationId);
        if (result) {
            saveData();
            System.out.println("Application approved successfully!");
        } else {
            System.out.println("Failed to approve application. It may not be pending.");
        }
        return result;
    }
    
    /**
     * Rejects an application
     * @param applicationId The application ID
     * @return true if rejected successfully
     */
    public boolean rejectApplication(String applicationId) {
        boolean result = applicationController.rejectApplication(applicationId);
        if (result) {
            saveData();
            System.out.println("Application rejected.");
        } else {
            System.out.println("Failed to reject application. It may not be pending.");
        }
        return result;
    }
    
    /**
     * Toggles visibility of an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if toggled successfully
     */
    public boolean toggleOpportunityVisibility(String opportunityId) {
        boolean result = internshipController.toggleVisibility(opportunityId);
        if (result) {
            saveData();
            System.out.println("Visibility toggled successfully!");
        }
        return result;
    }
    
    /**
     * Updates an internship opportunity (only if pending)
     * @param opportunityId The opportunity ID
     * @param title New title
     * @param description New description
     * @param level New level
     * @param preferredMajor New preferred major
     * @param openingDate New opening date
     * @param closingDate New closing date
     * @param maxSlots New max slots
     * @return true if updated successfully
     */
    public boolean updateOpportunity(String opportunityId, String title, String description,
                                    InternshipOpportunity.Level level, Student.Major preferredMajor,
                                    LocalDate openingDate, LocalDate closingDate, int maxSlots) {
        boolean result = internshipController.updateOpportunity(
            opportunityId, title, description, level, preferredMajor,
            openingDate, closingDate, maxSlots
        );
        
        if (result) {
            saveData();
            System.out.println("Opportunity updated successfully!");
        } else {
            System.out.println("Cannot update. Opportunity may be already approved.");
        }
        return result;
    }

    /**
     * Deletes a pending internship opportunity created by the representative
     * @param rep The company representative
     * @param opportunityId The opportunity ID
     * @return true if deleted successfully
     */
    public boolean deleteOpportunity(CompanyRepresentative rep, String opportunityId) {
        InternshipOpportunity opportunity = internshipController.getOpportunity(opportunityId);
        
        if (opportunity == null) {
            System.out.println("Opportunity not found!");
            return false;
        }
        
        if (!opportunity.getRepresentativeId().equalsIgnoreCase(rep.getCompanyEmail())) {
            System.out.println("You can only delete opportunities that you created.");
            return false;
        }
        
        if (opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            System.out.println("Only pending opportunities can be deleted. Current status: " + opportunity.getStatus());
            return false;
        }
        
        List<InternshipApplication> applications = applicationController.getApplicationsByOpportunity(opportunityId);
        if (!applications.isEmpty()) {
            System.out.println("Cannot delete this opportunity because applications already exist.");
            return false;
        }
        
        boolean deleted = internshipController.deleteOpportunity(opportunityId);
        if (deleted) {
            rep.getCreatedOpportunities().removeIf(o -> o.getOpportunityId().equals(opportunityId));
            saveData();
            System.out.println("Opportunity deleted successfully!");
        } else {
            System.out.println("Failed to delete opportunity. Please try again.");
        }
        return deleted;
    }
    
    /**
     * Generates a report for the company
     * @param companyName The company name
     */
    public void generateCompanyReport(String companyName) {
        String report = reportController.generateCompanyReport(companyName);
        System.out.println(report);
    }
    
    /**
     * Changes representative password
     * @param rep The representative
     * @param newPassword The new password
     */
    public void changePassword(CompanyRepresentative rep, String newPassword) {
        rep.changePassword(newPassword);
        saveData();
    }
    
    /**
     * Saves all data
     */
    public void saveData() {
        companyRepRepo.saveFile();
        internshipController.saveData();
        applicationController.saveData();
    }
    
    /**
     * Gets the company representative repository
     * @return The repository
     */
    public CompanyRepRepo getCompanyRepRepo() {
        return companyRepRepo;
    }

    /**
     * Gets an internship opportunity by ID
     * @param opportunityId The opportunity ID
     * @return The opportunity, or null if not found
     */
    public InternshipOpportunity getOpportunity(String opportunityId) {
        return internshipController.getOpportunity(opportunityId);
    }

    /**
     * Gets the count of opportunities created by a representative
     * @param representativeEmail The representative's email
     * @return The count of opportunities
     */
    public int getOpportunityCount(String representativeEmail) {
        return (int) internshipController.getOpportunitiesByRepresentative(representativeEmail).stream()
                .filter(opp -> opp.getStatus() == InternshipOpportunity.Status.PENDING
                             || opp.getStatus() == InternshipOpportunity.Status.APPROVED)
                .count();
    }

    public void configureFilters(CompanyRepresentative rep) {
        FilterInputHelper.configureFilters(rep.getFilterOptions());
    }
}
