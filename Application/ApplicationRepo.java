package Application;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Repository class for managing internship application data persistence.
 * Handles loading and saving application data to/from CSV files.
 */
public class ApplicationRepo {
    
    private static final String APPLICATION_FILE_PATH = "data/ApplicationList.csv";
    private HashMap<String, InternshipApplication> applications;
    private int nextId = 1;
    
    /**
     * Constructor for ApplicationRepo
     */
    public ApplicationRepo() {
        this.applications = new HashMap<>();
        loadFile();
    }
    
    /**
     * Loads application data from CSV file
     */
    public void loadFile() {
        // Clear existing data to ensure fresh load from CSV
        this.applications.clear();
        this.nextId = 1;
        
        File applicationFile = new File(APPLICATION_FILE_PATH);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (BufferedReader br = new BufferedReader(new FileReader(applicationFile))) {
            // Skip header
            br.readLine();
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                
                if (values.length >= 5) {
                    String applicationId = values[0].trim();
                    String studentId = values[1].trim();
                    String opportunityId = values[2].trim();
                    LocalDate applicationDate = LocalDate.parse(values[3].trim(), formatter);
                    InternshipApplication.Status status = InternshipApplication.Status.valueOf(values[4].trim().toUpperCase());
                    
                    InternshipApplication application = new InternshipApplication(
                        applicationId, studentId, opportunityId
                    );
                    
                    application.setStatus(status);
                    
                    // Load withdrawal details if present
                    if (values.length > 5 && !values[5].trim().isEmpty()) {
                        String withdrawalReason = values[5].trim();
                        boolean isPostPlacement = values.length > 6 ? 
                            Boolean.parseBoolean(values[6].trim()) : false;
                        if (!withdrawalReason.equals("null")) {
                            // Only call requestWithdrawal() if status is WITHDRAWAL_PENDING
                            // For WITHDRAWN status, set fields directly to preserve the status
                            if (status == InternshipApplication.Status.WITHDRAWAL_PENDING) {
                                application.requestWithdrawal(withdrawalReason, isPostPlacement);
                            } else if (status == InternshipApplication.Status.WITHDRAWN) {
                                // Set withdrawal details directly without changing status
                                application.setWithdrawalReason(withdrawalReason);
                                application.setPostPlacement(isPostPlacement);
                            }
                        }
                    }
                    
                    applications.put(applicationId, application);
                    
                    // Update nextId
                    int id = Integer.parseInt(applicationId.replace("APP-", ""));
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Application file not found. Will create when saving.");
        } catch (IOException e) {
            System.err.println("Error reading application file: " + e.getMessage());
        }
    }
    
    /**
     * Saves application data to CSV file
     */
    public void saveFile() {
        File file = new File(APPLICATION_FILE_PATH);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // Ensure directory exists
        file.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // Write header
            bw.write("ApplicationID,StudentID,OpportunityID,ApplicationDate,Status,WithdrawalReason,IsPostPlacement");
            bw.newLine();
            
            // Write each application's data
            for (InternshipApplication app : applications.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(app.getApplicationId()).append(",");
                sb.append(app.getStudentId()).append(",");
                sb.append(app.getOpportunityId()).append(",");
                sb.append(app.getApplicationDate().format(formatter)).append(",");
                sb.append(app.getStatus().toString()).append(",");
                
                String withdrawalReason = app.getWithdrawalReason();
                sb.append(withdrawalReason != null ? withdrawalReason : "null").append(",");
                sb.append(app.isPostPlacement());
                
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to application file: " + e.getMessage());
        }
    }
    
    /**
     * Generates a new unique application ID
     * @return A new unique ID
     */
    public String generateId() {
        return "APP-" + String.format("%04d", nextId++);
    }
    
    /**
     * Adds a new application
     * @param application The application to add
     */
    public void addApplication(InternshipApplication application) {
        applications.put(application.getApplicationId(), application);
    }
    
    /**
     * Gets an application by ID
     * @param applicationId The application ID
     * @return The application, or null if not found
     */
    public InternshipApplication getApplication(String applicationId) {
        return applications.get(applicationId);
    }
    
    /**
     * Gets all applications
     * @return HashMap of all applications
     */
    public HashMap<String, InternshipApplication> getAllApplications() {
        return applications;
    }
    
    /**
     * Gets applications by student ID
     * @param studentId The student ID
     * @return List of applications from that student
     */
    public List<InternshipApplication> getApplicationsByStudent(String studentId) {
        return applications.values().stream()
                .filter(a -> a.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets applications by opportunity ID
     * @param opportunityId The opportunity ID
     * @return List of applications for that opportunity
     */
    public List<InternshipApplication> getApplicationsByOpportunity(String opportunityId) {
        return applications.values().stream()
                .filter(a -> a.getOpportunityId().equals(opportunityId))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets applications pending withdrawal approval
     * @return List of applications with pending withdrawals
     */
    public List<InternshipApplication> getPendingWithdrawals() {
        return applications.values().stream()
                .filter(a -> a.getStatus() == InternshipApplication.Status.WITHDRAWAL_PENDING)
                .collect(Collectors.toList());
    }
    
    /**
     * Gets applications by status
     * @param status The application status
     * @return List of applications with that status
     */
    public List<InternshipApplication> getApplicationsByStatus(InternshipApplication.Status status) {
        return applications.values().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }
}
