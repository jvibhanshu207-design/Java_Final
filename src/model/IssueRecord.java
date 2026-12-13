/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package model;

import java.time.LocalDate;

/**
 * Represents one book-issue transaction.
 * When a book is issued to a student, one IssueRecord is created.
 * When returned, return_date and status are updated.
 */
public class IssueRecord {

    private int       id;
    private String    recordId;    // e.g. IR001
    private String    studentId;
    private String    bookId;
    private LocalDate issueDate;
    private LocalDate dueDate;     // issue_date + 14 days
    private LocalDate returnDate;  // null until book is returned
    private String    status;      // ISSUED | RETURNED | OVERDUE

    public IssueRecord(int id, String recordId, String studentId, String bookId,
                       LocalDate issueDate, LocalDate dueDate,
                       LocalDate returnDate, String status) {
        this.id         = id;
        this.recordId   = recordId;
        this.studentId  = studentId;
        this.bookId     = bookId;
        this.issueDate  = issueDate;
        this.dueDate    = dueDate;
        this.returnDate = returnDate;
        this.status     = status;
    }

    // ── Getters ───────────────────────────────────────────────────
    public int       getId()         { return id; }
    public String    getRecordId()   { return recordId; }
    public String    getStudentId()  { return studentId; }
    public String    getBookId()     { return bookId; }
    public LocalDate getIssueDate()  { return issueDate; }
    public LocalDate getDueDate()    { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String    getStatus()     { return status; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)                    { this.id = id; }
    public void setRecordId(String r)            { this.recordId = r; }
    public void setStudentId(String s)           { this.studentId = s; }
    public void setBookId(String b)              { this.bookId = b; }
    public void setIssueDate(LocalDate d)        { this.issueDate = d; }
    public void setDueDate(LocalDate d)          { this.dueDate = d; }
    public void setReturnDate(LocalDate d)       { this.returnDate = d; }
    public void setStatus(String s)              { this.status = s; }

    /**
     * Returns true if the book is overdue (not yet returned and past due date).
     */
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    @Override
    public String toString() {
        return recordId + " | " + studentId + " | " + bookId
             + " | Due: " + dueDate + " | " + status;
    }
}
