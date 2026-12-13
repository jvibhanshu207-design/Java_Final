/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package model;

import java.time.LocalDateTime;

/**
 * Represents a fine record for a late book return.
 * Fine = days_overdue * Rs.5 per day.
 * A fine record is created when an overdue book is returned.
 */
public class FineRecord {

    private int           id;
    private String        recordId;    // issue_record ID this fine is linked to
    private String        studentId;
    private int           daysOverdue;
    private double        fineAmount;  // daysOverdue * 5
    private boolean       paid;
    private LocalDateTime paidAt;      // null until paid

    public FineRecord(int id, String recordId, String studentId,
                      int daysOverdue, double fineAmount, boolean paid, LocalDateTime paidAt) {
        this.id          = id;
        this.recordId    = recordId;
        this.studentId   = studentId;
        this.daysOverdue = daysOverdue;
        this.fineAmount  = fineAmount;
        this.paid        = paid;
        this.paidAt      = paidAt;
    }

    // ── Getters ───────────────────────────────────────────────────
    public int           getId()          { return id; }
    public String        getRecordId()    { return recordId; }
    public String        getStudentId()   { return studentId; }
    public int           getDaysOverdue() { return daysOverdue; }
    public double        getFineAmount()  { return fineAmount; }
    public boolean       isPaid()         { return paid; }
    public LocalDateTime getPaidAt()      { return paidAt; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)                   { this.id = id; }
    public void setRecordId(String r)           { this.recordId = r; }
    public void setStudentId(String s)          { this.studentId = s; }
    public void setDaysOverdue(int d)           { this.daysOverdue = d; }
    public void setFineAmount(double a)         { this.fineAmount = a; }
    public void setPaid(boolean paid)           { this.paid = paid; }
    public void setPaidAt(LocalDateTime dt)     { this.paidAt = dt; }

    @Override
    public String toString() {
        return "Fine #" + id + " | " + studentId + " | Days: " + daysOverdue
             + " | Rs." + fineAmount + " | " + (paid ? "PAID" : "PENDING");
    }
}
