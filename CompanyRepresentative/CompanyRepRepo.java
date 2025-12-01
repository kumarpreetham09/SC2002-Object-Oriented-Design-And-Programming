package CompanyRepresentative;

import java.io.*;
import java.util.*;

/**
 * Repository class for managing company representative data persistence.
 * Handles loading and saving company representative data to/from CSV files.
 */
public class CompanyRepRepo {
    
    private static final String COMPANY_REP_FILE_PATH = "data/CompanyRepList.csv";
    private HashMap<String, CompanyRepresentative> representatives;
    private int nextId = 1;
    
    /**
     * Constructor for CompanyRepRepo
     */
    public CompanyRepRepo() {
        this.representatives = new HashMap<>();
        loadFile();
    }
    
    /**
     * Loads company representative data from CSV file
     */
    public void loadFile() {
        File repFile = new File(COMPANY_REP_FILE_PATH);
        try (BufferedReader br = new BufferedReader(new FileReader(repFile))) {
            // Skip header
            String header = br.readLine();
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                
                if (values.length >= 7) {
                    String repId = values[0].trim();
                    String name = values[1].trim();
                    String companyName = values[2].trim();
                    String department = values[3].trim();
                    String position = values[4].trim();
                    String email = values[5].trim();
                    String statusStr = values[6].trim();
                    
                    // Default password or load from file if available
                    String password = values.length > 7 ? values[7].trim() : "password";
                    
                    CompanyRepresentative rep = new CompanyRepresentative(
                        name, email, password, companyName, department, position
                    );
                    
                    // Set approval status
                    CompanyRepresentative.ApprovalStatus status = 
                        CompanyRepresentative.ApprovalStatus.valueOf(statusStr.toUpperCase());
                    rep.setApprovalStatus(status);
                    
                    representatives.put(email, rep);
                    
                    // Update nextId
                    try {
                        int id = Integer.parseInt(repId.replace("CR", ""));
                        if (id >= nextId) {
                            nextId = id + 1;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore if ID format is different
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Company representative file not found. Creating new file with sample data.");
            createDefaultFile();
        } catch (IOException e) {
            System.err.println("Error reading company representative file: " + e.getMessage());
        }
    }
    
    /**
     * Saves company representative data to CSV file
     */
    public void saveFile() {
        File file = new File(COMPANY_REP_FILE_PATH);
        
        // Ensure directory exists
        file.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // Write header
            bw.write("CompanyRepID,Name,CompanyName,Department,Position,Email,Status,Password");
            bw.newLine();
            
            int idCounter = 1;
            // Write each representative's data
            for (CompanyRepresentative rep : representatives.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append("CR").append(String.format("%03d", idCounter++)).append(",");
                sb.append(rep.getName()).append(",");
                sb.append(rep.getCompanyName()).append(",");
                sb.append(rep.getDepartment()).append(",");
                sb.append(rep.getPosition()).append(",");
                sb.append(rep.getCompanyEmail()).append(",");
                sb.append(rep.getApprovalStatus().toString()).append(",");
                sb.append(rep.getPassword());
                
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to company representative file: " + e.getMessage());
        }
    }
    
    /**
     * Creates a default file with sample data
     */
    private void createDefaultFile() {
        // Create sample company representatives
        CompanyRepresentative rep1 = new CompanyRepresentative(
            "John Lee", "john.lee@google.com", "password",
            "Google", "Engineering", "HR Manager"
        );
        rep1.setApprovalStatus(CompanyRepresentative.ApprovalStatus.APPROVED);
        
        CompanyRepresentative rep2 = new CompanyRepresentative(
            "Sarah Chen", "sarah.chen@microsoft.com", "password",
            "Microsoft", "Cloud Services", "Talent Acquisition Lead"
        );
        rep2.setApprovalStatus(CompanyRepresentative.ApprovalStatus.APPROVED);
        
        CompanyRepresentative rep3 = new CompanyRepresentative(
            "David Tan", "david.tan@grab.com", "password",
            "Grab", "Technology", "Engineering Manager"
        );
        rep3.setApprovalStatus(CompanyRepresentative.ApprovalStatus.PENDING);
        
        CompanyRepresentative rep4 = new CompanyRepresentative(
            "Emily Wong", "emily.wong@dbs.com", "password",
            "DBS Bank", "Digital Banking", "Senior Recruiter"
        );
        rep4.setApprovalStatus(CompanyRepresentative.ApprovalStatus.APPROVED);
        
        CompanyRepresentative rep5 = new CompanyRepresentative(
            "Michael Lim", "michael.lim@shopee.com", "password",
            "Shopee", "Product", "Internship Program Manager"
        );
        rep5.setApprovalStatus(CompanyRepresentative.ApprovalStatus.PENDING);
        
        addRepresentative(rep1);
        addRepresentative(rep2);
        addRepresentative(rep3);
        addRepresentative(rep4);
        addRepresentative(rep5);
        
        saveFile();
    }
    
    /**
     * Generates a new unique representative ID
     * @return A new unique ID
     */
    public String generateId() {
        return "CR" + String.format("%03d", nextId++);
    }
    
    /**
     * Adds a new company representative
     * @param rep The representative to add
     */
    public void addRepresentative(CompanyRepresentative rep) {
        representatives.put(rep.getCompanyEmail(), rep);
    }
    
    /**
     * Gets a representative by email
     * @param email The representative's email
     * @return The representative, or null if not found
     */
    public CompanyRepresentative getRepresentative(String email) {
        return representatives.get(email);
    }
    
    /**
     * Gets all representatives
     * @return HashMap of all representatives
     */
    public HashMap<String, CompanyRepresentative> getAllRepresentatives() {
        return representatives;
    }
    
    /**
     * Gets representatives pending approval
     * @return List of pending representatives
     */
    public List<CompanyRepresentative> getPendingRepresentatives() {
        List<CompanyRepresentative> pending = new ArrayList<>();
        for (CompanyRepresentative rep : representatives.values()) {
            if (rep.getApprovalStatus() == CompanyRepresentative.ApprovalStatus.PENDING) {
                pending.add(rep);
            }
        }
        return pending;
    }
    
    /**
     * Checks if an email already exists
     * @param email The email to check
     * @return true if exists, false otherwise
     */
    public boolean emailExists(String email) {
        return representatives.containsKey(email);
    }
}
