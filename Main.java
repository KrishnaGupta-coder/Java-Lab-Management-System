import java.util.Scanner;

/**
 * Main.java
 * Member 1 - Entry point + Main Menu
 * -----------------------------------------------
 * This is the starting point of the entire project.
 * All other modules are called from here.
 */
public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Test DB connection on startup
        if (DBConnection.getConnection() == null) {
            System.out.println("\n[FATAL] Cannot start app without database connection. Exiting.");
            return;
        }

        int choice = -1;

        while (choice != 0) {
            printMainMenu();
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    StudentManager.menu(sc);
                    break;
                case 2:
                    AttendanceManager.menu(sc);
                    break;
                case 3:
                    PracticalManager.menu(sc);
                    break;
                case 4:
                    MarksManager.menu(sc);
                    break;
                case 5:
                    MarksManager.viewReports(sc);
                    break;
                case 0:
                    System.out.println("\n Goodbye! Closing application...");
                    DBConnection.closeConnection();
                    break;
                default:
                    System.out.println("[!] Invalid choice. Try again.");
            }
        }

        sc.close();
    }

    static void printMainMenu() {
        System.out.println("\n==========================================");
        System.out.println("      JAVA LAB MANAGEMENT SYSTEM         ");
        System.out.println("==========================================");
        System.out.println("  1. Student Management");
        System.out.println("  2. Mark Attendance");
        System.out.println("  3. Practical Tracker");
        System.out.println("  4. Marks & Grades");
        System.out.println("  5. View Reports");
        System.out.println("  0. Exit");
        System.out.println("------------------------------------------");
    }
}
