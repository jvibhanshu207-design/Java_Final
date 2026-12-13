/*
 * Project: Smart Library Management System
 * Developed By: Member 1 - [Student Name]
 * Module: Authentication and User Management
 */
package model;

/** Represents an Admin user. Extends User (Inheritance). */
public class Admin extends User {

    public Admin(int id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public String getRole() { return "ADMIN"; }
}
