/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package service;

import database.DatabaseConnection;
import model.Librarian;
import model.Student;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserService manages both system users (Librarians) and Students.
 * All operations use PreparedStatements to prevent SQL injection.
 */
public class UserService {

    // ════════════════════════════════
    //  LIBRARIAN MANAGEMENT
    // ════════════════════════════════

    /**
     * Adds a new Librarian account to the users table.
     * Returns false if the username already exists.
     */
    public boolean addLibrarian(String username, String password) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check if username already exists
            PreparedStatement check = conn.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE username = ?");
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("  Username '" + username + "' already exists.");
                return false;
            }

            // Insert new librarian
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?, ?, 'LIBRARIAN')");
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("  Error adding librarian: " + e.getMessage());
            return false;
        }
    }

    /**
     * Removes a Librarian from the system by username.
     */
    public boolean removeLibrarian(String username) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM users WHERE username = ? AND role = 'LIBRARIAN'");
            ps.setString(1, username);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                System.out.println("  Librarian '" + username + "' not found.");
                return false;
            }
            return true;
        } catch (SQLException e) {
            System.out.println("  Error removing librarian: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns a list of all Librarians.
     */
    public List<User> getAllLibrarians() {
        List<User> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, username, password FROM users WHERE role = 'LIBRARIAN' ORDER BY username");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Librarian(rs.getInt("id"), rs.getString("username"), rs.getString("password")));
            }
        } catch (SQLException e) {
            System.out.println("  Error fetching librarians: " + e.getMessage());
        }
        return list;
    }

    // ════════════════════════════════
    //  STUDENT MANAGEMENT
    // ════════════════════════════════

    /**
     * Registers a new student.
     * Checks for duplicate student_id and email before inserting.
     */
    public boolean registerStudent(String studentId, String name,
                                   String email, String phone, String password) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check duplicate student_id
            PreparedStatement chkId = conn.prepareStatement(
                "SELECT COUNT(*) FROM students WHERE student_id = ?");
            chkId.setString(1, studentId);
            ResultSet r1 = chkId.executeQuery();
            r1.next();
            if (r1.getInt(1) > 0) {
                System.out.println("  Student ID '" + studentId + "' already exists.");
                return false;
            }

            // Check duplicate email
            PreparedStatement chkEmail = conn.prepareStatement(
                "SELECT COUNT(*) FROM students WHERE email = ?");
            chkEmail.setString(1, email);
            ResultSet r2 = chkEmail.executeQuery();
            r2.next();
            if (r2.getInt(1) > 0) {
                System.out.println("  Email '" + email + "' is already registered.");
                return false;
            }

            // Insert student
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (student_id, name, email, phone, password) VALUES (?,?,?,?,?)");
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, password);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("  Error registering student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates a student's name, email and phone.
     */
    public boolean updateStudent(String studentId, String name, String email, String phone) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE students SET name = ?, email = ?, phone = ? WHERE student_id = ?");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, studentId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  Student not found: " + studentId);
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("  Error updating student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Removes a student ONLY if they have no currently issued books.
     */
    public boolean removeStudent(String studentId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Safety check: cannot remove if books are still issued
            PreparedStatement chk = conn.prepareStatement(
                "SELECT books_issued FROM students WHERE student_id = ?");
            chk.setString(1, studentId);
            ResultSet rs = chk.executeQuery();
            if (!rs.next()) {
                System.out.println("  Student not found: " + studentId);
                return false;
            }
            if (rs.getInt("books_issued") > 0) {
                System.out.println("  Cannot remove student with active book issues. Ask them to return first.");
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM students WHERE student_id = ?");
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("  Error removing student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all registered students, newest first.
     */
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students ORDER BY registered_at DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapStudent(rs));
            }
        } catch (SQLException e) {
            System.out.println("  Error fetching students: " + e.getMessage());
        }
        return list;
    }

    /**
     * Searches students by student_id, name, or email (partial match).
     */
    public List<Student> searchStudent(String query) {
        List<Student> list = new ArrayList<>();
        String pattern = "%" + query + "%";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students WHERE student_id LIKE ? OR name LIKE ? OR email LIKE ?");
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapStudent(rs));
            }
        } catch (SQLException e) {
            System.out.println("  Error searching students: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns a single Student by student_id, or null if not found.
     */
    public Student getStudent(String studentId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students WHERE student_id = ?");
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapStudent(rs);
        } catch (SQLException e) {
            System.out.println("  Error fetching student: " + e.getMessage());
        }
        return null;
    }

    // ── Helper: maps a ResultSet row to a Student object ─────────
    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
            rs.getInt("id"),
            rs.getString("student_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            "",                          // don't expose password in listings
            rs.getInt("books_issued")
        );
    }
}
