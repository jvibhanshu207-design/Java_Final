/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package service;

import database.DatabaseConnection;
import model.FineRecord;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * FineService handles automatic fine calculation and payment.
 *
 * Rules:
 *   - Borrowing period = 14 days (BORROW_DAYS in IssueService).
 *   - Fine = Rs. 5 per day overdue.
 *   - Fine is created when a book is returned late.
 *   - Fine can also be pre-created by the OverdueChecker background thread.
 */
public class FineService {

    public static final double FINE_PER_DAY = 5.0; // Rs. 5 per overdue day

    // ════════════════════════════════
    //  CREATE FINE (called on return)
    // ════════════════════════════════

    /**
     * Checks if the given issue record was returned late.
     * If yes, and no fine record exists yet, creates one in fine_payments.
     * This is called by IssueService.returnBook() and OverdueChecker.
     */
    public void createFineIfOverdue(String recordId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Get the return/due dates and student from the issue record
            PreparedStatement ps = conn.prepareStatement(
                "SELECT student_id, due_date, return_date FROM issue_records WHERE record_id = ?");
            ps.setString(1, recordId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return;

            String    studentId  = rs.getString("student_id");
            LocalDate dueDate    = rs.getDate("due_date").toLocalDate();
            Date      returnSql  = rs.getDate("return_date");

            // If not yet returned, compare with today; if returned, compare with return_date
            LocalDate compareDate = (returnSql != null)
                                  ? returnSql.toLocalDate()
                                  : LocalDate.now();

            long daysOverdue = ChronoUnit.DAYS.between(dueDate, compareDate);
            if (daysOverdue <= 0) return; // returned on time, no fine

            // Check if fine already exists for this record
            PreparedStatement chk = conn.prepareStatement(
                "SELECT COUNT(*) FROM fine_payments WHERE record_id = ?");
            chk.setString(1, recordId);
            ResultSet r2 = chk.executeQuery();
            r2.next();
            if (r2.getInt(1) > 0) return; // fine already created, skip

            // Create the fine record
            double fineAmount = daysOverdue * FINE_PER_DAY;
            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO fine_payments (record_id, student_id, days_overdue, fine_amount, paid)"
                + " VALUES (?, ?, ?, ?, false)");
            ins.setString(1, recordId);
            ins.setString(2, studentId);
            ins.setLong(3, daysOverdue);
            ins.setDouble(4, fineAmount);
            ins.executeUpdate();

            System.out.println("  Fine of Rs." + fineAmount + " applied for " + daysOverdue
                             + " overdue day(s).");

        } catch (SQLException e) {
            System.out.println("  Error creating fine: " + e.getMessage());
        }
    }

    // ════════════════════════════════
    //  VIEW / PAY FINES
    // ════════════════════════════════

    /**
     * Returns all unpaid fines for a specific student.
     */
    public List<FineRecord> getPendingFines(String studentId) {
        List<FineRecord> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM fine_payments WHERE student_id = ? AND paid = false ORDER BY id");
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapFineRecord(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching fines: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns all unpaid fines across all students.
     */
    public List<FineRecord> getAllPendingFines() {
        List<FineRecord> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM fine_payments WHERE paid = false ORDER BY student_id, id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapFineRecord(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching fines: " + e.getMessage());
        }
        return list;
    }

    /**
     * Marks a fine as paid by its ID.
     * Returns true if payment was recorded successfully.
     */
    public boolean payFine(int fineId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE fine_payments SET paid = true, paid_at = NOW() WHERE id = ? AND paid = false");
            ps.setInt(1, fineId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  Fine #" + fineId + " not found or already paid.");
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("  Error paying fine: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the total unpaid fine amount across all students.
     * Used in the Analytics Dashboard.
     */
    public double getTotalPendingFineAmount() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(fine_amount), 0) FROM fine_payments WHERE paid = false");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.out.println("  Error calculating total fines: " + e.getMessage());
        }
        return 0;
    }

    // ── Helper: maps a ResultSet row to a FineRecord ─────────────
    private FineRecord mapFineRecord(ResultSet rs) throws SQLException {
        Timestamp paidAt = rs.getTimestamp("paid_at");
        return new FineRecord(
            rs.getInt("id"),
            rs.getString("record_id"),
            rs.getString("student_id"),
            rs.getInt("days_overdue"),
            rs.getDouble("fine_amount"),
            rs.getBoolean("paid"),
            paidAt != null ? paidAt.toLocalDateTime() : null
        );
    }
}
