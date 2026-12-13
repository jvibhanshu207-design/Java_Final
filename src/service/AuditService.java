/*
 * Project: Smart Library Management System
 * Developed By: Member 4 - [Student Name]
 * Module: Audit Logs
 */
package service;

import database.DatabaseConnection;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AuditService records every important action to the audit_logs table.
 * Actions include: logins, logouts, book additions/removals, issues, returns, fines, registrations.
 *
 * Also supports exporting logs to a text file (demonstrates File Handling).
 */
public class AuditService {

    /**
     * Logs an action to the audit_logs table.
     *
     * @param actor  Who did it (e.g., "admin", "librarian", "STU001")
     * @param action What they did (e.g., "Issued book", "Login", "Added book")
     * @param target What was affected (e.g., "Book BK001", "Student STU002", null)
     */
    public void log(String actor, String action, String target) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO audit_logs (actor, action, target, logged_at) VALUES (?, ?, ?, NOW())");
            ps.setString(1, actor);
            ps.setString(2, action);
            ps.setString(3, target != null ? target : "");
            ps.executeUpdate();
        } catch (SQLException e) {
            // Audit failure should NOT crash the application — just print and move on
            System.err.println("  [Audit] Failed to log action: " + e.getMessage());
        }
    }

    /**
     * Returns the most recent audit log entries, formatted as strings.
     *
     * @param limit How many entries to retrieve
     * @return List of strings like "[2024-11-22 10:30:00] admin → Added book → Book BK001"
     */
    public List<String> getRecentLogs(int limit) {
        List<String> logs = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT actor, action, target, logged_at FROM audit_logs ORDER BY logged_at DESC LIMIT ?");
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String line = "[" + rs.getTimestamp("logged_at") + "]  "
                            + rs.getString("actor") + "  →  "
                            + rs.getString("action")
                            + (rs.getString("target") != null && !rs.getString("target").isEmpty()
                               ? "  →  " + rs.getString("target") : "");
                logs.add(line);
            }
        } catch (SQLException e) {
            System.out.println("  Error fetching audit logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Exports ALL audit logs to a file named "audit_log.txt" in the working directory.
     * Demonstrates File Handling with FileWriter.
     */
    public void exportLogsToFile() {
        String filename = "audit_log.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("============================================");
            writer.println("  SMART LIBRARY SYSTEM - AUDIT LOG EXPORT");
            writer.println("  Exported at: " + new java.util.Date());
            writer.println("============================================");
            writer.println();

            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT actor, action, target, logged_at FROM audit_logs ORDER BY logged_at ASC");
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next()) {
                writer.println("[" + rs.getTimestamp("logged_at") + "]  "
                             + rs.getString("actor") + "  →  "
                             + rs.getString("action")
                             + (rs.getString("target") != null && !rs.getString("target").isEmpty()
                                ? "  →  " + rs.getString("target") : ""));
                count++;
            }

            writer.println();
            writer.println("Total entries: " + count);
            System.out.println("  Audit log exported to '" + filename + "' (" + count + " entries).");

        } catch (IOException e) {
            System.out.println("  Error writing log file: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  Error reading audit logs: " + e.getMessage());
        }
    }
}
