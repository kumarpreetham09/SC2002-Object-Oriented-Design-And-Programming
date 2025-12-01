package Internship;

import Student.Student;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller class for managing internship opportunity operations.
 * Handles business logic for creating, updating, and retrieving internships.
 */
public class InternshipController {
    
    private final InternshipRepo internshipRepo;
    
    /**
     * Constructor for InternshipController
     */
    public InternshipController() {
        this.internshipRepo = new InternshipRepo();
    }
    
    /**
     * Creates a new internship opportunity
     * @param title Internship title
     * @param description Description
     * @param level Internship level
     * @param preferredMajor Preferred major
     * @param openingDate Opening date
     * @param closingDate Closing date
     * @param companyName Company name
     * @param representativeId Representative ID
     * @param maxSlots Maximum slots
     * @return The created opportunity
     */
    public InternshipOpportunity createOpportunity(String title, String description,
                                                  InternshipOpportunity.Level level,
                                                  Student.Major preferredMajor,
                                                  LocalDate openingDate, LocalDate closingDate,
                                                  String companyName, String representativeId,
                                                  int maxSlots) {
        String opportunityId = internshipRepo.generateId();
        InternshipOpportunity opportunity = new InternshipOpportunity(
            opportunityId, title, description, level, preferredMajor,
            openingDate, closingDate, companyName, representativeId, maxSlots
        );
        
        internshipRepo.addOpportunity(opportunity);
        saveData();
        return opportunity;
    }
    
    /**
     * Updates an internship opportunity (only if pending)
     * @param opportunityId The opportunity ID
     * @param title New title
     * @param description New description
     * @param level New level
     * @param preferredMajor New preferred major
     * @param openingDate New opening date
     * @param closingDate New closing date
     * @param maxSlots New max slots
     * @return true if updated, false otherwise
     */
    public boolean updateOpportunity(String opportunityId, String title, String description,
                                    InternshipOpportunity.Level level,
                                    Student.Major preferredMajor,
                                    LocalDate openingDate, LocalDate closingDate,
                                    int maxSlots) {
        InternshipOpportunity opportunity = internshipRepo.getOpportunity(opportunityId);
        
        if (opportunity == null || opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            return false;
        }
        
        opportunity.setTitle(title);
        opportunity.setDescription(description);
        opportunity.setLevel(level);
        opportunity.setPreferredMajor(preferredMajor);
        opportunity.setOpeningDate(openingDate);
        opportunity.setClosingDate(closingDate);
        
        saveData();
        return true;
    }
    
    /**
     * Approves an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if approved, false otherwise
     */
    public boolean approveOpportunity(String opportunityId) {
        InternshipOpportunity opportunity = internshipRepo.getOpportunity(opportunityId);
        
        if (opportunity == null || opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            return false;
        }
        
        opportunity.setStatus(InternshipOpportunity.Status.APPROVED);
        saveData();
        return true;
    }
    
    /**
     * Rejects an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if rejected, false otherwise
     */
    public boolean rejectOpportunity(String opportunityId) {
        InternshipOpportunity opportunity = internshipRepo.getOpportunity(opportunityId);
        
        if (opportunity == null || opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            return false;
        }
        
        opportunity.setStatus(InternshipOpportunity.Status.REJECTED);
        saveData();
        return true;
    }

    /**
     * Deletes an internship opportunity (only if pending)
     * @param opportunityId The opportunity ID
     * @return true if deleted, false otherwise
     */
    public boolean deleteOpportunity(String opportunityId) {
        InternshipOpportunity opportunity = internshipRepo.getOpportunity(opportunityId);
        
        if (opportunity == null || opportunity.getStatus() != InternshipOpportunity.Status.PENDING) {
            return false;
        }
        
        boolean removed = internshipRepo.removeOpportunity(opportunityId);
        if (removed) {
            saveData();
        }
        return removed;
    }
    
    /**
     * Toggles visibility of an internship opportunity
     * @param opportunityId The opportunity ID
     * @return true if toggled, false otherwise
     */
    public boolean toggleVisibility(String opportunityId) {
        InternshipOpportunity opportunity = internshipRepo.getOpportunity(opportunityId);
        
        if (opportunity == null) {
            return false;
        }
        
        opportunity.setVisible(!opportunity.isVisible());
        saveData();
        return true;
    }
    
    /**
     * Gets an opportunity by ID
     * @param opportunityId The opportunity ID
     * @return The opportunity, or null if not found
     */
    public InternshipOpportunity getOpportunity(String opportunityId) {
        return internshipRepo.getOpportunity(opportunityId);
    }
    
    /**
     * Gets all opportunities
     * @return List of all opportunities
     */
    public List<InternshipOpportunity> getAllOpportunities() {
        return internshipRepo.getAllOpportunities().values().stream()
                .collect(Collectors.toList());
    }
    
    /**
     * Gets opportunities visible to a student
     * @param student The student
     * @return List of visible opportunities
     */
    public List<InternshipOpportunity> getVisibleOpportunities(Student student) {
        return internshipRepo.getVisibleOpportunities(student);
    }
    
    /**
     * Gets opportunities by company
     * @param companyName The company name
     * @return List of opportunities
     */
    public List<InternshipOpportunity> getOpportunitiesByCompany(String companyName) {
        return internshipRepo.getOpportunitiesByCompany(companyName);
    }
    
    /**
     * Gets opportunities by representative
     * @param representativeId The representative ID
     * @return List of opportunities
     */
    public List<InternshipOpportunity> getOpportunitiesByRepresentative(String representativeId) {
        return internshipRepo.getOpportunitiesByRepresentative(representativeId);
    }
    
    /**
     * Gets pending opportunities for approval
     * @return List of pending opportunities
     */
    public List<InternshipOpportunity> getPendingOpportunities() {
        return internshipRepo.getPendingOpportunities();
    }
    
    /**
     * Applies filter options and returns alphabetically sorted opportunities.
     */
    public List<InternshipOpportunity> applyFilters(List<InternshipOpportunity> opportunities,
                                                    InternshipFilterOptions options) {
        if (opportunities == null) {
            return List.of();
        }
        EnumSet<InternshipOpportunity.Status> statusFilter = options != null ? options.getStatuses() : EnumSet.noneOf(InternshipOpportunity.Status.class);
        EnumSet<InternshipOpportunity.Level> levelFilter = options != null ? options.getLevels() : EnumSet.noneOf(InternshipOpportunity.Level.class);
        EnumSet<Student.Major> majorFilter = options != null ? options.getPreferredMajors() : EnumSet.noneOf(Student.Major.class);
        LocalDate beforeDate = options != null ? options.getClosingDateBefore() : null;

        return opportunities.stream()
            .filter(o -> statusFilter.isEmpty() || statusFilter.contains(o.getStatus()))
            .filter(o -> levelFilter.isEmpty() || levelFilter.contains(o.getLevel()))
            .filter(o -> majorFilter.isEmpty() || majorFilter.contains(o.getPreferredMajor()))
            .filter(o -> beforeDate == null || !o.getClosingDate().isAfter(beforeDate))
            .sorted(Comparator.comparing(InternshipOpportunity::getTitle, String.CASE_INSENSITIVE_ORDER))
            .collect(Collectors.toList());
    }
    
    /**
     * Saves data to file
     */
    public void saveData() {
        internshipRepo.saveFile();
    }
    
    /**
     * Gets the internship repository
     * @return The internship repository
     */
    public InternshipRepo getInternshipRepo() {
        return internshipRepo;
    }
}
