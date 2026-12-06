import java.util.Scanner;
import java.util.regex.Pattern;

public class StudentManagementApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentDAO studentDAO = new StudentDAO();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("     STUDENT MANAGEMENT SYSTEM (JDBC PROJECT)     ");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInput("Enter your choice (1-7): ");

            switch (choice) {
                case 1:
                    handleAddStudent();
                    break;
                case 2:
                    System.out.println("\n--- All Student Records ---");
                    studentDAO.viewAllStudents();
                    break;
                case 3:
                    handleSearchStudent();
                    break;
                case 4:
                    handleUpdateStudent();
                    break;
                case 5:
                    handleDeleteStudent();
                    break;
                case 6:
                    studentDAO.displayTableMetadata();
                    break;
                case 7:
                    running = false;
                    System.out.println("\nExiting Student Management System. Goodbye!");
                    break;
                default:
                    System.out.println("\n[Error] Invalid choice! Please enter a number between 1 and 7.\n");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("-------------------- MAIN MENU -------------------");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student (by ID or Name)");
        System.out.println("4. Update Student Details (Course / Marks)");
        System.out.println("5. Delete Student");
        System.out.println("6. Display Table Metadata (ResultSetMetaData)");
        System.out.println("7. Exit");
        System.out.println("--------------------------------------------------");
    }

    // Option 1: Add New Student with validation
    private static void handleAddStudent() {
        System.out.println("\n--- Add New Student ---");

        String name = readNonEmptyString("Enter Student Name: ");
        String email = readValidEmail("Enter Student Email: ");
        int age = readValidAge("Enter Student Age (1-120): ");
        String course = readNonEmptyString("Enter Course Name: ");
        double marks = readValidMarks("Enter Marks (0-100): ");

        boolean success = studentDAO.addStudent(name, email, age, course, marks);
        if (success) {
            System.out.println("[Success] Student '" + name + "' added successfully!\n");
        } else {
            System.out.println("[Failed] Could not add student record.\n");
        }
    }

    // Option 3: Search Student by ID or Name
    private static void handleSearchStudent() {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by Student ID");
        System.out.println("2. Search by Student Name");
        int option = readIntInput("Choose search option (1 or 2): ");

        if (option == 1) {
            int id = readPositiveInt("Enter Student ID: ");
            studentDAO.searchStudentById(id);
        } else if (option == 2) {
            String name = readNonEmptyString("Enter Student Name (or partial name): ");
            studentDAO.searchStudentByName(name);
        } else {
            System.out.println("[Error] Invalid search option.\n");
        }
    }

    // Option 4: Update Student Details
    private static void handleUpdateStudent() {
        System.out.println("\n--- Update Student Details ---");
        int id = readPositiveInt("Enter Student ID to update: ");

        if (!studentDAO.studentExists(id)) {
            System.out.println("[Error] No student found with ID: " + id + "\n");
            return;
        }

        System.out.println("What would you like to update?");
        System.out.println("1. Update Course");
        System.out.println("2. Update Marks");
        System.out.println("3. Update Both Course & Marks");
        int option = readIntInput("Enter option (1-3): ");

        boolean updated = false;
        switch (option) {
            case 1:
                String newCourse = readNonEmptyString("Enter New Course: ");
                updated = studentDAO.updateStudentCourse(id, newCourse);
                break;
            case 2:
                double newMarks = readValidMarks("Enter New Marks (0-100): ");
                updated = studentDAO.updateStudentMarks(id, newMarks);
                break;
            case 3:
                String course = readNonEmptyString("Enter New Course: ");
                double marks = readValidMarks("Enter New Marks (0-100): ");
                updated = studentDAO.updateStudentDetails(id, course, marks);
                break;
            default:
                System.out.println("[Error] Invalid update option.\n");
                return;
        }

        if (updated) {
            System.out.println("[Success] Student ID " + id + " updated successfully!\n");
        } else {
            System.out.println("[Failed] Could not update student record.\n");
        }
    }

    // Option 5: Delete Student
    private static void handleDeleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int id = readPositiveInt("Enter Student ID to delete: ");

        if (!studentDAO.studentExists(id)) {
            System.out.println("[Error] No student found with ID: " + id + "\n");
            return;
        }

        System.out.print("Are you sure you want to delete Student ID " + id + "? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("Y")) {
            if (studentDAO.deleteStudent(id)) {
                System.out.println("[Success] Student ID " + id + " deleted successfully!\n");
            } else {
                System.out.println("[Failed] Could not delete student record.\n");
            }
        } else {
            System.out.println("[Cancelled] Deletion aborted.\n");
        }
    }

    // ==================== INPUT VALIDATION HELPERS ====================

    private static int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[Validation Error] Please enter a valid integer.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int val = readIntInput(prompt);
            if (val > 0) {
                return val;
            }
            System.out.println("[Validation Error] Value must be greater than 0.");
        }
    }

    private static int readValidAge(String prompt) {
        while (true) {
            int age = readIntInput(prompt);
            if (age > 0 && age <= 120) {
                return age;
            }
            System.out.println("[Validation Error] Age must be between 1 and 120.");
        }
    }

    private static double readValidMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double marks = Double.parseDouble(input);
                if (marks >= 0.0 && marks <= 100.0) {
                    return marks;
                }
                System.out.println("[Validation Error] Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("[Validation Error] Please enter a valid numeric value for marks.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[Validation Error] Input cannot be empty.");
        }
    }

    private static String readValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = scanner.nextLine().trim();
            if (EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("[Validation Error] Invalid email format (e.g., student@example.com).");
        }
    }
}
