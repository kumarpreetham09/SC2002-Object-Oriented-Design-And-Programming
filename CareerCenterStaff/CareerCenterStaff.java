package CareerCenterStaff;

import Internship.InternshipFilterOptions;
import Users.User;

/**
 * Represents a career center staff member in the Internship Placement Management System.
 * Staff members can approve/reject company representatives, internship opportunities,
 * and student withdrawal requests.
 */
public class CareerCenterStaff extends User {
    
    private String staffDepartment;
    private String staffId;
    private InternshipFilterOptions filterOptions = new InternshipFilterOptions();
    
    /**
     * Constructor for CareerCenterStaff
     * @param name Staff member's name
     * @param ntuAccount NTU account (used as userId)
     * @param password Password
     * @param staffDepartment Department the staff belongs to
     */
    public CareerCenterStaff(String name, String ntuAccount, String password, String staffDepartment) {
        super(name, ntuAccount, password);
        this.staffDepartment = staffDepartment;
        this.staffId = generateStaffId(ntuAccount);
    }
    
    /**
     * Generates a staff ID from NTU account
     * @param ntuAccount The NTU account
     * @return Generated staff ID
     */
    private String generateStaffId(String ntuAccount) {
        return "STAFF-" + ntuAccount.toUpperCase();
    }
    
    // Getters and Setters
    public String getStaffDepartment() {
        return staffDepartment;
    }
    
    public void setStaffDepartment(String staffDepartment) {
        this.staffDepartment = staffDepartment;
    }
    
    public String getStaffId() {
        return staffId;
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
        return "CareerCenterStaff{" + super.toString() + 
               ", department=" + staffDepartment + 
               ", staffId=" + staffId + "}";
    }
}
