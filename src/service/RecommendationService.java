/*
 * Project: Smart Library Management System
 * Developed By: Member 4 - [Student Name]
 * Module: Recommendation System and Analytics
 */
package service;

import database.DatabaseConnection;
import model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RecommendationService suggests books to students.
 *
 * Logic:
 *   1. Find the category the student has borrowed the most from.
 *   2. Recommend books in that category that the student hasn't read yet.
 *   3. If student has no history, show the most popular books overall.
 *
 * Demonstrates use of HashMap (via GROUP BY in SQL) and Streams thinking.
 */
public class RecommendationService {

    /**
     * Returns up to 5 book recommendations for a student.
     * Based on their most borrowed category.
     */
    public List<Book> getRecommendations(String studentId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Step 1: Find the category this student borrows the most
            PreparedStatement catPs = conn.prepareStatement(
                "SELECT b.category, COUNT(*) AS cnt"
                + " FROM issue_records ir"
                + " JOIN books b ON ir.book_id = b.book_id"
                + " WHERE ir.student_id = ?"
                + " GROUP BY b.category ORDER BY cnt DESC LIMIT 1");
            catPs.setString(1, studentId);
            ResultSet catRs = catPs.executeQuery();

            if (!catRs.next()) {
                // No borrowing history — return popular books
                return getPopularBooks();
            }

            String favoriteCategory = catRs.getString("category");

            // Step 2: Get books in that category the student hasn't read
            PreparedStatement recPs = conn.prepareStatement(
                "SELECT * FROM books"
                + " WHERE category = ?"
                + " AND book_id NOT IN ("
                + "   SELECT book_id FROM issue_records WHERE student_id = ?"
                + " )"
                + " ORDER BY times_borrowed DESC LIMIT 5");
            recPs.setString(1, favoriteCategory);
            recPs.setString(2, studentId);
            ResultSet recRs = recPs.executeQuery();

            List<Book> recommendations = new ArrayList<>();
            while (recRs.next()) recommendations.add(mapBook(recRs));

            // If nothing found in favorite category, fall back to popular books
            return recommendations.isEmpty() ? getPopularBooks() : recommendations;

        } catch (SQLException e) {
            System.out.println("  Error getting recommendations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Returns the top 5 most borrowed books that are currently available.
     */
    public List<Book> getPopularBooks() {
        List<Book> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books WHERE available_copies > 0 ORDER BY times_borrowed DESC LIMIT 5");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching popular books: " + e.getMessage());
        }
        return list;
    }

    // ── Helper: maps ResultSet row to Book ───────────────────────
    private Book mapBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("book_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getString("category"),
            rs.getInt("total_copies"),
            rs.getInt("available_copies"),
            rs.getInt("times_borrowed")
        );
    }
}
