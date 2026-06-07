import java.sql.*;
import java.util.Scanner;

/**
 * PracticalManager.java
 * Member 4 - Practical Tracker Module
 * -----------------------------------------------
 * Handles:
 *   1. Add new practical / experiment
 *   2. View all practicals
 *   3. Mark submission for a practical
 *   4. View pending submissions (who hasn't submitted)
 *   5. View submission status of a student
 *   6. Delete a practical
 */
public class PracticalManager {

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
                case 1: addPractical(sc);              break;
                case 2: viewAllPracticals();           break;
                case 3: markSubmission(sc);            break;
                case 4: viewPendingSubmissions(sc);    break;
                case 5: viewStudentSubmissions(sc);    break;
                case 6: deletePractical(sc);           break;
                case 0: System.out.println("Returning to Main Menu..."); break;
                default: System.out.println("[!] Invalid choice.");
            }
        }
    }

    // -----------------------------------------------
    // 1. ADD NEW PRACTICAL
    // -----------------------------------------------
    private static void addPractical(Scanner sc) {
        System.out.println("\n--- Add New Practical ---");

        System.out.print("Enter Practical Title : ");
        String title = sc.nextLine().trim();

        System.out.print("Enter Max Marks       : ");
        int maxMarks = 0;
        try {
            maxMarks = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid marks. Setting max marks to 10.");
            maxMarks = 10;
        }

        System.out.print("Enter Lab Date (yyyy-MM-dd) or press Enter for today: ");
        String dateInput = sc.nextLine().trim();
        String labDate = dateInput.isEmpty() ?
                java.time.LocalDate.now().toString() : dateInput;

        String sql = "INSERT INTO practicals (title, max_marks, lab_date) VALUES (?, ?, ?)";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setInt(2, maxMarks);
            ps.setString(3, labDate);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                System.out.println("[OK] Practical added! ID: " + newId);

                // Auto-create submission rows for all students (default: not submitted)
                autoCreateSubmissions(newId);
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not add practical.");
            e.printStackTrace();
        }
    }

    // Helper - auto create submission entries for all students when practical is added
    private static void autoCreateSubmissions(int practicalId) {
        String fetchStudents = "SELECT roll_no FROM students";
        String insertSub = "INSERT INTO submissions (roll_no, practical_id, submitted, marks_obtained) VALUES (?, ?, 'N', 0)";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(fetchStudents);
             PreparedStatement ps = DBConnection.getConnection().prepareStatement(insertSub)) {

            int count = 0;
            while (rs.next()) {
                ps.setString(1, rs.getString("roll_no"));
                ps.setInt(2, practicalId);
                ps.addBatch();
                count++;
            }
            ps.executeBatch();
            System.out.println("[OK] Submission records created for " + count + " students.");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not create submission records.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 2. VIEW ALL PRACTICALS
    // -----------------------------------------------
    static void viewAllPracticals() {
        System.out.println("\n--- All Practicals ---");
        String sql = "SELECT * FROM practicals ORDER BY practical_id";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("------------------------------------------------------------");
            System.out.printf("%-5s %-35s %-12s %-12s%n",
                    "ID", "Title", "Max Marks", "Lab Date");
            System.out.println("------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                System.out.printf("%-5d %-35s %-12d %-12s%n",
                        rs.getInt("practical_id"),
                        rs.getString("title"),
                        rs.getInt("max_marks"),
                        rs.getString("lab_date"));
                count++;
            }

            System.out.println("------------------------------------------------------------");
            if (count == 0) {
                System.out.println("[!] No practicals added yet. Add a practical first.");
            } else {
                System.out.println("Total practicals: " + count);
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch practicals.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 3. MARK SUBMISSION FOR A PRACTICAL
    // -----------------------------------------------
    private static void markSubmission(Scanner sc) {
        System.out.println("\n--- Mark Submission ---");

        viewAllPracticals();
        System.out.print("\nEnter Practical ID: ");
        int practicalId;
        try {
            practicalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid Practical ID.");
            return;
        }

        // Verify practical exists
        if (!practicalExists(practicalId)) {
            System.out.println("[!] No practical found with ID: " + practicalId);
            return;
        }

        // Fetch all students with their current submission status
        String sql = "SELECT s.roll_no, s.name, sub.submitted " +
                     "FROM students s " +
                     "LEFT JOIN submissions sub " +
                     "ON s.roll_no = sub.roll_no AND sub.practical_id = ? " +
                     "ORDER BY s.roll_no";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, practicalId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nMark submission — Enter Y (submitted) or N (not submitted):");
            System.out.println("Press Enter to keep current status unchanged.");
            System.out.println("----------------------------------------------------------");

            int updated = 0;

            while (rs.next()) {
                String rollNo  = rs.getString("roll_no");
                String name    = rs.getString("name");
                String current = rs.getString("submitted");
                if (current == null) current = "N";

                System.out.printf("%-10s %-25s [Current: %s] -> ",
                        rollNo, name, current.equals("Y") ? "Submitted" : "Pending");
                String input = sc.nextLine().trim().toUpperCase();

                if (input.equals("Y") || input.equals("N")) {
                    updateSubmissionStatus(rollNo, practicalId, input);
                    updated++;
                }
                // Empty input = skip / keep current
            }

            System.out.println("----------------------------------------------------------");
            System.out.println("[OK] Submission status updated for " + updated + " student(s).");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch students.");
            e.printStackTrace();
        }
    }

    // Helper - update submission status
    private static void updateSubmissionStatus(String rollNo, int practicalId, String status) {
        String sql = "UPDATE submissions SET submitted = ? WHERE roll_no = ? AND practical_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, rollNo);
            ps.setInt(3, practicalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not update submission for " + rollNo);
        }
    }

    // -----------------------------------------------
    // 4. VIEW PENDING SUBMISSIONS (who hasn't submitted)
    // -----------------------------------------------
    private static void viewPendingSubmissions(Scanner sc) {
        System.out.println("\n--- Pending Submissions ---");

        viewAllPracticals();
        System.out.print("\nEnter Practical ID (or 0 for ALL practicals): ");
        int practicalId;
        try {
            practicalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid input.");
            return;
        }

        String sql;
        PreparedStatement ps;

        try {
            if (practicalId == 0) {
                // Show all pending across all practicals
                sql = "SELECT s.roll_no, s.name, p.title, p.practical_id " +
                      "FROM submissions sub " +
                      "JOIN students s ON sub.roll_no = s.roll_no " +
                      "JOIN practicals p ON sub.practical_id = p.practical_id " +
                      "WHERE sub.submitted = 'N' " +
                      "ORDER BY p.practical_id, s.roll_no";
                ps = DBConnection.getConnection().prepareStatement(sql);
            } else {
                sql = "SELECT s.roll_no, s.name, p.title, p.practical_id " +
                      "FROM submissions sub " +
                      "JOIN students s ON sub.roll_no = s.roll_no " +
                      "JOIN practicals p ON sub.practical_id = p.practical_id " +
                      "WHERE sub.submitted = 'N' AND sub.practical_id = ? " +
                      "ORDER BY s.roll_no";
                ps = DBConnection.getConnection().prepareStatement(sql);
                ps.setInt(1, practicalId);
            }

            ResultSet rs = ps.executeQuery();

            System.out.println("\n----------------------------------------------------------");
            System.out.printf("%-10s %-25s %-35s%n", "Roll No", "Name", "Practical");
            System.out.println("----------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                System.out.printf("%-10s %-25s %-35s%n",
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        "P" + rs.getInt("practical_id") + ": " + rs.getString("title"));
                count++;
            }

            System.out.println("----------------------------------------------------------");
            if (count == 0) {
                System.out.println("[OK] No pending submissions! All students have submitted.");
            } else {
                System.out.println("Total pending: " + count);
            }

            ps.close();

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch pending submissions.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 5. VIEW SUBMISSION STATUS OF A STUDENT
    // -----------------------------------------------
    private static void viewStudentSubmissions(Scanner sc) {
        System.out.println("\n--- Student Submission Report ---");
        System.out.print("Enter Roll No: ");
        String rollNo = sc.nextLine().trim();

        String sql = "SELECT p.practical_id, p.title, p.max_marks, p.lab_date, " +
                     "sub.submitted, sub.marks_obtained " +
                     "FROM practicals p " +
                     "LEFT JOIN submissions sub " +
                     "ON p.practical_id = sub.practical_id AND sub.roll_no = ? " +
                     "ORDER BY p.practical_id";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            // Get student name
            String name = getStudentName(rollNo);
            if (name == null) {
                System.out.println("[!] No student found with Roll No: " + rollNo);
                return;
            }

            System.out.println("\nStudent : " + name + " (" + rollNo + ")");
            System.out.println("----------------------------------------------------------------------");
            System.out.printf("%-5s %-30s %-10s %-12s %-10s%n",
                    "ID", "Title", "Max", "Date", "Status");
            System.out.println("----------------------------------------------------------------------");

            int total = 0, submitted = 0;

            while (rs.next()) {
                String status = rs.getString("submitted");
                System.out.printf("%-5d %-30s %-10d %-12s %-10s%n",
                        rs.getInt("practical_id"),
                        rs.getString("title"),
                        rs.getInt("max_marks"),
                        rs.getString("lab_date"),
                        status != null && status.equals("Y") ? "Submitted" : "Pending");
                total++;
                if (status != null && status.equals("Y")) submitted++;
            }

            System.out.println("----------------------------------------------------------------------");
            System.out.println("Submitted: " + submitted + " / " + total);
            if (total - submitted > 0) {
                System.out.println("Pending  : " + (total - submitted) + " practical(s)");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch student submissions.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 6. DELETE A PRACTICAL
    // -----------------------------------------------
    private static void deletePractical(Scanner sc) {
        System.out.println("\n--- Delete Practical ---");
        viewAllPracticals();

        System.out.print("\nEnter Practical ID to delete: ");
        int practicalId;
        try {
            practicalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid ID.");
            return;
        }

        System.out.print("Are you sure? This will delete all submission records too. (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (!confirm.equals("yes")) {
            System.out.println("[!] Deletion cancelled.");
            return;
        }

        String sql = "DELETE FROM practicals WHERE practical_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, practicalId);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("[OK] Practical deleted successfully.");
            else          System.out.println("[!] No practical found with that ID.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not delete practical.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // HELPERS
    // -----------------------------------------------
    private static boolean practicalExists(int practicalId) {
        String sql = "SELECT COUNT(*) FROM practicals WHERE practical_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, practicalId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static String getStudentName(String rollNo) {
        String sql = "SELECT name FROM students WHERE roll_no = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("name");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // -----------------------------------------------
    // MENU DISPLAY
    // -----------------------------------------------
    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("          PRACTICAL TRACKER              ");
        System.out.println("==========================================");
        System.out.println("  1. Add New Practical / Experiment");
        System.out.println("  2. View All Practicals");
        System.out.println("  3. Mark Submission for a Practical");
        System.out.println("  4. View Pending Submissions");
        System.out.println("  5. View Submission Status of a Student");
        System.out.println("  6. Delete a Practical");
        System.out.println("  0. Back to Main Menu");
        System.out.println("------------------------------------------");
    }
}
