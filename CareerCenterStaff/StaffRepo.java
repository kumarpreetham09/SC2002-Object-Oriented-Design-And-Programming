package CareerCenterStaff;

import java.io.*;
import java.util.*;

/**
 * Repository class for managing career center staff data persistence.
 * Handles loading and saving staff data to/from CSV files.
 */
public class StaffRepo {
    
    private static final String STAFF_FILE_PATH = "data/StaffList.csv";
    private HashMap<String, CareerCenterStaff> staffMembers;
    
    /**
     * Constructor for StaffRepo
     */
    public StaffRepo() {
        this.staffMembers = new HashMap<>();
        loadFile();
    }
    
    /**
     * Loads staff data from CSV file
     */
    public void loadFile() {
        File staffFile = new File(STAFF_FILE_PATH);
        try (BufferedReader br = new BufferedReader(new FileReader(staffFile))) {
            // Skip header
            br.readLine();
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                
                if (values.length >= 5) {
                    String staffId = values[0].trim();
                    String name = values[1].trim();
                    String role = values[2].trim();
                    String department = values[3].trim();
                    String email = values[4].trim();
                    
                    // Default password or load from file if available
                    String password = values.length > 5 ? values[5].trim() : "password";
                    
                    // Use staffId as the NTU account ID for login
                    CareerCenterStaff staff = new CareerCenterStaff(
                        name, staffId, password, department
                    );
                    
                    staffMembers.put(staffId, staff);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Staff file not found. Creating new file with default data.");
            createDefaultFile();
        } catch (IOException e) {
            System.err.println("Error reading staff file: " + e.getMessage());
        }
    }
    
    /**
     * Saves staff data to CSV file
     */
    public void saveFile() {
        File file = new File(STAFF_FILE_PATH);
        
        // Ensure directory exists
        file.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // Write header
            bw.write("StaffID,Name,Role,Department,Email,Password");
            bw.newLine();
            
            // Write each staff member's data
            for (CareerCenterStaff staff : staffMembers.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(staff.getUserId()).append(",");
                sb.append(staff.getName()).append(",");
                sb.append("Career Center Staff").append(",");
                sb.append(staff.getStaffDepartment()).append(",");
                sb.append(staff.getUserId()).append("@ntu.edu.sg").append(",");
                sb.append(staff.getPassword());
                
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to staff file: " + e.getMessage());
        }
    }
    
    /**
     * Creates a default file with sample data from uploaded CSV
     */
    private void createDefaultFile() {
        // Create sample staff members based on uploaded data
        addStaff(new CareerCenterStaff("Dr. Sng Hui Lin", "sng001", "password", "CCDS"));
        addStaff(new CareerCenterStaff("Mr. Tan Boon Kiat", "tan002", "password", "CCDS"));
        addStaff(new CareerCenterStaff("Ms. Lee Mei Ling", "lee003", "password", "CCDS"));
        
        saveFile();
    }
    
    /**
     * Adds a new staff member
     * @param staff The staff member to add
     */
    public void addStaff(CareerCenterStaff staff) {
        staffMembers.put(staff.getUserId(), staff);
    }
    
    /**
     * Gets a staff member by ID
     * @param staffId The staff ID
     * @return The staff member, or null if not found
     */
    public CareerCenterStaff getStaff(String staffId) {
        return staffMembers.get(staffId);
    }
    
    /**
     * Gets all staff members
     * @return HashMap of all staff members
     */
    public HashMap<String, CareerCenterStaff> getAllStaff() {
        return staffMembers;
    }
    
    /**
     * Checks if a staff ID exists
     * @param staffId The staff ID to check
     * @return true if exists, false otherwise
     */
    public boolean staffExists(String staffId) {
        return staffMembers.containsKey(staffId);
    }
}
