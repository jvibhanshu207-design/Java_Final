/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package model;

import java.time.LocalDateTime;

/**
 * Represents a book reservation made by a student.
 * Reservations are stored in FIFO order (by reserved_at).
 * When a book is returned, the FIRST WAITING reservation is fulfilled.
 */
public class Reservation {

    private int           id;
    private String        reservationId; // e.g. RES001
    private String        studentId;
    private String        bookId;
    private LocalDateTime reservedAt;
    private String        status;        // WAITING | FULFILLED | CANCELLED

    public Reservation(int id, String reservationId, String studentId,
                       String bookId, LocalDateTime reservedAt, String status) {
        this.id            = id;
        this.reservationId = reservationId;
        this.studentId     = studentId;
        this.bookId        = bookId;
        this.reservedAt    = reservedAt;
        this.status        = status;
    }

    // ── Getters ───────────────────────────────────────────────────
    public int           getId()            { return id; }
    public String        getReservationId() { return reservationId; }
    public String        getStudentId()     { return studentId; }
    public String        getBookId()        { return bookId; }
    public LocalDateTime getReservedAt()    { return reservedAt; }
    public String        getStatus()        { return status; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setReservationId(String r)          { this.reservationId = r; }
    public void setStudentId(String s)              { this.studentId = s; }
    public void setBookId(String b)                 { this.bookId = b; }
    public void setReservedAt(LocalDateTime dt)     { this.reservedAt = dt; }
    public void setStatus(String s)                 { this.status = s; }

    @Override
    public String toString() {
        return reservationId + " | " + studentId + " | " + bookId + " | " + status;
    }
}
