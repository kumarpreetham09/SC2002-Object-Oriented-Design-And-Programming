package CompanyRepresentative;

import Users.User;
import Internship.InternshipFilterOptions;
import Internship.InternshipOpportunity;
import java.util.*;

/**
 * Represents a company representative in the Internship Placement Management System.
 * Company representatives can create and manage internship opportunities.
 */
public class CompanyRepresentative extends User {
    
    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED
    }
    
    private String companyName;
    private String department;
    private String position;
    private String companyEmail;
    private ApprovalStatus approvalStatus;
    private ArrayList<InternshipOpportunity> createdOpportunities;
    private InternshipFilterOptions filterOptions = new InternshipFilterOptions();
    
    /**
     * Constructor for CompanyRepresentative
     * @param name Representative's name
     * @param companyEmail Company email (used as userId)
     * @param password Password
     * @param companyName Company name
     * @param department Department in the company
     * @param position Position/title in the company
     */
    public CompanyRepresentative(String name, String companyEmail, String password, 
                                 String companyName, String department, String position) {
        super(name, companyEmail, password);
        this.companyName = companyName;
        this.department = department;
        this.position = position;
        this.companyEmail = companyEmail;
        this.approvalStatus = ApprovalStatus.PENDING;
        this.createdOpportunities = new ArrayList<>();
    }
    
    /**
     * Checks if the representative can create more opportunities
     * @return true if under limit (5), false otherwise
     */
    public boolean canCreateMoreOpportunities() {
        return createdOpportunities.size() < 5;
    }
    
    /**
     * Adds a new internship opportunity created by this representative
     * @param opportunity The opportunity to add
     * @return true if added successfully, false if limit reached
     */
    public boolean addCreatedOpportunity(InternshipOpportunity opportunity) {
        if (canCreateMoreOpportunities()) {
            createdOpportunities.add(opportunity);
            return true;
        }
        return false;
    }
    
    /**
     * Checks if the representative is approved to use the system
     * @return true if approved, false otherwise
     */
    public boolean isApproved() {
        return approvalStatus == ApprovalStatus.APPROVED;
    }
    
    // Getters and Setters
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public String getCompanyEmail() {
        return companyEmail;
    }
    
    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(ApprovalStatus status) {
        this.approvalStatus = status;
    }
    
    public ArrayList<InternshipOpportunity> getCreatedOpportunities() {
        return createdOpportunities;
    }
    
    public InternshipFilterOptions getFilterOptions() {
        if (filterOptions == null) {
            filterOptions = new InternshipFilterOptions();
        }
        return filterOptions;
    }
    
    public void setFilterOptions(InternshipFilterOptions filterOptions) {
        this.filterOptions = filterOptions;
    }
    
    @Override
    public String toString() {
        return "CompanyRepresentative{" + super.toString() + 
               ", company=" + companyName + 
               ", department=" + department +
               ", position=" + position + 
               ", status=" + approvalStatus + "}";
    }
}
