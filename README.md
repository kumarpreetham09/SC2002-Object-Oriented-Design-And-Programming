# Internship Placement Management System

## System Overview
A comprehensive Java-based Command Line Interface (CLI) application for managing internship placements at NTU. The system facilitates interactions between Students, Company Representatives, and Career Center Staff.

## Compilation and Running Instructions

### Prerequisites
- Java JDK 11 or higher
- Command line interface (Terminal/Command Prompt)

### How to Compile
```bash
# Navigate to project directory
cd InternshipSystem_Fixed

# Compile all Java files
javac -d bin *.java */*.java

# Or compile with classpath
javac -cp . *.java */*.java
```

### How to Run
```bash
# Run the main application
java Main

# Or if compiled to bin directory
java -cp bin Main
```

## Default Login Credentials

### Students
- ID: U2310001A, Password: password
- ID: U2310002B, Password: password
- ID: U2310003C, Password: password
- ID: U2310004D, Password: password
- ID: U2310005E, Password: password

### Career Center Staff
- ID: sng001, Password: password
- ID: tan002, Password: password
- ID: lee003, Password: password

### Company Representatives
- Email: john.lee@google.com, Password: password (APPROVED)
- Email: sarah.chen@microsoft.com, Password: password (APPROVED)
- Email: emily.wong@dbs.com, Password: password (APPROVED)
- Email: david.tan@grab.com, Password: password (APPROVED)
- Email: michael.lim@shopee.com, Password: password (APPROVED)

## Key Features by User Type

### Student Features
1. View internship opportunities based on eligibility
2. Apply per-session filters (status, level, preferred major, closing date) and have them persist while logged in
3. Apply for internships (max 3 applications)
4. View application status
5. Accept placement offers
6. Request application withdrawals
7. Change password

### Company Representative Features
1. Register new account (requires approval)
2. Create internship opportunities (max 5)
3. View created opportunities
4. Review and process applications
5. Toggle opportunity visibility
6. Edit pending opportunities
7. Delete pending opportunities without student applications
8. Filter/sort opportunities via saved preferences
9. Generate company reports
10. Change password

### Career Center Staff Features
1. Approve/reject company representative accounts
2. Approve/reject internship opportunities
3. Process withdrawal requests
4. View all internship opportunities with reusable filters
5. Generate comprehensive reports
6. Change password

## Business Rules

### Application Statuses
- **PENDING**: Application submitted, awaiting company review
- **SUCCESSFUL**: Application approved by company
- **UNSUCCESSFUL**: Application rejected by company
- **ACCEPTED**: Student accepted the placement offer
- **WITHDRAWN**: Application withdrawn (approved by staff)
- **WITHDRAWAL_PENDING**: Withdrawal requested, awaiting staff approval

### Student Application Rules
- Maximum 3 concurrent active applications
- Active applications: PENDING, SUCCESSFUL, ACCEPTED, WITHDRAWAL_PENDING
- Inactive applications (UNSUCCESSFUL, WITHDRAWN) do not count toward limit
- Year 1-2: Basic level internships only
- Year 3+: All levels (Basic, Intermediate, Advanced)
- Can only accept one placement at a time
- Accepting one placement automatically withdraws all other active applications
- Cannot withdraw applications that are already ACCEPTED
- Application limit check uses latest data from repository (not stale in-memory data)

### Internship Opportunity Statuses
- **PENDING**: Waiting for approval from Career Center Staff
- **APPROVED**: Approved and visible to students
- **REJECTED**: Rejected by Career Center Staff
- **FILLED**: All slots have been filled

### Internship Opportunity Levels
- **BASIC**: For Year 1-2 students
- **INTERMEDIATE**: For Year 3+ students
- **ADVANCED**: For Year 3+ students

### Internship Filters
- Available to students, company representatives, and staff within their dashboards.
- Filters cover opportunity status, internship level, preferred major, and closing date cutoff.
- Choices persist for the entire login session and default to alphabetical ordering when displayed.

### Company Rules
- Maximum 5 internship opportunities per representative
- Maximum 10 slots per opportunity
- Can only edit pending opportunities
- Can delete pending opportunities that have no student applications
- Visibility toggle available for approved opportunities

### Workflow
1. Company Rep registers → Staff approves → Rep can login
2. Rep creates opportunity → Staff approves → Visible to students
3. Student applies → Rep reviews → Approves/Rejects
4. If approved → Student can accept placement
5. Withdrawal requests → Staff reviews → Approves/Rejects

## File Structure

```
InternshipSystem/
├── Main.java
├── MainMenu.java
├── Users/
│   └── User.java
├── Student/
│   ├── Student.java
│   ├── StudentController.java
│   ├── StudentUI.java
│   └── StudentRepo.java
├── CompanyRepresentative/
│   ├── CompanyRepresentative.java
│   ├── CompanyRepController.java
│   ├── CompanyRepUI.java
│   └── CompanyRepRepo.java
├── CareerCenterStaff/
│   ├── CareerCenterStaff.java
│   ├── StaffController.java
│   ├── StaffUI.java
│   └── StaffRepo.java
├── Internship/
│   ├── InternshipOpportunity.java
│   ├── InternshipController.java
│   └── InternshipRepo.java
├── Application/
│   ├── InternshipApplication.java
│   ├── ApplicationController.java
│   └── ApplicationRepo.java
├── Report/
│   └── ReportController.java
├── Utility/
│   └── InputUtils.java
├── .gitignore
└── data/
    ├── StudentList.csv
    ├── StaffList.csv
    ├── CompanyRepList.csv
    ├── InternshipList.csv
    └── ApplicationList.csv
```

## Testing Guide

### Test Scenario 1: Company Representative Registration
1. Choose Company Representative Portal
2. Select Register
3. Enter details
4. Login as Staff to approve account
5. Login as Company Rep with approved account

### Test Scenario 2: Create and Apply for Internship
1. Login as approved Company Rep
2. Create new internship opportunity
3. Login as Staff to approve opportunity
4. Login as Company Rep to toggle visibility ON
5. Login as Student
6. View available opportunities
7. Apply for internship

### Test Scenario 3: Process Application
1. Login as Company Rep
2. View applications
3. Approve/Reject application
4. Login as Student
5. View application status
6. Accept placement if approved

## Known Limitations
- No database (uses CSV files)
- No concurrent user support
- Password stored in plain text (for educational purposes)
- No email notifications
- Single session only

## Error Handling
- Invalid input validation
- File not found handling (creates default files)
- Duplicate prevention (email, applications)
- Null checks for all operations

## Recent Improvements

### Application Management
- Fixed application limit logic to count only active applications
- Application data now loads fresh from repository to prevent stale data issues
- Improved application status persistence (WITHDRAWN status correctly preserved)
- Prevented withdrawal of ACCEPTED applications
- Prevented multiple placement acceptances
- Automatic withdrawal of all active applications when accepting a placement

### Company Representative Features
- Fixed internship opportunity count tracking
- Added helper methods for opportunity management
- Added ability to delete pending opportunities that have not received applications

### Data Persistence
- Repository load methods now clear existing data before loading to ensure data freshness
- Application status correctly preserved when loading from CSV files

### Experience Improvements
- Added per-user internship filters (status, level, preferred major, closing date) for students, company representatives, and staff with in-session persistence and alphabetical sorting.

## Authors
SC2002 Object-Oriented Design & Programming Assignment
NTU College of Computing and Data Science
