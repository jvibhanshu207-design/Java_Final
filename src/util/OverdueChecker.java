/*
 * Project: Smart Library Management System
 * Developed By: Member 3 - [Student Name]
 * Module: Issue, Return, Fine and Reservation System
 */
package util;

import database.DatabaseConnection;
import service.FineService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * OverdueChecker runs in the background as a daemon thread.
 * Every 60 seconds it:
 *   1. Finds all ISSUED books where due_date < today.
 *   2. Updates their status to OVERDUE.
 *   3. Creates fine records for those books.
 *
 * A daemon thread automatically stops when the main program exits.
 * Demonstrates Multithreading concept.
 */
public class OverdueChecker implements Runnable {

    private final FineService fineService = new FineService();

    @Override
    public void run() {
        System.out.println("  [Background] Overdue checker started.");
        while (true) {
            try {
                checkAndUpdateOverdue();
                Thread.sleep(60_000); // wait 60 seconds before next check
            } catch (InterruptedException e) {
                System.out.println("  [Background] Overdue checker stopped.");
                break; // exit the loop if interrupted
            } catch (Exception e) {
                // Don't crash the thread on any other error — just log and continue
                System.out.println("  [Background] Overdue check error: " + e.getMessage());
            }
        }
    }

    /**
     * Finds all ISSUED books past their due date.
     * Updates them to OVERDUE and creates fine records.
     */
    private void checkAndUpdateOverdue() {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Find all issued books that are past due date
            PreparedStatement find = conn.prepareStatement(
                "SELECT record_id FROM issue_records WHERE status = 'ISSUED' AND due_date < CURDATE()");
            ResultSet rs = find.executeQuery();

            int count = 0;
            while (rs.next()) {
                String recordId = rs.getString("record_id");

                // Update status to OVERDUE
                PreparedStatement upd = conn.prepareStatement(
                    "UPDATE issue_records SET status = 'OVERDUE' WHERE record_id = ?");
                upd.setString(1, recordId);
                upd.executeUpdate();

                // Create fine record if not already created
                fineService.createFineIfOverdue(recordId);
                count++;
            }

            if (count > 0) {
                System.out.println("  [Background] Marked " + count + " record(s) as OVERDUE.");
            }

        } catch (SQLException e) {
            System.out.println("  [Background] DB error in overdue check: " + e.getMessage());
        }
    }
}
