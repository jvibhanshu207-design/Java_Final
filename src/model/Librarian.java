/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package model;

/** Represents a Librarian user. Extends User (Inheritance). */
public class Librarian extends User {

    public Librarian(int id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public String getRole() { return "LIBRARIAN"; }
}
