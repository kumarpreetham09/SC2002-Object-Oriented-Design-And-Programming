package Student;

import Users.*;
import Application.*;
import java.io.*;
import java.util.*;

/**
 * Repository class for managing student data persistence.
 * Handles loading and saving student data to/from CSV files.
 */
public class StudentRepo {
    
    private static final String STUDENT_FILE_PATH = "data/StudentList.csv";
    private HashMap<String, Student> students;
    private ApplicationRepo applicationRepo;
    
    /**
     * Constructor for StudentRepo
     * @param applicationRepo Repository for managing applications
     */
    public StudentRepo(ApplicationRepo applicationRepo) {
        this.students = new HashMap<>();
        this.applicationRepo = applicationRepo;
        loadFile();
    }
    
    /**
     * Loads student data from CSV file
     */
    public void loadFile() {
        File studentFile = new File(STUDENT_FILE_PATH);
        try (BufferedReader br = new BufferedReader(new FileReader(studentFile))) {
            // Skip header
            br.readLine();
            
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                
                if (values.length >= 5) {
                    String studentId = values[0].trim();
                    String name = values[1].trim();
                    String majorStr = values[2].trim().replace(" ", "_").replace("&", "").toUpperCase();
                    int yearOfStudy = Integer.parseInt(values[3].trim());
                    String email = values[4].trim();
                    
                    // Map major strings to enum values
                    Student.Major major;
                    switch (majorStr) {
                        case "COMPUTER_SCIENCE":
                            major = Student.Major.CSC;
                            break;
                        case "DATA_SCIENCE__AI":
                            major = Student.Major.DSAI;
                            break;
                        case "COMPUTER_ENGINEERING":
                            major = Student.Major.CEE;
                            break;
                        case "INFORMATION_ENGINEERING__MEDIA":
                            major = Student.Major.IE;
                            break;
                        default:
                            major = Student.Major.OTHER;
                    }
                    
                    // Default password or load from file if available
                    String password = values.length > 5 ? values[5].trim() : "password";
                    
                    Student student = new Student(name, studentId, password, yearOfStudy, major);
                    
                    // Load applications if any (in extended CSV format)
                    if (values.length > 6 && !values[6].trim().isEmpty()) {
                        String[] applicationIds = values[6].trim().split(";");
                        for (String appId : applicationIds) {
                            InternshipApplication app = applicationRepo.getApplication(appId);
                            if (app != null) {
                                student.addApplication(app);
                            }
                        }
                    }
                    
                    students.put(studentId, student);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Student file not found. Creating new file.");
            createDefaultFile();
        } catch (IOException e) {
            System.err.println("Error reading student file: " + e.getMessage());
        }
    }
    
    /**
     * Saves student data to CSV file
     */
    public void saveFile() {
        File file = new File(STUDENT_FILE_PATH);
        
        // Ensure directory exists
        file.getParentFile().mkdirs();
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // Write header
            bw.write("StudentID,Name,Major,Year,Email,Password,ApplicationIDs");
            bw.newLine();
            
            // Write each student's data
            for (Student student : students.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(student.getUserId()).append(",");
                sb.append(student.getName()).append(",");
                
                // Convert enum back to readable format
                String majorStr = student.getMajor().toString();
                switch (student.getMajor()) {
                    case CSC:
                        majorStr = "Computer Science";
                        break;
                    case DSAI:
                        majorStr = "Data Science & AI";
                        break;
                    case CEE:
                        majorStr = "Computer Engineering";
                        break;
                    case IE:
                        majorStr = "Information Engineering & Media";
                        break;
                    default:
                        majorStr = student.getMajor().toString();
                }
                
                sb.append(majorStr).append(",");
                sb.append(student.getYearOfStudy()).append(",");
                sb.append(student.getUserId().toLowerCase()).append("@e.ntu.edu.sg").append(",");
                sb.append(student.getPassword()).append(",");
                
                // Add application IDs
                ArrayList<InternshipApplication> apps = student.getApplications();
                if (!apps.isEmpty()) {
                    for (int i = 0; i < apps.size(); i++) {
                        if (i > 0) sb.append(";");
                        sb.append(apps.get(i).getApplicationId());
                    }
                }
                
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to student file: " + e.getMessage());
        }
    }
    
    /**
     * Creates a default file with sample data
     */
    private void createDefaultFile() {
        // Create sample students
        addStudent(new Student("John Smith", "U2234567A", "password", 3, Student.Major.CSC));
        addStudent(new Student("Jane Doe", "U2234568B", "password", 2, Student.Major.EEE));
        addStudent(new Student("Bob Lee", "U2234569C", "password", 4, Student.Major.MAE));
        addStudent(new Student("Alice Wong", "U2234570D", "password", 1, Student.Major.DSAI));
        addStudent(new Student("Charlie Chen", "U2234571E", "password", 3, Student.Major.CBE));
        saveFile();
    }
    
    /**
     * Adds a new student to the repository
     * @param student The student to add
     */
    public void addStudent(Student student) {
        students.put(student.getUserId(), student);
    }
    
    /**
     * Gets a student by ID
     * @param studentId The student ID
     * @return The student, or null if not found
     */
    public Student getStudent(String studentId) {
        return students.get(studentId);
    }
    
    /**
     * Gets all students
     * @return HashMap of all students
     */
    public HashMap<String, Student> getAllStudents() {
        return students;
    }
    
    /**
     * Checks if a student ID exists
     * @param studentId The student ID to check
     * @return true if exists, false otherwise
     */
    public boolean studentExists(String studentId) {
        return students.containsKey(studentId);
    }
}
