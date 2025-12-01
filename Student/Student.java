package Student;

import Users.User;
import Application.InternshipApplication;
import Internship.InternshipFilterOptions;
import java.util.*;

/**
 * Represents a student user in the Internship Placement Management System.
 * Students can view and apply for internship opportunities based on their profile.
 */
public class Student extends User {
    
    public enum Major {
        CSC, EEE, MAE, CEE, MSE, DSAI, CBE, ENE, IE, 
        MATH, PHYS, CHEM, BIO, BUS, ACC, OTHER
    }
    
    private int yearOfStudy;
    private Major major;
    private ArrayList<InternshipApplication> applications;
    private InternshipApplication acceptedPlacement;
    private InternshipFilterOptions filterOptions = new InternshipFilterOptions();
    
    /**
     * Constructor for Student
     * @param name Student's name
     * @param userId Student's ID (format: U1234567A)
     * @param password Student's password
     * @param yearOfStudy Year of study (1-4)
     * @param major Student's major
     */
    public Student(String name, String userId, String password, int yearOfStudy, Major major) {
        super(name, userId, password);
        this.yearOfStudy = yearOfStudy;
        this.major = major;
        this.applications = new ArrayList<>();
        this.acceptedPlacement = null;
    }
    
    /**
     * Checks if student can apply for an internship based on level and year
     * @param level The internship level (Basic, Intermediate, Advanced)
     * @return true if eligible, false otherwise
     */
    public boolean canApplyForLevel(String level) {
        if (yearOfStudy <= 2) {
            return level.equalsIgnoreCase("Basic");
        } else {
            return true; // Year 3+ can apply for any level
        }
    }
    
    /**
     * Checks if student has reached maximum application limit
     * Only counts active applications (PENDING, SUCCESSFUL, ACCEPTED, WITHDRAWAL_PENDING)
     * UNSUCCESSFUL and WITHDRAWN applications do not count toward the limit
     * @return true if can apply more, false if limit reached
     */
    public boolean canApplyMore() {
        // Count only active applications (exclude UNSUCCESSFUL and WITHDRAWN)
        long activeCount = applications.stream()
            .filter(app -> {
                InternshipApplication.Status status = app.getStatus();
                return status == InternshipApplication.Status.PENDING ||
                       status == InternshipApplication.Status.SUCCESSFUL ||
                       status == InternshipApplication.Status.ACCEPTED ||
                       status == InternshipApplication.Status.WITHDRAWAL_PENDING;
            })
            .count();
        
        // Check if there's an active accepted placement (not WITHDRAWN)
        boolean hasActivePlacement = acceptedPlacement != null && 
            acceptedPlacement.getStatus() != InternshipApplication.Status.WITHDRAWN;
        
        return activeCount < 3 && !hasActivePlacement;
    }
    
    /**
     * Adds a new internship application
     * @param application The application to add
     */
    public void addApplication(InternshipApplication application) {
        if (canApplyMore()) {
            applications.add(application);
        }
    }
    
    /**
     * Accepts an internship placement and withdraws other applications
     * @param application The application to accept
     */
    public void acceptPlacement(InternshipApplication application) {
        this.acceptedPlacement = application;
        // Mark all other applications as withdrawn
        for (InternshipApplication app : applications) {
            if (!app.equals(application)) {
                app.setStatus(InternshipApplication.Status.WITHDRAWN);
            }
        }
    }
    
    // Getters and Setters
    public int getYearOfStudy() {
        return yearOfStudy;
    }
    
    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }
    
    public Major getMajor() {
        return major;
    }
    
    public void setMajor(Major major) {
        this.major = major;
    }
    
    public ArrayList<InternshipApplication> getApplications() {
        return applications;
    }
    
    public InternshipApplication getAcceptedPlacement() {
        return acceptedPlacement;
    }
    
    public boolean hasAcceptedPlacement() {
        return acceptedPlacement != null;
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
        return "Student{" + super.toString() + 
               ", year=" + yearOfStudy + 
               ", major=" + major + "}";
    }
}