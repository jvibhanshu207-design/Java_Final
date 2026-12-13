/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package service;

import database.DatabaseConnection;
import model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationService manages the FIFO waiting queue for books.
 *
 * When a book is unavailable:
 *   - Student reserves it → added to queue (WAITING status).
 *   - When someone returns that book → first WAITING reservation is FULFILLED.
 *   - Student can cancel their WAITING reservation.
 *
 * FIFO order is maintained by reserved_at timestamp (oldest reservation first).
 */
public class ReservationService {

    // ════════════════════════════════
    //  RESERVE A BOOK
    // ════════════════════════════════

    /**
     * Adds a student to the waiting queue for a book.
     * Prevents duplicate reservations (same student + same book + WAITING).
     */
    public boolean reserveBook(String studentId, String bookId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check if student already has a waiting reservation for this book
            PreparedStatement chk = conn.prepareStatement(
                "SELECT COUNT(*) FROM reservations WHERE student_id = ? AND book_id = ? AND status = 'WAITING'");
            chk.setString(1, studentId);
            chk.setString(2, bookId);
            ResultSet r = chk.executeQuery();
            r.next();
            if (r.getInt(1) > 0) {
                System.out.println("  You already have a waiting reservation for this book.");
                return false;
            }

            String resId = generateReservationId(conn);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO reservations (reservation_id, student_id, book_id, reserved_at, status)"
                + " VALUES (?, ?, ?, NOW(), 'WAITING')");
            ps.setString(1, resId);
            ps.setString(2, studentId);
            ps.setString(3, bookId);
            ps.executeUpdate();

            System.out.println("  Reservation created: " + resId);
            System.out.println("  You will be notified when the book becomes available.");
            return true;

        } catch (SQLException e) {
            System.out.println("  Error creating reservation: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════
    //  CANCEL RESERVATION
    // ════════════════════════════════

    /**
     * Cancels a WAITING reservation by its ID.
     */
    public boolean cancelReservation(String reservationId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE reservations SET status = 'CANCELLED' WHERE reservation_id = ? AND status = 'WAITING'");
            ps.setString(1, reservationId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  Reservation not found or already fulfilled/cancelled.");
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("  Error cancelling reservation: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════
    //  PROCESS NEXT RESERVATION (FIFO)
    // ════════════════════════════════

    /**
     * Called by IssueService.returnBook() after a book is returned.
     * Finds the OLDEST WAITING reservation for that book and marks it FULFILLED.
     * This notifies the next student in the queue.
     */
    public void processNextReservation(String bookId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Get the oldest WAITING reservation (FIFO = smallest reserved_at)
            PreparedStatement ps = conn.prepareStatement(
                "SELECT reservation_id, student_id FROM reservations"
                + " WHERE book_id = ? AND status = 'WAITING' ORDER BY reserved_at ASC LIMIT 1");
            ps.setString(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String resId     = rs.getString("reservation_id");
                String studentId = rs.getString("student_id");

                // Mark this reservation as FULFILLED
                PreparedStatement upd = conn.prepareStatement(
                    "UPDATE reservations SET status = 'FULFILLED' WHERE reservation_id = ?");
                upd.setString(1, resId);
                upd.executeUpdate();

                // Notification printed to console (in real app: could send email/SMS)
                System.out.println();
                System.out.println("  *** RESERVATION ALERT ***");
                System.out.println("  Book [" + bookId + "] is now available for student: " + studentId);
                System.out.println("  Reservation " + resId + " has been fulfilled.");
            }

        } catch (SQLException e) {
            System.out.println("  Error processing reservation: " + e.getMessage());
        }
    }

    // ════════════════════════════════
    //  QUERY METHODS
    // ════════════════════════════════

    /** Returns all reservations for a student, newest first. */
    public List<Reservation> getStudentReservations(String studentId) {
        List<Reservation> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM reservations WHERE student_id = ? ORDER BY reserved_at DESC");
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReservation(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching reservations: " + e.getMessage());
        }
        return list;
    }

    /** Returns the FIFO waiting list for a specific book. */
    public List<Reservation> getWaitingList(String bookId) {
        List<Reservation> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM reservations WHERE book_id = ? AND status = 'WAITING' ORDER BY reserved_at ASC");
            ps.setString(1, bookId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReservation(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching waiting list: " + e.getMessage());
        }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────

    /** Generates the next reservation ID: RES001, RES002, ... */
    private String generateReservationId(Connection conn) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM reservations");
        ResultSet rs = ps.executeQuery();
        rs.next();
        return "RES" + String.format("%03d", rs.getInt(1) + 1);
    }

    /** Maps a ResultSet row to a Reservation object. */
    private Reservation mapReservation(ResultSet rs) throws SQLException {
        return new Reservation(
            rs.getInt("id"),
            rs.getString("reservation_id"),
            rs.getString("student_id"),
            rs.getString("book_id"),
            rs.getTimestamp("reserved_at").toLocalDateTime(),
            rs.getString("status")
        );
    }
}
