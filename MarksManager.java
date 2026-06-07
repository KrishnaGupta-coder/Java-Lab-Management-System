import java.sql.*;
import java.util.Scanner;

/**
 * MarksManager.java
 * Member 5 - Marks, Grades & Reports Module
 * -----------------------------------------------
 * Handles:
 *   1. Enter marks for a practical
 *   2. View marks of a student
 *   3. View class performance (all students)
 *   4. Top performers list
 *   5. Full report of a student
 *   6. View Reports Menu
 */
public class MarksManager {

    public static void menu(Scanner sc) {
        int choice = -1;

        while (choice != 0) {
            printMarksMenu();
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1: enterMarks(sc);           break;
                case 2: viewStudentMarks(sc);     break;
                case 3: viewClassPerformance();   break;
                case 4: viewTopPerformers(sc);    break;
                case 0: System.out.println("Returning to Main Menu..."); break;
                default: System.out.println("[!] Invalid choice.");
            }
        }
    }

    public static void viewReports(Scanner sc) {
        int choice = -1;

        while (choice != 0) {
            printReportsMenu();
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1: fullStudentReport(sc);     break;
                case 2: viewClassPerformance();    break;
                case 3: viewTopPerformers(sc);     break;
                case 4: viewDefaultersReport();    break;
                case 5: exportReportToFile(sc);    break;
                case 0: System.out.println("Returning to Main Menu..."); break;
                default: System.out.println("[!] Invalid choice.");
            }
        }
    }

    // -----------------------------------------------
    // 1. ENTER MARKS FOR A PRACTICAL
    // -----------------------------------------------
    private static void enterMarks(Scanner sc) {
        System.out.println("\n--- Enter Marks ---");

        PracticalManager.viewAllPracticals();
        System.out.print("\nEnter Practical ID: ");
        int practicalId;
        try {
            practicalId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid Practical ID.");
            return;
        }

        // Get max marks for this practical
        int maxMarks = getMaxMarks(practicalId);
        if (maxMarks == -1) {
            System.out.println("[!] No practical found with ID: " + practicalId);
            return;
        }

        System.out.println("Max marks for this practical: " + maxMarks);
        System.out.println("Enter marks for each student (press Enter to skip):");
        System.out.println("----------------------------------------------------------");

        String sql = "SELECT s.roll_no, s.name, sub.marks_obtained, sub.submitted " +
                     "FROM students s " +
                     "LEFT JOIN submissions sub " +
                     "ON s.roll_no = sub.roll_no AND sub.practical_id = ? " +
                     "ORDER BY s.roll_no";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, practicalId);
            ResultSet rs = ps.executeQuery();

            int updated = 0;

            while (rs.next()) {
                String rollNo  = rs.getString("roll_no");
                String name    = rs.getString("name");
                int currMarks  = rs.getInt("marks_obtained");

                System.out.printf("%-10s %-25s [Current: %d/%d] -> ",
                        rollNo, name, currMarks, maxMarks);
                String input = sc.nextLine().trim();

                if (!input.isEmpty()) {
                    try {
                        int marks = Integer.parseInt(input);
                        if (marks < 0 || marks > maxMarks) {
                            System.out.println("   [!] Marks must be between 0 and " + maxMarks + ". Skipping.");
                        } else {
                            updateMarks(rollNo, practicalId, marks);
                            updated++;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("   [!] Invalid number. Skipping.");
                    }
                }
            }

            System.out.println("----------------------------------------------------------");
            System.out.println("[OK] Marks updated for " + updated + " student(s).");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch students.");
            e.printStackTrace();
        }
    }

    // Helper - update marks for a student in a practical
    private static void updateMarks(String rollNo, int practicalId, int marks) {
        String sql = "UPDATE submissions SET marks_obtained = ?, submitted = 'Y' " +
                     "WHERE roll_no = ? AND practical_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, marks);
            ps.setString(2, rollNo);
            ps.setInt(3, practicalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not update marks for " + rollNo);
        }
    }

    // Helper - get max marks for a practical
    private static int getMaxMarks(int practicalId) {
        String sql = "SELECT max_marks FROM practicals WHERE practical_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, practicalId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("max_marks");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // -----------------------------------------------
    // 2. VIEW MARKS OF A STUDENT
    // -----------------------------------------------
    private static void viewStudentMarks(Scanner sc) {
        System.out.println("\n--- Student Marks ---");
        System.out.print("Enter Roll No: ");
        String rollNo = sc.nextLine().trim();

        String name = getStudentName(rollNo);
        if (name == null) {
            System.out.println("[!] No student found with Roll No: " + rollNo);
            return;
        }

        String sql = "SELECT p.practical_id, p.title, p.max_marks, " +
                     "sub.marks_obtained, sub.submitted " +
                     "FROM practicals p " +
                     "LEFT JOIN submissions sub " +
                     "ON p.practical_id = sub.practical_id AND sub.roll_no = ? " +
                     "ORDER BY p.practical_id";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nStudent: " + name + " (" + rollNo + ")");
            System.out.println("------------------------------------------------------------------");
            System.out.printf("%-5s %-30s %-10s %-10s %-10s%n",
                    "ID", "Practical", "Max", "Obtained", "Grade");
            System.out.println("------------------------------------------------------------------");

            int totalMax = 0, totalObtained = 0, count = 0;

            while (rs.next()) {
                int maxM   = rs.getInt("max_marks");
                int obtM   = rs.getInt("marks_obtained");
                String sub = rs.getString("submitted");
                String grade = (sub != null && sub.equals("Y")) ? calcGrade(obtM, maxM) : "-";

                System.out.printf("%-5d %-30s %-10d %-10d %-10s%n",
                        rs.getInt("practical_id"),
                        rs.getString("title"),
                        maxM, obtM, grade);

                totalMax += maxM;
                totalObtained += obtM;
                count++;
            }

            System.out.println("------------------------------------------------------------------");

            if (count > 0) {
                double pct = (totalObtained * 100.0) / totalMax;
                System.out.printf("Total  : %d / %d%n", totalObtained, totalMax);
                System.out.printf("Percent: %.2f%%%n", pct);
                System.out.println("Grade  : " + calcGrade(totalObtained, totalMax));
            } else {
                System.out.println("[!] No marks records found.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch marks.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 3. VIEW CLASS PERFORMANCE (ALL STUDENTS)
    // -----------------------------------------------
    static void viewClassPerformance() {
        System.out.println("\n--- Class Performance ---");

        String sql = "SELECT s.roll_no, s.name, " +
                     "COALESCE(SUM(sub.marks_obtained), 0) AS total_obtained, " +
                     "COALESCE(SUM(p.max_marks), 0) AS total_max " +
                     "FROM students s " +
                     "LEFT JOIN submissions sub ON s.roll_no = sub.roll_no " +
                     "LEFT JOIN practicals p ON sub.practical_id = p.practical_id " +
                     "GROUP BY s.roll_no, s.name " +
                     "ORDER BY total_obtained DESC";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("------------------------------------------------------------------");
            System.out.printf("%-5s %-10s %-25s %-10s %-12s %-8s%n",
                    "Rank", "Roll No", "Name", "Marks", "Percentage", "Grade");
            System.out.println("------------------------------------------------------------------");

            int rank = 1;
            while (rs.next()) {
                int obtained = rs.getInt("total_obtained");
                int max      = rs.getInt("total_max");
                double pct   = max > 0 ? (obtained * 100.0) / max : 0;
                String grade = max > 0 ? calcGrade(obtained, max) : "-";

                System.out.printf("%-5d %-10s %-25s %-10s %-12s %-8s%n",
                        rank++,
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        obtained + "/" + max,
                        String.format("%.2f%%", pct),
                        grade);
            }

            System.out.println("------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch class performance.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 4. TOP PERFORMERS
    // -----------------------------------------------
    private static void viewTopPerformers(Scanner sc) {
        System.out.println("\n--- Top Performers ---");
        System.out.print("Show top how many students? (e.g. 5): ");
        int topN = 5;
        try {
            topN = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid input. Showing top 5.");
        }

        String sql = "SELECT s.roll_no, s.name, " +
                     "COALESCE(SUM(sub.marks_obtained), 0) AS total_obtained, " +
                     "COALESCE(SUM(p.max_marks), 0) AS total_max " +
                     "FROM students s " +
                     "LEFT JOIN submissions sub ON s.roll_no = sub.roll_no " +
                     "LEFT JOIN practicals p ON sub.practical_id = p.practical_id " +
                     "GROUP BY s.roll_no, s.name " +
                     "ORDER BY total_obtained DESC " +
                     "LIMIT ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, topN);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nTop " + topN + " Students:");
            System.out.println("----------------------------------------------------");
            System.out.printf("%-5s %-10s %-25s %-12s %-8s%n",
                    "Rank", "Roll No", "Name", "Percentage", "Grade");
            System.out.println("----------------------------------------------------");

            int rank = 1;
            while (rs.next()) {
                int obtained = rs.getInt("total_obtained");
                int max      = rs.getInt("total_max");
                double pct   = max > 0 ? (obtained * 100.0) / max : 0;

                System.out.printf("%-5d %-10s %-25s %-12s %-8s%n",
                        rank++,
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        String.format("%.2f%%", pct),
                        max > 0 ? calcGrade(obtained, max) : "-");
            }

            System.out.println("----------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch top performers.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 5. FULL STUDENT REPORT (attendance + marks)
    // -----------------------------------------------
    static void fullStudentReport(Scanner sc) {
        System.out.println("\n--- Full Student Report ---");
        System.out.print("Enter Roll No: ");
        String rollNo = sc.nextLine().trim();

        String name = getStudentName(rollNo);
        if (name == null) {
            System.out.println("[!] No student found with Roll No: " + rollNo);
            return;
        }

        System.out.println("\n##########################################################");
        System.out.println("              STUDENT REPORT CARD                        ");
        System.out.println("##########################################################");
        System.out.println("  Name    : " + name);
        System.out.println("  Roll No : " + rollNo);

        // Attendance summary
        String attSql = "SELECT COUNT(*) AS total, " +
                        "SUM(CASE WHEN status='P' THEN 1 ELSE 0 END) AS present " +
                        "FROM attendance WHERE roll_no = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(attSql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int total   = rs.getInt("total");
                int present = rs.getInt("present");
                double pct  = total > 0 ? (present * 100.0) / total : 0;
                System.out.println("----------------------------------------------------------");
                System.out.println("  ATTENDANCE");
                System.out.printf("  Classes: %d | Present: %d | Absent: %d | %.2f%%%n",
                        total, present, (total - present), pct);
                if (pct < 75 && total > 0) System.out.println("  *** DEFAULTER ***");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch attendance.");
        }

        // Marks summary
        String marksSql = "SELECT p.title, p.max_marks, sub.marks_obtained, sub.submitted " +
                          "FROM practicals p " +
                          "LEFT JOIN submissions sub " +
                          "ON p.practical_id = sub.practical_id AND sub.roll_no = ? " +
                          "ORDER BY p.practical_id";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(marksSql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            System.out.println("----------------------------------------------------------");
            System.out.println("  PRACTICAL MARKS");
            System.out.printf("  %-30s %-10s %-10s %-8s%n",
                    "Practical", "Max", "Obtained", "Grade");
            System.out.println("  --------------------------------------------------");

            int totalMax = 0, totalObt = 0;

            while (rs.next()) {
                int maxM  = rs.getInt("max_marks");
                int obtM  = rs.getInt("marks_obtained");
                String sub = rs.getString("submitted");
                String grade = (sub != null && sub.equals("Y")) ? calcGrade(obtM, maxM) : "N/A";

                System.out.printf("  %-30s %-10d %-10d %-8s%n",
                        rs.getString("title"), maxM, obtM, grade);
                totalMax += maxM;
                totalObt += obtM;
            }

            System.out.println("  --------------------------------------------------");
            double pct = totalMax > 0 ? (totalObt * 100.0) / totalMax : 0;
            System.out.printf("  TOTAL : %d / %d  |  %.2f%%  |  %s%n",
                    totalObt, totalMax, pct,
                    totalMax > 0 ? calcGrade(totalObt, totalMax) : "-");

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not fetch marks.");
        }

        System.out.println("##########################################################");
    }

    // -----------------------------------------------
    // 6. DEFAULTERS REPORT (attendance + marks both)
    // -----------------------------------------------
    private static void viewDefaultersReport() {
        System.out.println("\n--- Combined Defaulters Report ---");
        System.out.println("(Students below 75% attendance OR below 40% marks)\n");

        String sql = "SELECT s.roll_no, s.name, " +
                     "COUNT(DISTINCT a.id) AS att_total, " +
                     "SUM(CASE WHEN a.status='P' THEN 1 ELSE 0 END) AS att_present, " +
                     "COALESCE(SUM(sub.marks_obtained),0) AS marks_obt, " +
                     "COALESCE(SUM(p.max_marks),0) AS marks_max " +
                     "FROM students s " +
                     "LEFT JOIN attendance a ON s.roll_no = a.roll_no " +
                     "LEFT JOIN submissions sub ON s.roll_no = sub.roll_no " +
                     "LEFT JOIN practicals p ON sub.practical_id = p.practical_id " +
                     "GROUP BY s.roll_no, s.name";

        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("------------------------------------------------------------------");
            System.out.printf("%-10s %-20s %-12s %-12s %-10s%n",
                    "Roll No", "Name", "Att %", "Marks %", "Issues");
            System.out.println("------------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                int attTotal   = rs.getInt("att_total");
                int attPresent = rs.getInt("att_present");
                int marksObt   = rs.getInt("marks_obt");
                int marksMax   = rs.getInt("marks_max");

                double attPct   = attTotal > 0   ? (attPresent * 100.0) / attTotal   : 0;
                double marksPct = marksMax > 0   ? (marksObt   * 100.0) / marksMax   : 0;

                boolean attDefault   = attPct   < 75 && attTotal   > 0;
                boolean marksDefault = marksPct < 40 && marksMax   > 0;

                if (attDefault || marksDefault) {
                    String issues = (attDefault ? "Low Att " : "") +
                                    (marksDefault ? "Low Marks" : "");
                    System.out.printf("%-10s %-20s %-12s %-12s %-10s%n",
                            rs.getString("roll_no"),
                            rs.getString("name"),
                            String.format("%.1f%%", attPct),
                            String.format("%.1f%%", marksPct),
                            issues.trim());
                    count++;
                }
            }

            System.out.println("------------------------------------------------------------------");
            if (count == 0) System.out.println("[OK] No defaulters found!");
            else            System.out.println("Total defaulters: " + count);

        } catch (SQLException e) {
            System.out.println("[ERROR] Could not generate defaulters report.");
            e.printStackTrace();
        }
    }

    // -----------------------------------------------
    // 7. EXPORT STUDENT REPORT TO .TXT FILE
    // -----------------------------------------------
    private static void exportReportToFile(Scanner sc) {
        System.out.println("\n--- Export Report to File ---");
        System.out.print("Enter Roll No (or 'all' for all students): ");
        String input = sc.nextLine().trim();

        String fileName = "report_" + input + "_" +
                java.time.LocalDate.now().toString() + ".txt";

        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.FileWriter(fileName))) {

            if (input.equalsIgnoreCase("all")) {
                // Export all students
                String sql = "SELECT roll_no FROM students ORDER BY roll_no";
                try (Statement st = DBConnection.getConnection().createStatement();
                     ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        writeStudentReport(rs.getString("roll_no"), writer);
                        writer.println("\n");
                    }
                }
            } else {
                writeStudentReport(input, writer);
            }

            System.out.println("[OK] Report saved to: " + fileName);

        } catch (Exception e) {
            System.out.println("[ERROR] Could not export report.");
            e.printStackTrace();
        }
    }

    // Helper - write a student report to a PrintWriter
    private static void writeStudentReport(String rollNo, java.io.PrintWriter writer) {
        String name = getStudentName(rollNo);
        if (name == null) return;

        writer.println("==========================================================");
        writer.println("  STUDENT REPORT - " + name + " (" + rollNo + ")");
        writer.println("==========================================================");

        // Attendance
        String attSql = "SELECT COUNT(*) AS total, " +
                        "SUM(CASE WHEN status='P' THEN 1 ELSE 0 END) AS present " +
                        "FROM attendance WHERE roll_no = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(attSql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int t = rs.getInt("total"), p = rs.getInt("present");
                double pct = t > 0 ? (p * 100.0) / t : 0;
                writer.printf("  Attendance: %d/%d (%.2f%%)%n", p, t, pct);
            }
        } catch (SQLException e) { writer.println("  Attendance: Error"); }

        // Marks
        String marksSql = "SELECT p.title, p.max_marks, sub.marks_obtained " +
                          "FROM practicals p LEFT JOIN submissions sub " +
                          "ON p.practical_id = sub.practical_id AND sub.roll_no = ? " +
                          "ORDER BY p.practical_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(marksSql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();
            writer.println("----------------------------------------------------------");
            writer.printf("  %-30s %-8s %-8s%n", "Practical", "Max", "Marks");
            int tMax = 0, tObt = 0;
            while (rs.next()) {
                int mx = rs.getInt("max_marks"), ob = rs.getInt("marks_obtained");
                writer.printf("  %-30s %-8d %-8d%n", rs.getString("title"), mx, ob);
                tMax += mx; tObt += ob;
            }
            double pct = tMax > 0 ? (tObt * 100.0) / tMax : 0;
            writer.println("----------------------------------------------------------");
            writer.printf("  TOTAL: %d/%d  %.2f%%  Grade: %s%n",
                    tObt, tMax, pct, tMax > 0 ? calcGrade(tObt, tMax) : "-");
        } catch (SQLException e) { writer.println("  Marks: Error"); }
    }

    // -----------------------------------------------
    // GRADE CALCULATOR
    // -----------------------------------------------
    static String calcGrade(int obtained, int max) {
        if (max == 0) return "-";
        double pct = (obtained * 100.0) / max;
        if (pct >= 90) return "O";   // Outstanding
        if (pct >= 75) return "A";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";                  // Fail
    }

    // -----------------------------------------------
    // HELPER - get student name
    // -----------------------------------------------
    private static String getStudentName(String rollNo) {
        String sql = "SELECT name FROM students WHERE roll_no = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("name");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // -----------------------------------------------
    // MENU DISPLAYS
    // -----------------------------------------------
    private static void printMarksMenu() {
        System.out.println("\n==========================================");
        System.out.println("           MARKS & GRADES                ");
        System.out.println("==========================================");
        System.out.println("  1. Enter Marks for a Practical");
        System.out.println("  2. View Marks of a Student");
        System.out.println("  3. View Class Performance");
        System.out.println("  4. Top Performers List");
        System.out.println("  0. Back to Main Menu");
        System.out.println("------------------------------------------");
    }

    private static void printReportsMenu() {
        System.out.println("\n==========================================");
        System.out.println("              REPORTS                    ");
        System.out.println("==========================================");
        System.out.println("  1. Full Report of a Student");
        System.out.println("  2. Class Performance Summary");
        System.out.println("  3. Top Performers");
        System.out.println("  4. Defaulters Report (Att + Marks)");
        System.out.println("  5. Export Report to .txt File");
        System.out.println("  0. Back to Main Menu");
        System.out.println("------------------------------------------");
    }
}
