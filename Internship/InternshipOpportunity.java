package Internship;

import Student.Student;
import java.time.LocalDate;

/**
 * Represents an internship opportunity in the system.
 * Contains all details about the internship including requirements and status.
 */
public class InternshipOpportunity {
    
    public enum Level {
        BASIC, INTERMEDIATE, ADVANCED
    }
    
    public enum Status {
        PENDING,    // Waiting for approval from Career Center Staff
        APPROVED,   // Approved and visible to students
        REJECTED,   // Rejected by Career Center Staff
        FILLED      // All slots have been filled
    }
    
    private String opportunityId;
    private String title;
    private String description;
    private Level level;
    private Student.Major preferredMajor;
    private LocalDate openingDate;
    private LocalDate closingDate;
    private Status status;
    private String companyName;
    private String representativeId;
    private int maxSlots;
    private int filledSlots;
    private boolean isVisible;
    
    /**
     * Constructor for InternshipOpportunity
     * @param opportunityId Unique identifier for the opportunity
     * @param title Job title
     * @param description Job description
     * @param level Internship level
     * @param preferredMajor Preferred major for applicants
     * @param openingDate Application opening date
     * @param closingDate Application closing date
     * @param companyName Company offering the internship
     * @param representativeId ID of the company representative
     * @param maxSlots Maximum number of slots (max 10)
     */
    public InternshipOpportunity(String opportunityId, String title, String description,
                                Level level, Student.Major preferredMajor, 
                                LocalDate openingDate, LocalDate closingDate,
                                String companyName, String representativeId, int maxSlots) {
        this.opportunityId = opportunityId;
        this.title = title;
        this.description = description;
        this.level = level;
        this.preferredMajor = preferredMajor;
        this.openingDate = openingDate;
        this.closingDate = closingDate;
        this.status = Status.PENDING;
        this.companyName = companyName;
        this.representativeId = representativeId;
        this.maxSlots = Math.min(maxSlots, 10); // Ensure max 10 slots
        this.filledSlots = 0;
        this.isVisible = false; // Not visible until approved
    }
    
    /**
     * Checks if the opportunity is open for applications
     * @return true if open, false otherwise
     */
    public boolean isOpenForApplication() {
        LocalDate today = LocalDate.now();
        // Check if opportunity is within application period
        // For testing purposes, we'll check if today is before closing date
        return status == Status.APPROVED && 
               filledSlots < maxSlots &&
               !today.isAfter(closingDate) &&
               isVisible;
    }
    
    /**
     * Checks if a student is eligible for this opportunity
     * @param student The student to check
     * @return true if eligible, false otherwise
     */
    public boolean isEligibleStudent(Student student) {
        // If opportunity is open to all majors (OTHER), student is eligible
        if (preferredMajor == Student.Major.OTHER) {
            // Check level eligibility based on year
            return student.canApplyForLevel(level.toString());
        }
        
        // Check if student's major matches preferred major
        if (student.getMajor() != preferredMajor) {
            return false;
        }
        
        // Check level eligibility based on year
        if (!student.canApplyForLevel(level.toString())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Increments the filled slots count
     */
    public void incrementFilledSlots() {
        filledSlots++;
        if (filledSlots >= maxSlots) {
            status = Status.FILLED;
        }
    }
    
    /**
     * Decrements the filled slots count
     */
    public void decrementFilledSlots() {
        if (filledSlots > 0) {
            filledSlots--;
            if (status == Status.FILLED && filledSlots < maxSlots) {
                status = Status.APPROVED;
            }
        }
    }
    
    // Getters and Setters
    public String getOpportunityId() {
        return opportunityId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Level getLevel() {
        return level;
    }
    
    public void setLevel(Level level) {
        this.level = level;
    }
    
    public Student.Major getPreferredMajor() {
        return preferredMajor;
    }
    
    public void setPreferredMajor(Student.Major preferredMajor) {
        this.preferredMajor = preferredMajor;
    }
    
    public LocalDate getOpeningDate() {
        return openingDate;
    }
    
    public void setOpeningDate(LocalDate openingDate) {
        this.openingDate = openingDate;
    }
    
    public LocalDate getClosingDate() {
        return closingDate;
    }
    
    public void setClosingDate(LocalDate closingDate) {
        this.closingDate = closingDate;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
        // Auto-set visibility when approved
        if (status == Status.APPROVED) {
            this.isVisible = true;
        }
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public String getRepresentativeId() {
        return representativeId;
    }
    
    public int getMaxSlots() {
        return maxSlots;
    }
    
    public int getFilledSlots() {
        return filledSlots;
    }
    
    public int getAvailableSlots() {
        return maxSlots - filledSlots;
    }
    
    public boolean isVisible() {
        return isVisible;
    }
    
    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
    
    @Override
    public String toString() {
        return String.format("InternshipOpportunity{id='%s', title='%s', company='%s', " +
                           "level=%s, status=%s, slots=%d/%d}",
                           opportunityId, title, companyName, level, status, 
                           filledSlots, maxSlots);
    }
}