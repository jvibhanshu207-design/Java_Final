/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package service;

import database.DatabaseConnection;
import model.IssueRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * IssueService handles issuing books to students and processing returns.
 *
 * Rules:
 *   - A student can borrow at most BORROW_LIMIT (3) books at a time.
 *   - Due date = issue date + 14 days.
 *   - On return, fines are automatically calculated if overdue.
 *   - On return, the next reservation for that book is fulfilled.
 *
 * Uses DB transactions (setAutoCommit) so that partial updates are rolled back on error.
 */
public class IssueService {

    public static final int BORROW_LIMIT = 3;   // max books a student can hold
    public static final int BORROW_DAYS  = 14;  // days before the book is due

    // ════════════════════════════════
    //  ISSUE A BOOK
    // ════════════════════════════════

    /**
     * Issues a book to a student.
     * Steps:
     *   1. Check student's current borrow count.
     *   2. Check book availability.
     *   3. Create issue_record.
     *   4. Decrement available_copies in books table.
     *   5. Increment books_issued in students table.
     */
    public boolean issueBook(String studentId, String bookId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // start transaction

            // 1. Check borrow limit
            PreparedStatement chkLimit = conn.prepareStatement(
                "SELECT books_issued FROM students WHERE student_id = ?");
            chkLimit.setString(1, studentId);
            ResultSet r1 = chkLimit.executeQuery();
            if (!r1.next()) {
                System.out.println("  Student not found: " + studentId);
                conn.rollback(); return false;
            }
            if (r1.getInt("books_issued") >= BORROW_LIMIT) {
                System.out.println("  Borrow limit reached (" + BORROW_LIMIT + " books). Return a book first.");
                conn.rollback(); return false;
            }

            // 2. Check book availability
            PreparedStatement chkBook = conn.prepareStatement(
                "SELECT available_copies FROM books WHERE book_id = ?");
            chkBook.setString(1, bookId);
            ResultSet r2 = chkBook.executeQuery();
            if (!r2.next()) {
                System.out.println("  Book not found: " + bookId);
                conn.rollback(); return false;
            }
            if (r2.getInt("available_copies") <= 0) {
                System.out.println("  Book is currently unavailable. You may reserve it instead.");
                conn.rollback(); return false;
            }

            // 3. Insert issue record
            String recordId = generateRecordId(conn);
            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO issue_records (record_id, student_id, book_id, issue_date, due_date, status)"
                + " VALUES (?, ?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'ISSUED')");
            ins.setString(1, recordId);
            ins.setString(2, studentId);
            ins.setString(3, bookId);
            ins.executeUpdate();

            // 4. Decrement available copies & increment times_borrowed
            PreparedStatement updBook = conn.prepareStatement(
                "UPDATE books SET available_copies = available_copies - 1,"
                + " times_borrowed = times_borrowed + 1 WHERE book_id = ?");
            updBook.setString(1, bookId);
            updBook.executeUpdate();

            // 5. Increment student's borrow count
            PreparedStatement updStu = conn.prepareStatement(
                "UPDATE students SET books_issued = books_issued + 1 WHERE student_id = ?");
            updStu.setString(1, studentId);
            updStu.executeUpdate();

