package Internship;

import Student.Student;
import java.time.LocalDate;
import java.util.EnumSet;

/**
 * Represents filter selections when viewing internship opportunities.
 * Each user can persist an instance of this class during their session.
 */
public class InternshipFilterOptions {
    private EnumSet<InternshipOpportunity.Status> statuses = EnumSet.noneOf(InternshipOpportunity.Status.class);
    private EnumSet<InternshipOpportunity.Level> levels = EnumSet.noneOf(InternshipOpportunity.Level.class);
    private EnumSet<Student.Major> preferredMajors = EnumSet.noneOf(Student.Major.class);
    private LocalDate closingDateBefore;

    public EnumSet<InternshipOpportunity.Status> getStatuses() {
        return statuses;
    }

    public void setStatuses(EnumSet<InternshipOpportunity.Status> statuses) {
        this.statuses = statuses == null ? EnumSet.noneOf(InternshipOpportunity.Status.class) : statuses;
    }

    public EnumSet<InternshipOpportunity.Level> getLevels() {
        return levels;
    }

    public void setLevels(EnumSet<InternshipOpportunity.Level> levels) {
        this.levels = levels == null ? EnumSet.noneOf(InternshipOpportunity.Level.class) : levels;
    }

    public EnumSet<Student.Major> getPreferredMajors() {
        return preferredMajors;
    }

    public void setPreferredMajors(EnumSet<Student.Major> preferredMajors) {
        this.preferredMajors = preferredMajors == null ? EnumSet.noneOf(Student.Major.class) : preferredMajors;
    }

    public LocalDate getClosingDateBefore() {
        return closingDateBefore;
    }

    public void setClosingDateBefore(LocalDate closingDateBefore) {
        this.closingDateBefore = closingDateBefore;
    }

    public boolean hasStatusFilter() {
        return statuses != null && !statuses.isEmpty();
    }

    public boolean hasLevelFilter() {
        return levels != null && !levels.isEmpty();
    }

    public boolean hasMajorFilter() {
        return preferredMajors != null && !preferredMajors.isEmpty();
    }

    public boolean hasClosingDateFilter() {
        return closingDateBefore != null;
    }

    public void reset() {
        statuses.clear();
        levels.clear();
        preferredMajors.clear();
        closingDateBefore = null;
    }
}

