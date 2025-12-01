package CareerCenterStaff;

import CompanyRepresentative.*;
import Student.*;
import Internship.*;
import Application.*;
import Report.*;
import Utility.FilterInputHelper;
import java.util.List;

/**
 * Controller class for managing career center staff operations.
 * Handles administrative tasks including approvals and report generation.
 */
public class StaffController {
    
    private final StaffUI staffUI;
    private final StaffRepo staffRepo;
    private final InternshipController internshipController;
    private final ApplicationController applicationController;
    private final ReportController reportController;
    private final CompanyRepController companyRepController;
    private final StudentController studentController;
    
    /**
     * Constructor for StaffController
     * @param internshipController Controller for internship operations
     * @param applicationController Controller for application operations
     * @param reportController Controller for report operations
     * @param companyRepController Controller for company representative operations
     * @param studentController Controller for student operations
     */
    public StaffController(InternshipController internshipController,
                          ApplicationController applicationController,
                          ReportController reportController,
                          CompanyRepController companyRepController,
                          StudentController studentController) {
        this.internshipController = internshipController;
        this.applicationController = applicationController;
        this.reportController = reportController;
        this.companyRepController = companyRepController;
        this.studentController = studentController;
        this.staffRepo = new StaffRepo();
        this.staffUI = new StaffUI(this);
    }
    
    /**
     * Runs the staff portal
     */
    public void runPortal() {
        CareerCenterStaff currentStaff = staffUI.displayLogin(staffRepo);
        if (currentStaff != null) {
            staffUI.displayDashboard(currentStaff);
        }
    }
    
    /**
     * Approves a company representative account
     * @param email The representative's email
     * @return true if approved successfully
     */
    public boolean approveRepresentativeAccount(String email) {
        CompanyRepresentative rep = companyRepController.getCompanyRepRepo().getRepresentative(email);
        
        if (rep == null) {
            System.out.println("Representative not found!");
            return false;
        }
        
        if (rep.getApprovalStatus() != CompanyRepresentative.ApprovalStatus.PENDING) {
            System.out.println("Account is not pending approval!");
            return false;
        }
        
        rep.setApprovalStatus(CompanyRepresentative.ApprovalStatus.APPROVED);
        saveData();
        System.out.println("Company representative account approved successfully!");
        return true;
    }
    
    /**
     * Rejects a company representative account
     * @param email The representative's email
     * @return true if rejected successfully
     */
    public boolean rejectRepresentativeAccount(String email) {
        CompanyRepresentative rep = companyRepController.getCompanyRepRepo().getRepresentative(email);
        
        if (rep == null) {
            System.out.println("Representative not found!");
            return false;
        }
        
        if (rep.getApprovalStatus() != CompanyRepresentative.ApprovalStatus.PENDING) {
            System.out.println("Account is not pending approval!");
            return false;
        }
        
        rep.setApprovalStatus(CompanyRepresentative.ApprovalStatus.REJECTED);
        saveData();
        System.out.println("Company representative account rejected.");
        return true;
    }
    
    /**
     * Approves an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if approved successfully
     */
    public boolean approveInternshipOpportunity(String opportunityId) {
        boolean result = internshipController.approveOpportunity(opportunityId);
        if (result) {
            saveData();
            System.out.println("Internship opportunity approved successfully!");
        } else {
            System.out.println("Failed to approve. Opportunity may not be pending.");
        }
        return result;
    }
    
    /**
     * Rejects an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if rejected successfully
     */
    public boolean rejectInternshipOpportunity(String opportunityId) {
        boolean result = internshipController.rejectOpportunity(opportunityId);
        if (result) {
            saveData();
            System.out.println("Internship opportunity rejected.");
        } else {
            System.out.println("Failed to reject. Opportunity may not be pending.");
        }
        return result;
    }
    
    /**
     * Approves a withdrawal request
     * @param applicationId The application ID
     * @return true if approved successfully
     */
    public boolean approveWithdrawalRequest(String applicationId) {
        boolean result = applicationController.approveWithdrawal(applicationId);
        if (result) {
            saveData();
            System.out.println("Withdrawal request approved!");
        } else {
            System.out.println("Failed to approve withdrawal. It may not be pending.");
        }
        return result;
    }
    
    /**
     * Rejects a withdrawal request
     * @param applicationId The application ID
     * @return true if rejected successfully
     */
    public boolean rejectWithdrawalRequest(String applicationId) {
        boolean result = applicationController.rejectWithdrawal(applicationId);
        if (result) {
            saveData();
            System.out.println("Withdrawal request rejected.");
        } else {
            System.out.println("Failed to reject withdrawal. It may not be pending.");
        }
        return result;
    }
    
    /**
     * Views pending company representative accounts
     */
    public void viewPendingRepresentatives() {
        List<CompanyRepresentative> pendingReps = 
            companyRepController.getCompanyRepRepo().getPendingRepresentatives();
        staffUI.displayPendingRepresentatives(pendingReps);
    }
    
    /**
     * Views pending internship opportunities
     */
    public void viewPendingOpportunities() {
        List<InternshipOpportunity> pendingOpps = 
            internshipController.getPendingOpportunities();
        staffUI.displayPendingOpportunities(pendingOpps);
    }

    public void viewAllOpportunities(CareerCenterStaff staff) {
        List<InternshipOpportunity> allOpps = internshipController.getAllOpportunities();
        allOpps = internshipController.applyFilters(allOpps, staff.getFilterOptions());
        staffUI.displayOpportunitiesList("Filtered Internship Opportunities", allOpps);
    }
    
    /**
     * Views pending withdrawal requests
     */
    public void viewPendingWithdrawals() {
        List<InternshipApplication> pendingWithdrawals = 
            applicationController.getPendingWithdrawals();
        staffUI.displayPendingWithdrawals(pendingWithdrawals);
    }
    
    /**
     * Generates internship report with filters
     * @param status Status filter
     * @param level Level filter
     * @param major Major filter
     * @param companyName Company filter
     */
    public void generateInternshipReport(InternshipOpportunity.Status status,
                                        InternshipOpportunity.Level level,
                                        Student.Major major,
                                        String companyName) {
        String report = reportController.generateInternshipReport(status, level, major, companyName);
        System.out.println(report);
    }
    
    /**
     * Generates application statistics report
     */
    public void generateApplicationReport() {
        String report = reportController.generateApplicationReport();
        System.out.println(report);
    }
    
    /**
     * Changes staff password
     * @param staff The staff member
     * @param newPassword The new password
     */
    public void changePassword(CareerCenterStaff staff, String newPassword) {
        staff.changePassword(newPassword);
        saveData();
    }

    public void configureFilters(CareerCenterStaff staff) {
        FilterInputHelper.configureFilters(staff.getFilterOptions());
    }
    
    /**
     * Saves all data
     */
    public void saveData() {
        staffRepo.saveFile();
        companyRepController.saveData();
        studentController.saveData();
        internshipController.saveData();
        applicationController.saveData();
    }
    
    /**
     * Gets the staff repository
     * @return The staff repository
     */
    public StaffRepo getStaffRepo() {
        return staffRepo;
    }
}
