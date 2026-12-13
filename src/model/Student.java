/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package model;

/**
 * Represents a Student in the library system.
 * Students are stored in the 'students' table, NOT in 'users'.
 * They login using their student_id and password.
 */
public class Student {

    private int    id;           // DB auto-increment id
    private String studentId;   // e.g. STU001 (unique identifier)
    private String name;
    private String email;
    private String phone;
    private String password;
    private int    booksIssued; // how many books currently borrowed

    public Student(int id, String studentId, String name,
                   String email, String phone, String password, int booksIssued) {
        this.id          = id;
        this.studentId   = studentId;
        this.name        = name;
        this.email       = email;
        this.phone       = phone;
        this.password    = password;
        this.booksIssued = booksIssued;
    }

    // ── Getters ───────────────────────────────────────────────────
    public int    getId()          { return id; }
    public String getStudentId()   { return studentId; }
    public String getName()        { return name; }
    public String getEmail()       { return email; }
    public String getPhone()       { return phone; }
    public String getPassword()    { return password; }
    public int    getBooksIssued() { return booksIssued; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)                   { this.id = id; }
    public void setStudentId(String studentId)  { this.studentId = studentId; }
    public void setName(String name)            { this.name = name; }
    public void setEmail(String email)          { this.email = email; }
    public void setPhone(String phone)          { this.phone = phone; }
    public void setPassword(String password)    { this.password = password; }
    public void setBooksIssued(int n)           { this.booksIssued = n; }

    @Override
    public String toString() {
        return studentId + " | " + name + " | " + email;
    }
}
