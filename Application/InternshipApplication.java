package Application;

import java.time.LocalDate;

/**
 * Represents an internship application submitted by a student.
 * Tracks the application status and associated details.
 */
public class InternshipApplication {
    
    public enum Status {
        PENDING,            // Application submitted, awaiting review
        SUCCESSFUL,         // Application approved by company
        UNSUCCESSFUL,       // Application rejected by company  
        ACCEPTED,          // Student accepted the placement offer
        WITHDRAWN,         // Application withdrawn
        WITHDRAWAL_PENDING // Withdrawal requested, awaiting approval
    }
    
    private String applicationId;
    private String studentId;
    private String opportunityId;
    private LocalDate applicationDate;
    private Status status;
    private String withdrawalReason;
    private boolean isPostPlacement; // Track if withdrawal is after placement confirmation
    
    /**
     * Constructor for InternshipApplication
     * @param applicationId Unique identifier for the application
     * @param studentId ID of the student applying
     * @param opportunityId ID of the internship opportunity
     */
    public InternshipApplication(String applicationId, String studentId, String opportunityId) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.opportunityId = opportunityId;
        this.applicationDate = LocalDate.now();
        this.status = Status.PENDING;
        this.withdrawalReason = null;
        this.isPostPlacement = false;
    }
    
    /**
     * Requests withdrawal of the application
     * @param reason Reason for withdrawal
     * @param isAfterPlacement Whether withdrawal is after accepting placement
     */
    public void requestWithdrawal(String reason, boolean isAfterPlacement) {
        this.withdrawalReason = reason;
        this.isPostPlacement = isAfterPlacement;
        this.status = Status.WITHDRAWAL_PENDING;
    }
    
    /**
     * Approves the withdrawal request
     */
    public void approveWithdrawal() {
        if (status == Status.WITHDRAWAL_PENDING) {
            this.status = Status.WITHDRAWN;
        }
    }
    
    /**
     * Rejects the withdrawal request
     */
    public void rejectWithdrawal() {
        if (status == Status.WITHDRAWAL_PENDING) {
            // Restore previous status
            if (isPostPlacement) {
                this.status = Status.ACCEPTED;
            } else {
                this.status = Status.SUCCESSFUL;
            }
            this.withdrawalReason = null;
        }
    }
    
    /**
     * Accepts the placement offer
     */
    public void acceptPlacement() {
        if (status == Status.SUCCESSFUL) {
            this.status = Status.ACCEPTED;
        }
    }
    
    // Getters and Setters
    public String getApplicationId() {
        return applicationId;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public String getOpportunityId() {
        return opportunityId;
    }
    
    public LocalDate getApplicationDate() {
        return applicationDate;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public String getWithdrawalReason() {
        return withdrawalReason;
    }
    
    public void setWithdrawalReason(String withdrawalReason) {
        this.withdrawalReason = withdrawalReason;
    }
    
    public boolean isPostPlacement() {
        return isPostPlacement;
    }
    
    public void setPostPlacement(boolean isPostPlacement) {
        this.isPostPlacement = isPostPlacement;
    }
    
    @Override
    public String toString() {
        return String.format("Application{id='%s', student='%s', opportunity='%s', " +
                           "status=%s, date=%s}",
                           applicationId, studentId, opportunityId, status, applicationDate);
    }
}
