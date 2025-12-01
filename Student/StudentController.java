package Student;

import Internship.*;
import Application.*;
import Report.*;
import Utility.FilterInputHelper;
import java.util.List;

/**
 * Controller class for managing student-related operations.
 * Acts as a mediator between the UI and various repositories.
 */
public class StudentController {
    
    private final StudentUI studentUI;
    private final StudentRepo studentRepo;
    private final InternshipController internshipController;
    private final ApplicationController applicationController;
    private final ReportController reportController;
    
    /**
     * Constructor for StudentController
     * @param internshipController Controller for internship operations
     * @param applicationController Controller for application operations  
     * @param reportController Controller for report operations
     */
    public StudentController(InternshipController internshipController,
                            ApplicationController applicationController,
                            ReportController reportController) {
        this.internshipController = internshipController;
        this.applicationController = applicationController;
        this.reportController = reportController;
        this.studentRepo = new StudentRepo(applicationController.getApplicationRepo());
        this.studentUI = new StudentUI(this);
    }
    
    /**
     * Runs the student portal
     */
    public void runPortal() {
        Student currentStudent = studentUI.displayLogin(studentRepo);
        if (currentStudent != null) {
            studentUI.displayDashboard(currentStudent);
        }
    }
    
    /**
     * Displays available internship opportunities for a student
     * @param student The student viewing opportunities
     */
    public void viewInternshipOpportunities(Student student) {
        List<InternshipOpportunity> opportunities = 
            internshipController.getVisibleOpportunities(student);
        opportunities = internshipController.applyFilters(opportunities, student.getFilterOptions());
        
        System.out.println("\n[Debug] Total opportunities in system: " + 
            internshipController.getAllOpportunities().size());
        System.out.println("[Debug] Opportunities visible to you: " + opportunities.size());
        
        studentUI.displayOpportunities(opportunities, student);
    }
    
    /**
     * Handles internship application process
     * @param student The student applying
     * @param opportunityId The opportunity ID to apply for
     * @return true if application successful, false otherwise
     */
    public boolean applyForInternship(Student student, String opportunityId) {
        applicationController.getApplicationRepo().loadFile();
        
        List<InternshipApplication> allApplications = applicationController.getApplicationsByStudent(student.getUserId());
        long activeCount = allApplications.stream()
            .filter(app -> {
                InternshipApplication.Status status = app.getStatus();
                return status == InternshipApplication.Status.PENDING ||
                       status == InternshipApplication.Status.SUCCESSFUL ||
                       status == InternshipApplication.Status.ACCEPTED ||
                       status == InternshipApplication.Status.WITHDRAWAL_PENDING;
            })
            .count();
        
        boolean hasActivePlacement = student.getAcceptedPlacement() != null && 
            student.getAcceptedPlacement().getStatus() != InternshipApplication.Status.WITHDRAWN;
        
        if (activeCount >= 3 || hasActivePlacement) {
            System.out.println("You have reached the maximum number of applications (3) or have already accepted a placement.");
            return false;
        }
        
        InternshipOpportunity opportunity = internshipController.getOpportunity(opportunityId);
        if (opportunity == null) {
            System.out.println("Internship opportunity not found.");
            return false;
        }
        
        if (!opportunity.isEligibleStudent(student)) {
            System.out.println("You are not eligible for this internship based on your profile.");
            return false;
        }
        
        if (!opportunity.isOpenForApplication()) {
            System.out.println("This internship is not open for applications.");
            return false;
        }
        
        InternshipApplication application = applicationController.createApplication(
            student.getUserId(), opportunityId);
        
        if (application != null) {
            student.addApplication(application);
            saveData();
            System.out.println("Application submitted successfully!");
            return true;
        }
        
        return false;
    }
    
    /**
     * Views student's applications
     * @param student The student
     */
    public void viewApplications(Student student) {
        applicationController.getApplicationRepo().loadFile();
        List<InternshipApplication> applications = applicationController.getApplicationsByStudent(student.getUserId());
        studentUI.displayApplications(applications, internshipController);
    }

    public void configureFilters(Student student) {
        FilterInputHelper.configureFilters(student.getFilterOptions());
    }
    
    /**
     * Accepts a placement offer
     * @param student The student
     * @param applicationId The application ID
     * @return true if successful, false otherwise
     */
    public boolean acceptPlacement(Student student, String applicationId) {
        applicationController.getApplicationRepo().loadFile();
        
        InternshipApplication application = applicationController.getApplication(applicationId);
        
        if (application == null) {
            System.out.println("Application not found.");
            return false;
        }
        
        if (application.getStatus() != InternshipApplication.Status.SUCCESSFUL) {
            System.out.println("This application has not been approved yet.");
            return false;
        }
        
        List<InternshipApplication> allApplications = applicationController.getApplicationsByStudent(student.getUserId());
        for (InternshipApplication app : allApplications) {
            if (app.getStatus() == InternshipApplication.Status.ACCEPTED) {
                System.out.println("You have already accepted a placement offer. You cannot accept another placement.");
                return false;
            }
        }
        
        application.acceptPlacement();
        student.acceptPlacement(application);
        
        InternshipOpportunity opportunity = internshipController.getOpportunity(
            application.getOpportunityId());
        if (opportunity != null) {
            opportunity.incrementFilledSlots();
        }
        
        for (InternshipApplication app : allApplications) {
            if (!app.equals(application)) {
                InternshipApplication.Status status = app.getStatus();
                if (status == InternshipApplication.Status.PENDING ||
                    status == InternshipApplication.Status.SUCCESSFUL ||
                    status == InternshipApplication.Status.WITHDRAWAL_PENDING) {
                    app.setStatus(InternshipApplication.Status.WITHDRAWN);
                }
            }
        }
        
        saveData();
        System.out.println("Placement accepted successfully! All other applications have been withdrawn.");
        return true;
    }
    
    /**
     * Requests withdrawal of an application
     * @param student The student
     * @param applicationId The application ID
     * @param reason The withdrawal reason
     * @return true if successful, false otherwise
     */
    public boolean requestWithdrawal(Student student, String applicationId, String reason) {
        InternshipApplication application = applicationController.getApplication(applicationId);
        
        if (application == null) {
            System.out.println("Application not found.");
            return false;
        }
        
        if (application.getStatus() == InternshipApplication.Status.ACCEPTED) {
            System.out.println("You cannot withdraw an application you have already accepted.");
            return false;
        }
        
        if (application.getStatus() != InternshipApplication.Status.PENDING && 
            application.getStatus() != InternshipApplication.Status.SUCCESSFUL) {
            System.out.println("You can only withdraw applications that are PENDING or SUCCESSFUL.");
            return false;
        }
        
        boolean isPostPlacement = false;
        application.requestWithdrawal(reason, isPostPlacement);
        
        saveData();
        System.out.println("Withdrawal request submitted. Pending approval from Career Center Staff.");
        return true;
    }
    
    /**
     * Changes student password
     * @param student The student
     * @param newPassword The new password
     */
    public void changePassword(Student student, String newPassword) {
        student.changePassword(newPassword);
        saveData();
    }
    
    /**
     * Saves all data
     */
    public void saveData() {
        studentRepo.saveFile();
        applicationController.saveData();
        internshipController.saveData();
    }
    
    /**
     * Gets the student repository
     * @return The student repository
     */
    public StudentRepo getStudentRepo() {
        return studentRepo;
    }
}