package Internship;

import Student.Student;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Repository class for managing internship opportunity data persistence.
 * Handles loading and saving internship data to/from CSV files.
 */
public class InternshipRepo {
    
    private static final String INTERNSHIP_FILE_PATH = "data/InternshipList.csv";
    private HashMap<String, InternshipOpportunity> opportunities;
    private int nextId = 1000;
    
    /**
     * Constructor for InternshipRepo
     */
    public InternshipRepo() {
        this.opportunities = new HashMap<>();
        loadFile();
    }
    
    /**
     * Loads internship data from CSV file
     */
    public void loadFile() {
        File internshipFile = new File(INTERNSHIP_FILE_PATH);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (BufferedReader br = new BufferedReader(new FileReader(internshipFile))) {
            br.readLine();
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                
                if (values.length >= 11) {
                    String opportunityId = values[0].trim();
                    String title = values[1].trim();
                    String description = values[2].trim();
                    InternshipOpportunity.Level level = InternshipOpportunity.Level.valueOf(values[3].trim().toUpperCase());
                    Student.Major preferredMajor = Student.Major.valueOf(values[4].trim().toUpperCase());
                    LocalDate openingDate = LocalDate.parse(values[5].trim(), formatter);
                    LocalDate closingDate = LocalDate.parse(values[6].trim(), formatter);
                    String companyName = values[7].trim();
                    String representativeId = values[8].trim();
                    int maxSlots = Integer.parseInt(values[9].trim());
                    InternshipOpportunity.Status status = InternshipOpportunity.Status.valueOf(values[10].trim().toUpperCase());
                    
                    InternshipOpportunity opportunity = new InternshipOpportunity(
                        opportunityId, title, description, level, preferredMajor,
                        openingDate, closingDate, companyName, representativeId, maxSlots
                    );
                    
                    opportunity.setStatus(status);
                    
                    if (values.length > 11) {
                        int filledSlots = Integer.parseInt(values[11].trim());
                        for (int i = 0; i < filledSlots; i++) {
                            opportunity.incrementFilledSlots();
                        }
                    }
                    
                    if (values.length > 12) {
                        opportunity.setVisible(Boolean.parseBoolean(values[12].trim()));
                    }
                    
                    opportunities.put(opportunityId, opportunity);
                    
                    int id = Integer.parseInt(opportunityId.replace("INT-", ""));
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Internship file not found. Will create when saving.");
        } catch (IOException e) {
            System.err.println("Error reading internship file: " + e.getMessage());
        }
    }
    
    /**
     * Saves internship data to CSV file
     */
    public void saveFile() {
        File file = new File(INTERNSHIP_FILE_PATH);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        file.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("OpportunityID,Title,Description,Level,PreferredMajor,OpeningDate," +
                    "ClosingDate,CompanyName,RepresentativeID,MaxSlots,Status,FilledSlots,IsVisible");
            bw.newLine();
            
            for (InternshipOpportunity opp : opportunities.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(opp.getOpportunityId()).append(",");
                sb.append(opp.getTitle()).append(",");
                sb.append(opp.getDescription()).append(",");
                sb.append(opp.getLevel().toString()).append(",");
                sb.append(opp.getPreferredMajor().toString()).append(",");
                sb.append(opp.getOpeningDate().format(formatter)).append(",");
                sb.append(opp.getClosingDate().format(formatter)).append(",");
                sb.append(opp.getCompanyName()).append(",");
                sb.append(opp.getRepresentativeId()).append(",");
                sb.append(opp.getMaxSlots()).append(",");
                sb.append(opp.getStatus().toString()).append(",");
                sb.append(opp.getFilledSlots()).append(",");
                sb.append(opp.isVisible());
                
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to internship file: " + e.getMessage());
        }
    }
    
    /**
     * Generates a new unique opportunity ID
     * @return A new unique ID
     */
    public String generateId() {
        return "INT-" + (nextId++);
    }
    
    /**
     * Adds a new internship opportunity
     * @param opportunity The opportunity to add
     */
    public void addOpportunity(InternshipOpportunity opportunity) {
        opportunities.put(opportunity.getOpportunityId(), opportunity);
    }

    /**
     * Removes an internship opportunity by ID
     * @param opportunityId The opportunity ID
     * @return true if removed, false otherwise
     */
    public boolean removeOpportunity(String opportunityId) {
        return opportunities.remove(opportunityId) != null;
    }
    
    /**
     * Gets an opportunity by ID
     * @param opportunityId The opportunity ID
     * @return The opportunity, or null if not found
     */
    public InternshipOpportunity getOpportunity(String opportunityId) {
        return opportunities.get(opportunityId);
    }
    
    /**
     * Gets all opportunities
     * @return HashMap of all opportunities
     */
    public HashMap<String, InternshipOpportunity> getAllOpportunities() {
        return opportunities;
    }
    
    /**
     * Gets opportunities by company
     * @param companyName The company name
     * @return List of opportunities from that company
     */
    public List<InternshipOpportunity> getOpportunitiesByCompany(String companyName) {
        return opportunities.values().stream()
                .filter(o -> o.getCompanyName().equals(companyName))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets opportunities by representative
     * @param representativeId The representative ID
     * @return List of opportunities created by that representative
     */
    public List<InternshipOpportunity> getOpportunitiesByRepresentative(String representativeId) {
        return opportunities.values().stream()
                .filter(o -> o.getRepresentativeId().equals(representativeId))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets opportunities visible to a student
     * @param student The student
     * @return List of opportunities the student can view
     */
    public List<InternshipOpportunity> getVisibleOpportunities(Student student) {
        return opportunities.values().stream()
                .filter(o -> o.isVisible() && o.isEligibleStudent(student))
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets opportunities pending approval
     * @return List of pending opportunities
     */
    public List<InternshipOpportunity> getPendingOpportunities() {
        return opportunities.values().stream()
                .filter(o -> o.getStatus() == InternshipOpportunity.Status.PENDING)
                .collect(Collectors.toList());
    }

    /**
     * Reloads all data from the CSV file
     * Useful when CSV has been manually edited
     */
    public void reloadData() {
        opportunities.clear();
        nextId = 1000;
        loadFile();
    }
}
