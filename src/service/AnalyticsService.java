/*
 * Project: Smart Library Management System
 * Developed By: Member 4 - [Student Name]
 * Module: Analytics Dashboard
 */
package service;

import database.DatabaseConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AnalyticsService computes all statistics shown on the Analytics Dashboard.
 * Returns a single Map so the calling code doesn't need 8 separate method calls.
 *
 * Keys in the returned map:
 *   totalBooks, availableBooks, issuedBooks, reservedBooks,
 *   totalStudents, overdueBooks, totalPendingFines, mostBorrowedBook
 */
public class AnalyticsService {

    /**
     * Runs all analytics queries and returns results as a map.
     * LinkedHashMap preserves insertion order (important for display).
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Total number of book copies in the library
            stats.put("totalBooks",       queryLong(conn,
                "SELECT COALESCE(SUM(total_copies), 0) FROM books"));

            // Total available (not currently issued) copies
            stats.put("availableBooks",   queryLong(conn,
                "SELECT COALESCE(SUM(available_copies), 0) FROM books"));

            // Currently issued (not returned) books
            stats.put("issuedBooks",      queryLong(conn,
                "SELECT COUNT(*) FROM issue_records WHERE status IN ('ISSUED','OVERDUE')"));

            // Books in reservation waiting queue
            stats.put("reservedBooks",    queryLong(conn,
                "SELECT COUNT(*) FROM reservations WHERE status = 'WAITING'"));

            // Total registered students
            stats.put("totalStudents",    queryLong(conn,
                "SELECT COUNT(*) FROM students"));

            // Overdue books (past due date, not returned)
            stats.put("overdueBooks",     queryLong(conn,
                "SELECT COUNT(*) FROM issue_records WHERE status = 'OVERDUE'"
                + " OR (status = 'ISSUED' AND due_date < CURDATE())"));

            // Total unpaid fine amount
            stats.put("totalPendingFines", queryDouble(conn,
                "SELECT COALESCE(SUM(fine_amount), 0) FROM fine_payments WHERE paid = false"));

            // Most borrowed book title
            stats.put("mostBorrowedBook",  queryString(conn,
                "SELECT title FROM books ORDER BY times_borrowed DESC LIMIT 1"));

        } catch (SQLException e) {
            System.out.println("  Error fetching analytics: " + e.getMessage());
        }
        return stats;
    }

    // ── Private query helpers ─────────────────────────────────────

    private long queryLong(Connection conn, String sql) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getLong(1) : 0L;
    }

    private double queryDouble(Connection conn, String sql) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getDouble(1) : 0.0;
    }

    private String queryString(Connection conn, String sql) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString(1) : "N/A";
    }
}
