import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * AttendanceManager.java
 * Member 3 - Attendance Module
 * -----------------------------------------------
 * Handles:
 *   1. Mark attendance for today
 *   2. View attendance by date
 *   3. View attendance of a student
 *   4. View defaulters list (below 75%)
 *   5. Edit attendance record
 */
public class AttendanceManager {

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
                case 1: markAttendance(sc);         break;
                case 2: viewByDate(sc);             break;
                case 3: viewStudentAttendance(sc);  break;
                case 4: viewDefaulters();           break;
                case 5: editAttendance(sc);         break;
                case 0: System.out.println("Returning to Main Menu..."); break;
                default: System.out.println("[!] Invalid choice.");
            }
        }
    }

    // -----------------------------------------------
    // 1. MARK ATTENDANCE FOR TODAY
    // -----------------------------------------------
    private static void markAttendance(Scanner sc) {
        String today = LocalDate.now().toString(); // yyyy-MM-dd

        System.out.println("\n--- Mark Attendance ---");
        System.out.println("Date: " + today);
        System.out.print("Use today's date? (yes / enter custom date yyyy-MM-dd): ");
        String input = sc.nextLine().trim();

        String date = input.equalsIgnoreCase("yes") || input.isEmpty() ? today : input;

        // Check if attendance already marked for this date
        if (isAttendanceAlreadyMarked(date)) {
            System.out.println("[!] Attendance already marked for " + date);
            System.out.print("    Do you want to re-mark? (yes/no): ");
            String redo = sc.nextLine().trim().toLowerCase();
            if (!redo.equals("yes")) return;

            // Delete existing records for that date
            deleteAttendanceByDate(date);
        }

        // Fetch all students
        String sql = "SELECT roll_no, name FROM students ORDER BY roll_no";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nEnter P for Present, A for Absent for each student:");
            System.out.println("----------------------------------------------------------");

            int total = 0, present = 0;

            while (rs.next()) {
                String rollNo = rs.getString("roll_no");
                String name   = rs.getString("name");

                System.out.printf("%-10s %-25s -> ", rollNo, name);
                String status = sc.nextLine().trim().toUpperCase();

                while (!status.equals("P") && !status.equals("A")) {
                    System.out.print("   [!] Enter P or A only: ");
                    status = sc.nextLine().trim().toUpperCase();
                }

                insertAttendance(rollNo, date, status);
                total++;
                if (status.equals("P")) present++;
            }

            System.out.println("----------------------------------------------------------");
            System.out.println("[OK] Attendance marked for " + date);
            System.out.println("     Present: " + present + " | Absent: " + (total - present) + " | Total: " + total);

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch students.");
            e.printStackTrace();
        }
    }

    // Helper - insert one attendance record
    private static void insertAttendance(String rollNo, String date, String status) {
        String sql = "INSERT INTO attendance (roll_no, date, status) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, date);
            ps.setString(3, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not save attendance for " + rollNo);
        }
    }

    // Helper - check if attendance already marked for a date
    private static boolean isAttendanceAlreadyMarked(String date) {
        String sql = "SELECT COUNT(*) FROM attendance WHERE date = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper - delete attendance for a date (for re-marking)
    private static void deleteAttendanceByDate(String date) {
        String sql = "DELETE FROM attendance WHERE date = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 2. VIEW ATTENDANCE BY DATE
    // -----------------------------------------------
    private static void viewByDate(Scanner sc) {
        System.out.println("\n--- View Attendance by Date ---");
        System.out.print("Enter date (yyyy-MM-dd) or 'today': ");
        String input = sc.nextLine().trim();
        String date = input.equalsIgnoreCase("today") ? LocalDate.now().toString() : input;

        String sql = "SELECT s.roll_no, s.name, a.status " +
                     "FROM students s LEFT JOIN attendance a " +
                     "ON s.roll_no = a.roll_no AND a.date = ? " +
                     "ORDER BY s.roll_no";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nAttendance for: " + date);
            System.out.println("------------------------------------------");
            System.out.printf("%-10s %-25s %-10s%n", "Roll No", "Name", "Status");
            System.out.println("------------------------------------------");

            int present = 0, absent = 0, notMarked = 0;

            while (rs.next()) {
                String status = rs.getString("status");
                String display;

                if (status == null) {
                    display = "NOT MARKED";
                    notMarked++;
                } else if (status.equals("P")) {
                    display = "Present";
                    present++;
                } else {
                    display = "Absent";
                    absent++;
                }

                System.out.printf("%-10s %-25s %-10s%n",
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        display);
            }

            System.out.println("------------------------------------------");
            System.out.println("Present: " + present + " | Absent: " + absent +
                               (notMarked > 0 ? " | Not Marked: " + notMarked : ""));

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch attendance.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 3. VIEW ATTENDANCE OF A SPECIFIC STUDENT
    // -----------------------------------------------
    private static void viewStudentAttendance(Scanner sc) {
        System.out.println("\n--- Student Attendance Report ---");
        System.out.print("Enter Roll No: ");
        String rollNo = sc.nextLine().trim();

        String sql = "SELECT date, status FROM attendance WHERE roll_no = ? ORDER BY date";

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
            System.out.println("------------------------------------------");
            System.out.printf("%-15s %-10s%n", "Date", "Status");
            System.out.println("------------------------------------------");

            int total = 0, present = 0;

            while (rs.next()) {
                String status = rs.getString("status");
                System.out.printf("%-15s %-10s%n",
                        rs.getString("date"),
                        status.equals("P") ? "Present" : "Absent");
                total++;
                if (status.equals("P")) present++;
            }

            System.out.println("------------------------------------------");

            if (total == 0) {
                System.out.println("[!] No attendance records found for this student.");
            } else {
                double pct = (present * 100.0) / total;
                System.out.printf("Total Classes: %d | Present: %d | Absent: %d%n",
                        total, present, (total - present));
                System.out.printf("Attendance %%  : %.2f%%%n", pct);
                if (pct < 75) {
                    System.out.println("*** DEFAULTER - Below 75% attendance! ***");
                } else {
                    System.out.println("Status: Regular");
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch attendance.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 4. VIEW DEFAULTERS LIST (below 75%)
    // -----------------------------------------------
    private static void viewDefaulters() {
        System.out.println("\n--- Defaulters List (Below 75% Attendance) ---");

        String sql = "SELECT s.roll_no, s.name, " +
                     "COUNT(a.id) AS total, " +
                     "SUM(CASE WHEN a.status = 'P' THEN 1 ELSE 0 END) AS present " +
                     "FROM students s " +
                     "LEFT JOIN attendance a ON s.roll_no = a.roll_no " +
                     "GROUP BY s.roll_no, s.name " +
                     "HAVING (present / total) * 100 < 75 OR total = 0 " +
                     "ORDER BY s.roll_no";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("----------------------------------------------------------");
            System.out.printf("%-10s %-25s %-10s %-10s %-10s%n",
                    "Roll No", "Name", "Total", "Present", "Percentage");
            System.out.println("----------------------------------------------------------");

            int count = 0;

            while (rs.next()) {
                int total   = rs.getInt("total");
                int present = rs.getInt("present");
                double pct  = total > 0 ? (present * 100.0) / total : 0;

                System.out.printf("%-10s %-25s %-10d %-10d %.2f%%%n",
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        total, present, pct);
                count++;
            }

            System.out.println("----------------------------------------------------------");

            if (count == 0) {
                System.out.println("[OK] No defaulters! All students have 75%+ attendance.");
            } else {
                System.out.println("Total defaulters: " + count);
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch defaulters.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 5. EDIT ATTENDANCE RECORD
    // -----------------------------------------------
    private static void editAttendance(Scanner sc) {
        System.out.println("\n--- Edit Attendance ---");
        System.out.print("Enter Roll No : ");
        String rollNo = sc.nextLine().trim();

        System.out.print("Enter Date (yyyy-MM-dd): ");
        String date = sc.nextLine().trim();

        System.out.print("New Status (P/A): ");
        String status = sc.nextLine().trim().toUpperCase();

        while (!status.equals("P") && !status.equals("A")) {
            System.out.print("[!] Enter P or A only: ");
            status = sc.nextLine().trim().toUpperCase();
        }

        String sql = "UPDATE attendance SET status = ? WHERE roll_no = ? AND date = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, rollNo);
            ps.setString(3, date);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("[OK] Attendance updated successfully.");
            else          System.out.println("[!] No record found for that Roll No and Date.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not update attendance.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // HELPER - get student name by roll no
    // -----------------------------------------------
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
        System.out.println("           ATTENDANCE MANAGER            ");
        System.out.println("==========================================");
        System.out.println("  1. Mark Attendance (Today / Any Date)");
        System.out.println("  2. View Attendance by Date");
        System.out.println("  3. View Attendance of a Student");
        System.out.println("  4. View Defaulters List (Below 75%)");
        System.out.println("  5. Edit Attendance Record");
        System.out.println("  0. Back to Main Menu");
        System.out.println("------------------------------------------");
    }
}
