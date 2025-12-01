package Application;

import Internship.*;
import java.util.List;

/**
 * Controller class for managing internship application operations.
 * Handles business logic for creating, updating, and processing applications.
 */
public class ApplicationController {
    
    private final ApplicationRepo applicationRepo;
    private final InternshipController internshipController;
    
    /**
     * Constructor for ApplicationController
     * @param internshipController Controller for internship operations
     */
    public ApplicationController(InternshipController internshipController) {
        this.applicationRepo = new ApplicationRepo();
        this.internshipController = internshipController;
    }
    
    /**
     * Creates a new internship application
     * @param studentId The student ID
     * @param opportunityId The opportunity ID
     * @return The created application, or null if failed
     */
    public InternshipApplication createApplication(String studentId, String opportunityId) {
        // Check if student already applied for this opportunity
        List<InternshipApplication> existingApps = applicationRepo.getApplicationsByStudent(studentId);
        for (InternshipApplication app : existingApps) {
            if (app.getOpportunityId().equals(opportunityId) && 
                app.getStatus() != InternshipApplication.Status.WITHDRAWN) {
                System.out.println("You have already applied for this opportunity.");
                return null;
            }
        }
        
        String applicationId = applicationRepo.generateId();
        InternshipApplication application = new InternshipApplication(
            applicationId, studentId, opportunityId
        );
        
        applicationRepo.addApplication(application);
        saveData();
        return application;
    }
    
    /**
     * Approves an application (by company representative)
     * @param applicationId The application ID
     * @return true if approved, false otherwise
     */
    public boolean approveApplication(String applicationId) {
        InternshipApplication application = applicationRepo.getApplication(applicationId);
        
        if (application == null || application.getStatus() != InternshipApplication.Status.PENDING) {
            return false;
        }
        
        application.setStatus(InternshipApplication.Status.SUCCESSFUL);
        saveData();
        return true;
    }
    
    /**
     * Rejects an application (by company representative)
     * @param applicationId The application ID
     * @return true if rejected, false otherwise
     */
    public boolean rejectApplication(String applicationId) {
        InternshipApplication application = applicationRepo.getApplication(applicationId);
        
        if (application == null || application.getStatus() != InternshipApplication.Status.PENDING) {
            return false;
        }
        
        application.setStatus(InternshipApplication.Status.UNSUCCESSFUL);
        saveData();
        return true;
    }
    
    /**
     * Approves a withdrawal request (by career center staff)
     * @param applicationId The application ID
     * @return true if approved, false otherwise
     */
    public boolean approveWithdrawal(String applicationId) {
        InternshipApplication application = applicationRepo.getApplication(applicationId);
        
        if (application == null || 
            application.getStatus() != InternshipApplication.Status.WITHDRAWAL_PENDING) {
            return false;
        }
        
        // If withdrawal is after placement acceptance, decrement filled slots
        if (application.isPostPlacement()) {
            InternshipOpportunity opportunity = internshipController.getOpportunity(
                application.getOpportunityId()
            );
            if (opportunity != null) {
                opportunity.decrementFilledSlots();
            }
        }
        
        application.approveWithdrawal();
        saveData();
        internshipController.saveData();
        return true;
    }
    
    /**
     * Rejects a withdrawal request (by career center staff)
     * @param applicationId The application ID
     * @return true if rejected, false otherwise
     */
    public boolean rejectWithdrawal(String applicationId) {
        InternshipApplication application = applicationRepo.getApplication(applicationId);
        
        if (application == null || 
            application.getStatus() != InternshipApplication.Status.WITHDRAWAL_PENDING) {
            return false;
        }
        
        application.rejectWithdrawal();
        saveData();
        return true;
    }
    
    /**
     * Gets an application by ID
     * @param applicationId The application ID
     * @return The application, or null if not found
     */
    public InternshipApplication getApplication(String applicationId) {
        return applicationRepo.getApplication(applicationId);
    }
    
    /**
     * Gets all applications
     * @return List of all applications
     */
    public List<InternshipApplication> getAllApplications() {
        return applicationRepo.getAllApplications().values().stream()
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Gets applications by student
     * @param studentId The student ID
     * @return List of applications
     */
    public List<InternshipApplication> getApplicationsByStudent(String studentId) {
        return applicationRepo.getApplicationsByStudent(studentId);
    }
    
    /**
     * Gets applications by opportunity
     * @param opportunityId The opportunity ID
     * @return List of applications
     */
    public List<InternshipApplication> getApplicationsByOpportunity(String opportunityId) {
        return applicationRepo.getApplicationsByOpportunity(opportunityId);
    }
    
    /**
     * Gets applications pending withdrawal approval
     * @return List of pending withdrawal applications
     */
    public List<InternshipApplication> getPendingWithdrawals() {
        return applicationRepo.getPendingWithdrawals();
    }
    
    /**
     * Gets applications by status
     * @param status The application status
     * @return List of applications
     */
    public List<InternshipApplication> getApplicationsByStatus(InternshipApplication.Status status) {
        return applicationRepo.getApplicationsByStatus(status);
    }
    
    /**
     * Saves data to file
     */
    public void saveData() {
        applicationRepo.saveFile();
    }
    
    /**
     * Gets the application repository
     * @return The application repository
     */
    public ApplicationRepo getApplicationRepo() {
        return applicationRepo;
    }
}