            conn.commit(); // all steps succeeded — commit the transaction
            System.out.println("  Book issued successfully! Record ID: " + recordId);
            System.out.println("  Due Date: " + LocalDate.now().plusDays(BORROW_DAYS));
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("  Error issuing book: " + e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ex) { /* ignore */ }
        }
    }

    // ════════════════════════════════
    //  RETURN A BOOK
    // ════════════════════════════════

    /**
     * Processes a book return.
     * Steps:
     *   1. Find active issue record by record_id.
     *   2. Mark it as RETURNED with today's date.
     *   3. Increment book's available_copies.
     *   4. Decrement student's books_issued.
     *   5. Create a fine if the book was overdue.
     *   6. Fulfil next reservation if any.
     */
    public boolean returnBook(String recordId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Find the active issue record
            PreparedStatement find = conn.prepareStatement(
                "SELECT student_id, book_id FROM issue_records"
                + " WHERE record_id = ? AND status IN ('ISSUED','OVERDUE')");
            find.setString(1, recordId);
            ResultSet rs = find.executeQuery();
            if (!rs.next()) {
                System.out.println("  Record not found or already returned: " + recordId);
                conn.rollback(); return false;
            }
            String studentId = rs.getString("student_id");
            String bookId    = rs.getString("book_id");

            // 2. Mark as RETURNED
            PreparedStatement upd = conn.prepareStatement(
                "UPDATE issue_records SET return_date = CURDATE(), status = 'RETURNED' WHERE record_id = ?");
            upd.setString(1, recordId);
            upd.executeUpdate();

            // 3. Restore book copy
            PreparedStatement updBook = conn.prepareStatement(
                "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?");
            updBook.setString(1, bookId);
            updBook.executeUpdate();

            // 4. Reduce student's borrow count
            PreparedStatement updStu = conn.prepareStatement(
                "UPDATE students SET books_issued = books_issued - 1 WHERE student_id = ?");
            updStu.setString(1, studentId);
            updStu.executeUpdate();

            conn.commit(); // commit before calling other services

            // 5. Calculate fine if overdue (after commit, in separate operation)
            new FineService().createFineIfOverdue(recordId);

            // 6. Process next reservation for this book
            new ReservationService().processNextReservation(bookId);

            System.out.println("  Book returned successfully!");
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("  Error returning book: " + e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ex) { /* ignore */ }
        }
    }

    // ════════════════════════════════
    //  QUERY METHODS
    // ════════════════════════════════

    /** Returns full borrowing history for a student (all statuses). */
    public List<IssueRecord> getBorrowingHistory(String studentId) {
        return queryIssues("WHERE student_id = ? ORDER BY issue_date DESC", studentId);
    }

    /** Returns currently active issues (ISSUED or OVERDUE) for a student. */
    public List<IssueRecord> getCurrentIssues(String studentId) {
        return queryIssues("WHERE student_id = ? AND status IN ('ISSUED','OVERDUE')", studentId);
    }

    /** Returns ALL active issues across all students. */
    public List<IssueRecord> getAllActiveIssues() {
        return queryIssues("WHERE status IN ('ISSUED','OVERDUE') ORDER BY due_date ASC", null);
    }

    /** Returns ALL issue records (history). */
    public List<IssueRecord> getAllIssues() {
        return queryIssues("ORDER BY issue_date DESC", null);
    }

    /** Returns all overdue records. */
    public List<IssueRecord> getOverdueIssues() {
        return queryIssues(
            "WHERE status = 'OVERDUE' OR (status = 'ISSUED' AND due_date < CURDATE()) ORDER BY due_date ASC", null);
    }

    // ════════════════════════════════
    //  PRIVATE HELPERS
    // ════════════════════════════════

    /**
     * Generic query helper.
     * clause: SQL after FROM issue_records (WHERE clause / ORDER BY)
     * param: if not null, it is bound as the first ? in clause
     */
    private List<IssueRecord> queryIssues(String clause, String param) {
        List<IssueRecord> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM issue_records " + clause);
            if (param != null) ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapIssueRecord(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching issue records: " + e.getMessage());
        }
        return list;
    }

    /** Maps a ResultSet row to an IssueRecord object. */
    private IssueRecord mapIssueRecord(ResultSet rs) throws SQLException {
        Date retDate = rs.getDate("return_date");
        return new IssueRecord(
            rs.getInt("id"),
            rs.getString("record_id"),
            rs.getString("student_id"),
            rs.getString("book_id"),
            rs.getDate("issue_date").toLocalDate(),
            rs.getDate("due_date").toLocalDate(),
            retDate != null ? retDate.toLocalDate() : null,
            rs.getString("status")
        );
    }

    /**
     * Generates the next record ID in the sequence IR001, IR002, ...
     * Uses the current row count in issue_records.
     */
    public String generateRecordId(Connection conn) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM issue_records");
        ResultSet rs = ps.executeQuery();
        rs.next();
        return "IR" + String.format("%03d", rs.getInt(1) + 1);
    }
}
