package Report;

import Internship.*;
import Application.*;
import Student.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller class for generating various reports in the system.
 * Provides report generation functionality for different user types.
 */
public class ReportController {
    
    private final InternshipController internshipController;
    private final ApplicationController applicationController;
    
    /**
     * Constructor for ReportController
     * @param internshipController Controller for internship operations
     * @param applicationController Controller for application operations
     */
    public ReportController(InternshipController internshipController,
                          ApplicationController applicationController) {
        this.internshipController = internshipController;
        this.applicationController = applicationController;
    }
    
    /**
     * Generates a comprehensive internship report with filters
     * @param status Filter by status
     * @param level Filter by level
     * @param major Filter by preferred major
     * @param companyName Filter by company
     * @return The generated report as a string
     */
    public String generateInternshipReport(InternshipOpportunity.Status status,
                                          InternshipOpportunity.Level level,
                                          Student.Major major,
                                          String companyName) {
        List<InternshipOpportunity> opportunities = internshipController.getAllOpportunities();
        
        // Apply filters
        if (status != null) {
            opportunities = opportunities.stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
        }
        
        if (level != null) {
            opportunities = opportunities.stream()
                .filter(o -> o.getLevel() == level)
                .collect(Collectors.toList());
        }
        
        if (major != null) {
            opportunities = opportunities.stream()
                .filter(o -> o.getPreferredMajor() == major)
                .collect(Collectors.toList());
        }
        
        if (companyName != null && !companyName.isEmpty()) {
            opportunities = opportunities.stream()
                .filter(o -> o.getCompanyName().equalsIgnoreCase(companyName))
                .collect(Collectors.toList());
        }
        
        // Build report
        StringBuilder report = new StringBuilder();
        report.append("\n=== INTERNSHIP OPPORTUNITIES REPORT ===\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("Total Opportunities: ").append(opportunities.size()).append("\n");
        
        // Group by status
        Map<InternshipOpportunity.Status, Long> statusCount = opportunities.stream()
            .collect(Collectors.groupingBy(InternshipOpportunity::getStatus, Collectors.counting()));
        
        report.append("\nBy Status:\n");
        statusCount.forEach((s, count) -> 
            report.append("  ").append(s).append(": ").append(count).append("\n"));
        
        // Group by level
        Map<InternshipOpportunity.Level, Long> levelCount = opportunities.stream()
            .collect(Collectors.groupingBy(InternshipOpportunity::getLevel, Collectors.counting()));
        
        report.append("\nBy Level:\n");
        levelCount.forEach((l, count) -> 
            report.append("  ").append(l).append(": ").append(count).append("\n"));
        
        // Group by company
        Map<String, Long> companyCount = opportunities.stream()
            .collect(Collectors.groupingBy(InternshipOpportunity::getCompanyName, Collectors.counting()));
        
        report.append("\nBy Company:\n");
        companyCount.forEach((c, count) -> 
            report.append("  ").append(c).append(": ").append(count).append("\n"));
        
        // Detailed list
        report.append("\nDetailed List:\n");
        report.append("-".repeat(60)).append("\n");
        
        for (InternshipOpportunity opp : opportunities) {
            report.append("ID: ").append(opp.getOpportunityId()).append("\n");
            report.append("Title: ").append(opp.getTitle()).append("\n");
            report.append("Company: ").append(opp.getCompanyName()).append("\n");
            report.append("Level: ").append(opp.getLevel()).append("\n");
            report.append("Status: ").append(opp.getStatus()).append("\n");
            report.append("Slots: ").append(opp.getFilledSlots())
                  .append("/").append(opp.getMaxSlots()).append("\n");
            report.append("-".repeat(60)).append("\n");
        }
        
        return report.toString();
    }
    
    /**
     * Generates an application statistics report
     * @return The report as a string
     */
    public String generateApplicationReport() {
        List<InternshipApplication> applications = applicationController.getAllApplications();
        
        StringBuilder report = new StringBuilder();
        report.append("\n=== APPLICATION STATISTICS REPORT ===\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("Total Applications: ").append(applications.size()).append("\n");
        
        // Group by status
        Map<InternshipApplication.Status, Long> statusCount = applications.stream()
            .collect(Collectors.groupingBy(InternshipApplication::getStatus, Collectors.counting()));
        
        report.append("\nBy Status:\n");
        statusCount.forEach((status, count) -> 
            report.append("  ").append(status).append(": ").append(count).append("\n"));
        
        // Calculate acceptance rate
        long successful = statusCount.getOrDefault(InternshipApplication.Status.SUCCESSFUL, 0L);
        long accepted = statusCount.getOrDefault(InternshipApplication.Status.ACCEPTED, 0L);
        long total = applications.size();
        
        if (total > 0) {
            double successRate = ((successful + accepted) * 100.0) / total;
            report.append("\nSuccess Rate: ").append(String.format("%.2f%%", successRate)).append("\n");
        }
        
        // Pending withdrawals
        List<InternshipApplication> pendingWithdrawals = applicationController.getPendingWithdrawals();
        report.append("\nPending Withdrawals: ").append(pendingWithdrawals.size()).append("\n");
        
        if (!pendingWithdrawals.isEmpty()) {
            report.append("Withdrawal Requests:\n");
            for (InternshipApplication app : pendingWithdrawals) {
                report.append("  - Application ID: ").append(app.getApplicationId())
                      .append(" (Student: ").append(app.getStudentId()).append(")\n");
            }
        }
        
        return report.toString();
    }
    
    /**
     * Generates a company-specific report
     * @param companyName The company name
     * @return The report as a string
     */
    public String generateCompanyReport(String companyName) {
        List<InternshipOpportunity> opportunities = 
            internshipController.getOpportunitiesByCompany(companyName);
        
        StringBuilder report = new StringBuilder();
        report.append("\n=== COMPANY REPORT: ").append(companyName).append(" ===\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("Total Opportunities: ").append(opportunities.size()).append("\n");
        
        int totalSlots = 0;
        int filledSlots = 0;
        int totalApplications = 0;
        
        for (InternshipOpportunity opp : opportunities) {
            totalSlots += opp.getMaxSlots();
            filledSlots += opp.getFilledSlots();
            
            List<InternshipApplication> apps = 
                applicationController.getApplicationsByOpportunity(opp.getOpportunityId());
            totalApplications += apps.size();
            
            report.append("\n").append("-".repeat(40)).append("\n");
            report.append("Opportunity: ").append(opp.getTitle()).append("\n");
            report.append("ID: ").append(opp.getOpportunityId()).append("\n");
            report.append("Status: ").append(opp.getStatus()).append("\n");
            report.append("Slots: ").append(opp.getFilledSlots())
                  .append("/").append(opp.getMaxSlots()).append("\n");
            report.append("Applications: ").append(apps.size()).append("\n");
        }
        
        report.append("\n").append("=".repeat(40)).append("\n");
        report.append("Summary:\n");
        report.append("Total Slots Offered: ").append(totalSlots).append("\n");
        report.append("Slots Filled: ").append(filledSlots).append("\n");
        report.append("Total Applications Received: ").append(totalApplications).append("\n");
        
        if (totalSlots > 0) {
            double fillRate = (filledSlots * 100.0) / totalSlots;
            report.append("Fill Rate: ").append(String.format("%.2f%%", fillRate)).append("\n");
        }
        
        return report.toString();
    }
}
