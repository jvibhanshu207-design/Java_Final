/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package service;

import database.DatabaseConnection;
import model.Admin;
import model.Librarian;
import model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AuthService handles all login operations.
 * It queries the database to verify credentials for each user role.
 */
public class AuthService {

    /**
     * Verifies Admin credentials.
     * Returns an Admin object if credentials match, otherwise null.
     */
    public Admin loginAdmin(String username, String password) {
        String sql = "SELECT id, username, password FROM users "
                   + "WHERE username = ? AND password = ? AND role = 'ADMIN'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Admin(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
            }
        } catch (SQLException e) {
            System.out.println("  Login error: " + e.getMessage());
        }
        return null; // credentials did not match
    }

    /**
     * Verifies Librarian credentials.
     * Returns a Librarian object if match found, otherwise null.
     */
    public Librarian loginLibrarian(String username, String password) {
        String sql = "SELECT id, username, password FROM users "
                   + "WHERE username = ? AND password = ? AND role = 'LIBRARIAN'";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Librarian(rs.getInt("id"), rs.getString("username"), rs.getString("password"));
            }
        } catch (SQLException e) {
            System.out.println("  Login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Verifies Student credentials using student_id and password.
     * Returns a Student object if found, otherwise null.
     */
    public Student loginStudent(String studentId, String password) {
        String sql = "SELECT * FROM students WHERE student_id = ? AND password = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, studentId);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(
                    rs.getInt("id"),
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password"),
                    rs.getInt("books_issued")
                );
            }
        } catch (SQLException e) {
            System.out.println("  Login error: " + e.getMessage());
        }
        return null;
    }
}
