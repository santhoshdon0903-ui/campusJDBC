package campus;

import java.sql.*;
import java.util.*;
import java.io.*;

public class CampusManager {

    private static String url;
    private static String user;
    private static String pass;

    public static void main(String[] args) {
        loadDBConfig();

        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(url, user, pass);
                 Scanner sc = new Scanner(System.in)) {

                System.out.println("\n✅ Connected to MySQL Database: campus_jdbcdb\n");

                while (true) {
                    System.out.println("====== ANUDIP CAMPUS MANAGEMENT ======");
                    System.out.println("1. Register Student");
                    System.out.println("2. Update Student Marks");
                    System.out.println("3. Delete Student");
                    System.out.println("4. View All Students");
                    System.out.println("5. Sort by Name (A–Z)");
                    System.out.println("6. Sort by Marks (Descending)");
                    System.out.println("7. Search by Name");
                    System.out.println("8. Show Class Statistics");
                    System.out.println("9. Exit");
                    System.out.print("Enter your choice: ");

                    int choice = sc.nextInt();
                    sc.nextLine(); // consume newline

                    switch (choice) {
                        case 1:
                            registerStudent(conn, sc);
                            break;
                        case 2:
                            updateStudent(conn, sc);
                            break;
                        case 3:
                            deleteStudent(conn, sc);
                            break;
                        case 4:
                            viewStudents(conn, "SELECT * FROM students");
                            break;
                        case 5:
                            viewStudents(conn, "SELECT * FROM students ORDER BY name ASC");
                            break;
                        case 6:
                            viewStudents(conn, "SELECT * FROM students ORDER BY marks DESC");
                            break;
                        case 7:
                            searchStudentByName(conn, sc);
                            break;
                        case 8:
                            showStatistics(conn);
                            break;
                        case 9:
                            System.out.println("👋 Exiting... Goodbye!");
                            return;
                        default:
                            System.out.println("❌ Invalid choice! Try again.\n");
                            break;
                    }
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------- Load DB Config ----------
    private static void loadDBConfig() {
        try (InputStream input = CampusManager.class.getResourceAsStream("/db.properties")) {
            if (input == null)
                throw new RuntimeException("❌ db.properties not found!");
            Properties props = new Properties();
            props.load(input);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            pass = props.getProperty("db.pass");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }
    }

    // ---------- 1️⃣ Register ----------
    private static void registerStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Course: ");
        String course = sc.nextLine();
        System.out.print("Enter Marks: ");
        int marks = sc.nextInt();
        sc.nextLine();

        String sql = "INSERT INTO students (name, email, course, marks) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, course);
            ps.setInt(4, marks);
            int rows = ps.executeUpdate();
            System.out.println("✅ " + rows + " student(s) registered successfully!\n");
        }
    }

    // ---------- 2️⃣ Update ----------
    private static void updateStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter student email to update marks: ");
        String email = sc.nextLine();
        System.out.print("Enter new marks: ");
        int marks = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE students SET marks = ? WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, marks);
            ps.setString(2, email);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Marks updated successfully!\n");
            else
                System.out.println("⚠️ No student found with that email.\n");
        }
    }

    // ---------- 3️⃣ Delete ----------
    private static void deleteStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter student email to delete: ");
        String email = sc.nextLine();

        String sql = "DELETE FROM students WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println("✅ Student deleted successfully!\n");
            else
                System.out.println("⚠️ No student found with that email.\n");
        }
    }

    // ---------- 4️⃣ View / Sort ----------
    private static void viewStudents(Connection conn, String query) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n------------------------------------------------------");
            System.out.printf("%-5s %-20s %-25s %-15s %-5s%n",
                    "ID", "NAME", "EMAIL", "COURSE", "MARKS");
            System.out.println("------------------------------------------------------");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d %-20s %-25s %-15s %-5d%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("course"),
                        rs.getInt("marks"));
            }

            if (!hasData)
                System.out.println("⚠️ No records found!");
            System.out.println("------------------------------------------------------\n");
        }
    }

    // ---------- 5️⃣ Search by Name ----------
    private static void searchStudentByName(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter name keyword to search: ");
        String keyword = sc.nextLine();

        String sql = "SELECT * FROM students WHERE name LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n🔍 Search Results for '" + keyword + "'");
                System.out.println("------------------------------------------------------");
                System.out.printf("%-5s %-20s %-25s %-15s %-5s%n",
                        "ID", "NAME", "EMAIL", "COURSE", "MARKS");
                System.out.println("------------------------------------------------------");

                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-5d %-20s %-25s %-15s %-5d%n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("course"),
                            rs.getInt("marks"));
                }

                if (!found)
                    System.out.println("⚠️ No student found matching the keyword!");
                System.out.println("------------------------------------------------------\n");
            }
        }
    }

    // ---------- 6️⃣ Statistics ----------
    private static void showStatistics(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, AVG(marks) AS avg_marks, MAX(marks) AS top, MIN(marks) AS low FROM students";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("\n===== 📊 CLASS STATISTICS =====");
                System.out.println("Total Students  : " + rs.getInt("total"));
                System.out.println("Average Marks   : " + rs.getDouble("avg_marks"));
                System.out.println("Highest Marks   : " + rs.getInt("top"));
                System.out.println("Lowest Marks    : " + rs.getInt("low"));
                System.out.println("==============================\n");
            }
        }
    }
}
