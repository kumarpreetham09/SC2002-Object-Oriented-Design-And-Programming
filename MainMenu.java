import java.util.*;

import Student.*;
import CompanyRepresentative.*;
import CareerCenterStaff.*;
import Internship.*;
import Application.*;
import Report.*;
import Utility.*;

public class MainMenu {
    private InternshipController internshipController;
    private ApplicationController applicationController;
    private ReportController reportController;
    
    private StudentController studentController;
    private CompanyRepController companyRepController;
    private StaffController staffController;
    
    private static MainMenu instance;
    
    public MainMenu() {
        // Initialize controllers
        internshipController = new InternshipController();
        applicationController = new ApplicationController(internshipController);
        reportController = new ReportController(internshipController, applicationController);
        
        // Initialize user controllers
        studentController = new StudentController(internshipController, applicationController, reportController);
        companyRepController = new CompanyRepController(internshipController, applicationController, reportController);
        staffController = new StaffController(internshipController, applicationController, 
                                              reportController, companyRepController, studentController);
        instance = this;
    }
    
    public static void displayWelcome() {
        while (true) {
            // Menu Options
            System.out.println();
            System.out.println("===========================================================");
            System.out.println("| INTERNSHIP PLACEMENT MANAGEMENT SYSTEM                 |");
            System.out.println("===========================================================");
            System.out.println("\nWelcome to the Internship Placement Management System!\n");
            System.out.println("Please choose a portal:");
            System.out.println("1. Student Portal");
            System.out.println("2. Company Representative Portal");
            System.out.println("3. Career Center Staff Portal");
            System.out.println("4. Exit");
            System.out.print("Enter your choice (1-4): ");
            
            int choice = InputUtils.readInt();
            
            switch(choice) {
                case 1 -> {
                    // Student portal
                    instance.studentController.runPortal();
                }
                case 2 -> {
                    // Company Representative portal
                    instance.companyRepController.runPortal();
                }
                case 3 -> {
                    // Career Center Staff portal
                    instance.staffController.runPortal();
                }
                case 4 -> {
                    System.out.println("Exiting program. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-4.\n");
            }
        }
    }
}
