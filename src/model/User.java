/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package model;

/**
 * Abstract base class for all system users (Admin and Librarian).
 * Demonstrates Abstraction and Inheritance (OOP concepts).
 *
 * Student does NOT extend this class because students are stored
 * in a separate table with different fields.
 */
public abstract class User {

    private int    id;
    private String username;
    private String password;

    // Constructor used by Admin and Librarian subclasses
    public User(int id, String username, String password) {
        this.id       = id;
        this.username = username;
        this.password = password;
    }

    /**
     * Every subclass must tell its role.
     * Admin returns "ADMIN", Librarian returns "LIBRARIAN".
     */
    public abstract String getRole();

    // ── Getters ───────────────────────────────────────────────────
    public int    getId()       { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)             { this.id = id; }
    public void setUsername(String u)     { this.username = u; }
    public void setPassword(String p)     { this.password = p; }

    @Override
    public String toString() {
        return "[" + getRole() + "] " + username;
    }
}
