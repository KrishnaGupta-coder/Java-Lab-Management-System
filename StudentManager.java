import java.sql.*;
import java.util.Scanner;

/**
 * StudentManager.java
 * Member 2 - Student Management Module
 * -----------------------------------------------
 * Handles:
 *   1. Add new student
 *   2. View all students
 *   3. Search student by roll no
 *   4. Update student info
 *   5. Delete student
 */
public class StudentManager {

    public static void menu(Scanner sc) {
        int choice = -1;

        while (choice != 0) {
            printMenu();
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1: addStudent(sc);         break;
                case 2: viewAllStudents();       break;
                case 3: searchStudent(sc);       break;
                case 4: updateStudent(sc);       break;
                case 5: deleteStudent(sc);       break;
                case 0: System.out.println("Returning to Main Menu..."); break;
                default: System.out.println("[!] Invalid choice.");
            }
        }
    }

    // -----------------------------------------------
    // 1. ADD STUDENT
    // -----------------------------------------------
    private static void addStudent(Scanner sc) {
        System.out.println("\n--- Add New Student ---");

        System.out.print("Enter Roll No     : ");
        String rollNo = sc.nextLine().trim();

        System.out.print("Enter Name        : ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Class       : ");
        String cls = sc.nextLine().trim();

        System.out.print("Enter Email       : ");
        String email = sc.nextLine().trim();

        String sql = "INSERT INTO students (roll_no, name, class, email) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, name);
            ps.setString(3, cls);
            ps.setString(4, email);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("[OK] Student added successfully!");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("[!] Roll No already exists. Use a unique Roll No.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not add student.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 2. VIEW ALL STUDENTS
    // -----------------------------------------------
    static void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        String sql = "SELECT * FROM students ORDER BY roll_no";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("------------------------------------------------------------");
            System.out.printf("%-10s %-25s %-15s %-25s%n", "Roll No", "Name", "Class", "Email");
            System.out.println("------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                System.out.printf("%-10s %-25s %-15s %-25s%n",
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        rs.getString("class"),
                        rs.getString("email"));
                count++;
            }

            System.out.println("------------------------------------------------------------");
            System.out.println("Total students: " + count);

            if (count == 0) {
                System.out.println("[!] No students found. Add students first.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch students.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 3. SEARCH STUDENT BY ROLL NO
    // -----------------------------------------------
    private static void searchStudent(Scanner sc) {
        System.out.println("\n--- Search Student ---");
        System.out.print("Enter Roll No to search: ");
        String rollNo = sc.nextLine().trim();

        String sql = "SELECT * FROM students WHERE roll_no = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n  Roll No : " + rs.getString("roll_no"));
                System.out.println("  Name    : " + rs.getString("name"));
                System.out.println("  Class   : " + rs.getString("class"));
                System.out.println("  Email   : " + rs.getString("email"));
            } else {
                System.out.println("[!] No student found with Roll No: " + rollNo);
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Search failed.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 4. UPDATE STUDENT INFO
    // -----------------------------------------------
    private static void updateStudent(Scanner sc) {
        System.out.println("\n--- Update Student ---");
        System.out.print("Enter Roll No to update: ");
        String rollNo = sc.nextLine().trim();

        System.out.print("New Name  (press Enter to skip): ");
        String name = sc.nextLine().trim();

        System.out.print("New Class (press Enter to skip): ");
        String cls = sc.nextLine().trim();

        System.out.print("New Email (press Enter to skip): ");
        String email = sc.nextLine().trim();

        // Build dynamic query based on what was entered
        StringBuilder sql = new StringBuilder("UPDATE students SET ");
        boolean comma = false;

        if (!name.isEmpty())  { sql.append("name=?");  comma = true; }
        if (!cls.isEmpty())   { sql.append(comma ? ", class=?" : "class=?");  comma = true; }
        if (!email.isEmpty()) { sql.append(comma ? ", email=?" : "email=?"); }

        if (!name.isEmpty() || !cls.isEmpty() || !email.isEmpty()) {
            sql.append(" WHERE roll_no=?");

            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql.toString())) {
                int idx = 1;
                if (!name.isEmpty())  ps.setString(idx++, name);
                if (!cls.isEmpty())   ps.setString(idx++, cls);
                if (!email.isEmpty()) ps.setString(idx++, email);
                ps.setString(idx, rollNo);

                int rows = ps.executeUpdate();
                if (rows > 0) System.out.println("[OK] Student updated successfully!");
                else          System.out.println("[!] No student found with that Roll No.");

            } catch (SQLException e) {
                System.out.println("[ERROR] Update failed.");
                e.printStackTrace();
            }
        } else {
            System.out.println("[!] Nothing to update. No fields entered.");
        }
    }

    // -----------------------------------------------
    // 5. DELETE STUDENT
    // -----------------------------------------------
    private static void deleteStudent(Scanner sc) {
        System.out.println("\n--- Delete Student ---");
        System.out.print("Enter Roll No to delete: ");
        String rollNo = sc.nextLine().trim();

        System.out.print("Are you sure? This will delete all attendance & marks too. (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (!confirm.equals("yes")) {
            System.out.println("[!] Deletion cancelled.");
            return;
        }

        String sql = "DELETE FROM students WHERE roll_no = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("[OK] Student deleted successfully.");
            else          System.out.println("[!] No student found with that Roll No.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Deletion failed.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // MENU DISPLAY
    // -----------------------------------------------
    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("         STUDENT MANAGEMENT              ");
        System.out.println("==========================================");
        System.out.println("  1. Add New Student");
        System.out.println("  2. View All Students");
        System.out.println("  3. Search Student by Roll No");
        System.out.println("  4. Update Student Info");
        System.out.println("  5. Delete Student");
        System.out.println("  0. Back to Main Menu");
        System.out.println("------------------------------------------");
    }
}
