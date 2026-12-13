/*
 * Project: Smart Library Management System
 * Developed By: Member 4 - [Student Name]
 * Module: Main Entry Point and Dashboard Coordination
 *
 * This file is the heart of the application.
 * It shows menus for all three roles and delegates work to service classes.
 */

import database.DatabaseConnection;
import model.*;
import service.*;
import util.ConsoleUI;
import util.InputValidator;
import util.OverdueChecker;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    // ── Shared scanner and service instances used across all menus ──
    static final Scanner scanner = new Scanner(System.in);

    static final AuthService           auth            = new AuthService();
    static final UserService           userService     = new UserService();
    static final BookService           bookService     = new BookService();
    static final IssueService          issueService    = new IssueService();
    static final FineService           fineService     = new FineService();
    static final ReservationService    reservationSvc  = new ReservationService();
    static final RecommendationService recService      = new RecommendationService();
    static final AnalyticsService      analyticsService = new AnalyticsService();
    static final AuditService          auditService    = new AuditService();

    // ════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ════════════════════════════════════════════════════════════════

    public static void main(String[] args) {

        // 1. Test database connection before showing any menu
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) throw new Exception("Connection returned null.");
        } catch (Exception e) {
            System.out.println("ERROR: Cannot connect to the database.");
            System.out.println("  " + e.getMessage());
            System.out.println("  Please check: MySQL is running, credentials in DatabaseConnection.java are correct,");
            System.out.println("  and the smart_library schema has been created from database/schema.sql.");
            return;
        }

        // 2. Start background overdue checker as a daemon thread
        Thread checker = new Thread(new OverdueChecker());
        checker.setDaemon(true); // daemon thread stops when main program exits
        checker.start();

        // 3. Show banner and main login loop
        ConsoleUI.printBanner();
        boolean running = true;
        while (running) {
            ConsoleUI.printHeader("MAIN MENU — SELECT LOGIN TYPE");
            ConsoleUI.printMenu(new String[]{
                "Admin Login",
                "Librarian Login",
                "Student Login",
                "Exit"
            });
            int choice = readChoice(scanner, 0, 3);
            switch (choice) {
                case 1: adminLoginFlow();     break;
                case 2: librarianLoginFlow(); break;
                case 3: studentLoginFlow();   break;
                case 0: running = false;      break;
            }
        }

        System.out.println();
        ConsoleUI.printInfo("Thank you for using Smart Library System. Goodbye!");
        DatabaseConnection.closeConnection();
        scanner.close();
    }

    // ════════════════════════════════════════════════════════════════
    //  LOGIN FLOWS  (3 attempts max each)
    // ════════════════════════════════════════════════════════════════

    static void adminLoginFlow() {
        ConsoleUI.printSubHeader("ADMIN LOGIN");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = InputValidator.getString(scanner, "Username");
            String password = InputValidator.getString(scanner, "Password");
            Admin admin = auth.loginAdmin(username, password);
            if (admin != null) {
                auditService.log(admin.getUsername(), "Login", "Admin dashboard");
                showAdminDashboard(admin);
                return;
            }
            ConsoleUI.printError("Invalid credentials. Attempt " + attempt + "/3");
        }
        ConsoleUI.printError("Too many failed attempts. Returning to main menu.");
    }

    static void librarianLoginFlow() {
        ConsoleUI.printSubHeader("LIBRARIAN LOGIN");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = InputValidator.getString(scanner, "Username");
            String password = InputValidator.getString(scanner, "Password");
            Librarian lib = auth.loginLibrarian(username, password);
            if (lib != null) {
                auditService.log(lib.getUsername(), "Login", "Librarian dashboard");
                showLibrarianDashboard(lib);
                return;
            }
            ConsoleUI.printError("Invalid credentials. Attempt " + attempt + "/3");
        }
        ConsoleUI.printError("Too many failed attempts. Returning to main menu.");
    }

    static void studentLoginFlow() {
        ConsoleUI.printSubHeader("STUDENT LOGIN");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String studentId = InputValidator.getString(scanner, "Student ID (e.g. STU001)");
            String password  = InputValidator.getString(scanner, "Password");
            Student student = auth.loginStudent(studentId, password);
            if (student != null) {
                auditService.log(student.getStudentId(), "Login", "Student dashboard");
                showStudentDashboard(student);
                return;
            }
            ConsoleUI.printError("Invalid credentials. Attempt " + attempt + "/3");
        }
        ConsoleUI.printError("Too many failed attempts. Returning to main menu.");
    }

    // ════════════════════════════════════════════════════════════════
    //  ADMIN DASHBOARD
    // ════════════════════════════════════════════════════════════════

    static void showAdminDashboard(Admin admin) {
        boolean running = true;
        while (running) {
            ConsoleUI.printHeader("ADMIN DASHBOARD  —  Welcome, " + admin.getUsername());
            ConsoleUI.printMenu(new String[]{
                "Manage Librarians",
                "Manage Students",
                "Manage Books",
                "Issue / Return Books",
                "Fine Management",
                "Reservations",
                "Analytics Dashboard",
                "View Audit Logs",
                "Export Audit Logs",
                "Logout"
            });
            int choice = readChoice(scanner, 0, 9);
            switch (choice) {
                case 1: manageLibrarians(admin);            break;
                case 2: manageStudents(admin);              break;
                case 3: manageBooks(admin.getUsername());   break;
                case 4: manageIssues(admin.getUsername());  break;
                case 5: manageFines(admin.getUsername());   break;
                case 6: manageReservations(admin.getUsername()); break;
                case 7: showAnalytics();                    break;
                case 8: viewAuditLogs();                    break;
                case 9:
                    auditService.exportLogsToFile();
                    break;
                case 0:
                    auditService.log(admin.getUsername(), "Logout", "Admin dashboard");
                    ConsoleUI.printInfo("Logged out. Goodbye, " + admin.getUsername() + "!");
                    running = false;
                    break;
            }
        }
    }

    // ── Librarian Management ─────────────────────────────────────

    static void manageLibrarians(Admin admin) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("MANAGE LIBRARIANS");
            ConsoleUI.printMenu(new String[]{
                "Add Librarian",
                "Remove Librarian",
                "List All Librarians",
                "Back"
            });
            int choice = readChoice(scanner, 0, 3);
            switch (choice) {
                case 1: {
                    String uname = InputValidator.getString(scanner, "New Username");
                    String pass  = InputValidator.getString(scanner, "Password");
                    if (userService.addLibrarian(uname, pass)) {
                        ConsoleUI.printSuccess("Librarian '" + uname + "' added.");
                        auditService.log(admin.getUsername(), "Added librarian", uname);
                    } else ConsoleUI.printError("Failed to add librarian.");
                    break;
                }
                case 2: {
                    String uname = InputValidator.getString(scanner, "Username to remove");
                    if (userService.removeLibrarian(uname)) {
                        ConsoleUI.printSuccess("Librarian '" + uname + "' removed.");
                        auditService.log(admin.getUsername(), "Removed librarian", uname);
                    } else ConsoleUI.printError("Failed to remove.");
                    break;
                }
                case 3: {
                    List<User> libs = userService.getAllLibrarians();
                    if (libs.isEmpty()) { ConsoleUI.printInfo("No librarians registered."); break; }
                    String[][] rows = new String[libs.size()][2];
                    for (int i = 0; i < libs.size(); i++) {
                        rows[i][0] = String.valueOf(libs.get(i).getId());
                        rows[i][1] = libs.get(i).getUsername();
                    }
                    ConsoleUI.printTable(new String[]{"ID", "Username"}, rows);
                    break;
                }
                case 0: running = false; break;
            }
        }
    }

    // ── Student Management ───────────────────────────────────────

    static void manageStudents(Admin admin) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("MANAGE STUDENTS");
            ConsoleUI.printMenu(new String[]{
                "Register Student",
                "Update Student",
                "Remove Student",
                "Search Student",
                "List All Students",
                "Back"
            });
            int choice = readChoice(scanner, 0, 5);
            switch (choice) {
                case 1: registerStudent(admin.getUsername()); break;
                case 2: updateStudent(admin.getUsername());   break;
                case 3: removeStudent(admin.getUsername());   break;
                case 4: searchStudent();                      break;
                case 5: listStudents();                       break;
                case 0: running = false;                      break;
            }
        }
    }

    static void registerStudent(String actor) {
        ConsoleUI.printSubHeader("REGISTER NEW STUDENT");
        String id    = InputValidator.getString(scanner, "Student ID (e.g. STU001)");
        String name  = InputValidator.getString(scanner, "Full Name");
        String email = InputValidator.getEmail(scanner, "Email");
        String phone = InputValidator.getPhone(scanner, "Phone (10 digits)");
        String pass  = InputValidator.getString(scanner, "Password");
        if (userService.registerStudent(id, name, email, phone, pass)) {
            ConsoleUI.printSuccess("Student registered: " + id);
            auditService.log(actor, "Registered student", id + " - " + name);
        } else ConsoleUI.printError("Registration failed.");
    }

    static void updateStudent(String actor) {
        String id    = InputValidator.getString(scanner, "Student ID to update");
        String name  = InputValidator.getString(scanner, "New Name");
        String email = InputValidator.getEmail(scanner, "New Email");
        String phone = InputValidator.getPhone(scanner, "New Phone");
        if (userService.updateStudent(id, name, email, phone)) {
            ConsoleUI.printSuccess("Student " + id + " updated.");
            auditService.log(actor, "Updated student", id);
        } else ConsoleUI.printError("Update failed.");
    }

    static void removeStudent(String actor) {
        String id = InputValidator.getString(scanner, "Student ID to remove");
        if (userService.removeStudent(id)) {
            ConsoleUI.printSuccess("Student " + id + " removed.");
            auditService.log(actor, "Removed student", id);
        } else ConsoleUI.printError("Removal failed.");
    }

    static void searchStudent() {
        String query = InputValidator.getString(scanner, "Search (ID / Name / Email)");
        List<Student> results = userService.searchStudent(query);
        printStudentTable(results);
    }

    static void listStudents() {
        printStudentTable(userService.getAllStudents());
    }

    static void printStudentTable(List<Student> students) {
        if (students.isEmpty()) { ConsoleUI.printInfo("No students found."); return; }
        String[][] rows = new String[students.size()][5];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            rows[i] = new String[]{ s.getStudentId(), s.getName(), s.getEmail(),
                                    s.getPhone(), String.valueOf(s.getBooksIssued()) };
        }
        ConsoleUI.printTable(new String[]{"Student ID", "Name", "Email", "Phone", "Books Issued"}, rows);
    }

    // ════════════════════════════════════════════════════════════════
    //  LIBRARIAN DASHBOARD
    // ════════════════════════════════════════════════════════════════

    static void showLibrarianDashboard(Librarian lib) {
        boolean running = true;
        while (running) {
            ConsoleUI.printHeader("LIBRARIAN DASHBOARD  —  Welcome, " + lib.getUsername());
            ConsoleUI.printMenu(new String[]{
                "Manage Books",
                "Issue Book",
                "Return Book",
                "View All Active Issues",
                "Fine Management",
                "Reservations",
                "View Students",
                "Analytics Dashboard",
                "Logout"
            });
            int choice = readChoice(scanner, 0, 8);
            switch (choice) {
                case 1: manageBooks(lib.getUsername());          break;
                case 2: issueBookAction(lib.getUsername());      break;
                case 3: returnBookAction(lib.getUsername());     break;
                case 4: viewAllActiveIssues();                   break;
                case 5: manageFines(lib.getUsername());          break;
                case 6: manageReservations(lib.getUsername());   break;
                case 7: listStudents();                          break;
                case 8: showAnalytics();                         break;
                case 0:
                    auditService.log(lib.getUsername(), "Logout", "Librarian dashboard");
                    ConsoleUI.printInfo("Logged out. Goodbye, " + lib.getUsername() + "!");
                    running = false;
                    break;
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  SHARED: BOOK MANAGEMENT  (Admin + Librarian)
    // ════════════════════════════════════════════════════════════════

    static void manageBooks(String actor) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("MANAGE BOOKS");
            ConsoleUI.printMenu(new String[]{
                "Add Book",
                "Remove Book",
                "Update Book",
                "Search Books",
                "List All Books",
                "Check Book Availability",
                "Back"
            });
            int choice = readChoice(scanner, 0, 6);
            switch (choice) {
                case 1: addBook(actor);             break;
                case 2: removeBook(actor);          break;
                case 3: updateBook(actor);          break;
                case 4: searchBooksMenu();          break;
                case 5: listAllBooks();             break;
                case 6: checkAvailability();        break;
                case 0: running = false;            break;
            }
        }
    }

    static void addBook(String actor) {
        ConsoleUI.printSubHeader("ADD NEW BOOK");
        String bookId   = InputValidator.getString(scanner, "Book ID (e.g. BK010)");
        String title    = InputValidator.getString(scanner, "Title");
        String author   = InputValidator.getString(scanner, "Author");
        String isbn     = InputValidator.getString(scanner, "ISBN");
        String category = InputValidator.getString(scanner, "Category");
        int    copies   = InputValidator.getInt(scanner, "Number of Copies", 1, 100);
        if (bookService.addBook(bookId, title, author, isbn, category, copies)) {
            ConsoleUI.printSuccess("Book '" + title + "' added successfully!");
            auditService.log(actor, "Added book", bookId + " - " + title);
        } else ConsoleUI.printError("Failed to add book.");
    }

    static void removeBook(String actor) {
        String bookId = InputValidator.getString(scanner, "Book ID to remove");
        if (bookService.removeBook(bookId)) {
            ConsoleUI.printSuccess("Book " + bookId + " removed.");
            auditService.log(actor, "Removed book", bookId);
        } else ConsoleUI.printError("Removal failed.");
    }

    static void updateBook(String actor) {
        String bookId   = InputValidator.getString(scanner, "Book ID to update");
        String title    = InputValidator.getString(scanner, "New Title");
        String author   = InputValidator.getString(scanner, "New Author");
        String category = InputValidator.getString(scanner, "New Category");
        if (bookService.updateBook(bookId, title, author, category)) {
            ConsoleUI.printSuccess("Book " + bookId + " updated.");
            auditService.log(actor, "Updated book", bookId);
        } else ConsoleUI.printError("Update failed.");
    }

    static void searchBooksMenu() {
        ConsoleUI.printSubHeader("SEARCH BOOKS");
        ConsoleUI.printMenu(new String[]{
            "Search by Title",
            "Search by Author",
            "Search by ISBN",
            "Search by Category",
            "Back"
        });
        int choice = readChoice(scanner, 0, 4);
        switch (choice) {
            case 1: {
                String q = InputValidator.getString(scanner, "Enter title keyword");
                printBookTable(bookService.searchByTitle(q));
                break;
            }
            case 2: {
                String q = InputValidator.getString(scanner, "Enter author name");
                printBookTable(bookService.searchByAuthor(q));
                break;
            }
            case 3: {
                String q = InputValidator.getString(scanner, "Enter ISBN");
                Book b = bookService.searchByISBN(q);
                if (b == null) ConsoleUI.printError("No book found with that ISBN.");
                else printBookTable(java.util.Arrays.asList(b));
                break;
            }
            case 4: {
                String q = InputValidator.getString(scanner, "Enter category keyword");
                printBookTable(bookService.searchByCategory(q));
                break;
            }
        }
    }

    static void listAllBooks() {
        printBookTable(bookService.getAllBooks());
    }

    static void checkAvailability() {
        String bookId = InputValidator.getString(scanner, "Book ID");
        Book b = bookService.getBookById(bookId);
        if (b == null) { ConsoleUI.printError("Book not found."); return; }
        ConsoleUI.printInfo("[" + b.getBookId() + "] " + b.getTitle());
        if (b.isAvailable())
            ConsoleUI.printSuccess("Available: " + b.getAvailableCopies() + "/" + b.getTotalCopies() + " copies.");
        else
            ConsoleUI.printWarning("All copies are currently issued. (" + b.getTotalCopies() + " total)");
    }

    static void printBookTable(java.util.List<Book> books) {
        if (books == null || books.isEmpty()) { ConsoleUI.printInfo("No books found."); return; }
        String[][] rows = new String[books.size()][7];
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            rows[i] = new String[]{
                b.getBookId(), b.getTitle(), b.getAuthor(),
                b.getIsbn(), b.getCategory(),
                b.getAvailableCopies() + "/" + b.getTotalCopies(),
                String.valueOf(b.getTimesBorrowed())
            };
        }
        ConsoleUI.printTable(
            new String[]{"Book ID","Title","Author","ISBN","Category","Available","Borrowed"},
            rows);
    }

    // ════════════════════════════════════════════════════════════════
    //  SHARED: ISSUE / RETURN  (Admin + Librarian)
    // ════════════════════════════════════════════════════════════════

    static void manageIssues(String actor) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("ISSUE / RETURN MANAGEMENT");
            ConsoleUI.printMenu(new String[]{
                "Issue Book to Student",
                "Return Book",
                "View All Active Issues",
                "View Overdue Books",
                "View Full Issue History",
                "Back"
            });
            int choice = readChoice(scanner, 0, 5);
            switch (choice) {
                case 1: issueBookAction(actor);     break;
                case 2: returnBookAction(actor);    break;
                case 3: viewAllActiveIssues();      break;
                case 4: viewOverdueIssues();        break;
                case 5: viewFullHistory();          break;
                case 0: running = false;            break;
            }
        }
    }

    static void issueBookAction(String actor) {
        ConsoleUI.printSubHeader("ISSUE BOOK");
        String studentId = InputValidator.getString(scanner, "Student ID");
        String bookId    = InputValidator.getString(scanner, "Book ID");
        if (issueService.issueBook(studentId, bookId)) {
            auditService.log(actor, "Issued book", "Book " + bookId + " to " + studentId);
        }
    }

    static void returnBookAction(String actor) {
        ConsoleUI.printSubHeader("RETURN BOOK");
        String recordId = InputValidator.getString(scanner, "Issue Record ID (e.g. IR001)");
        if (issueService.returnBook(recordId)) {
            auditService.log(actor, "Returned book", "Record " + recordId);
        }
    }

    static void viewAllActiveIssues() {
        printIssueTable(issueService.getAllActiveIssues(), "ALL ACTIVE ISSUES");
    }

    static void viewOverdueIssues() {
        printIssueTable(issueService.getOverdueIssues(), "OVERDUE BOOKS");
    }

    static void viewFullHistory() {
        printIssueTable(issueService.getAllIssues(), "FULL ISSUE HISTORY");
    }

    static void printIssueTable(java.util.List<model.IssueRecord> records, String title) {
        ConsoleUI.printSubHeader(title);
        if (records.isEmpty()) { ConsoleUI.printInfo("No records found."); return; }
        String[][] rows = new String[records.size()][7];
        for (int i = 0; i < records.size(); i++) {
            model.IssueRecord r = records.get(i);
            rows[i] = new String[]{
                r.getRecordId(), r.getStudentId(), r.getBookId(),
                r.getIssueDate().toString(), r.getDueDate().toString(),
                r.getReturnDate() != null ? r.getReturnDate().toString() : "-",
                r.getStatus()
            };
        }
        ConsoleUI.printTable(
            new String[]{"Record ID","Student","Book","Issue Date","Due Date","Return Date","Status"},
            rows);
    }

    // ════════════════════════════════════════════════════════════════
    //  SHARED: FINE MANAGEMENT  (Admin + Librarian)
    // ════════════════════════════════════════════════════════════════

    static void manageFines(String actor) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("FINE MANAGEMENT");
            ConsoleUI.printMenu(new String[]{
                "View All Pending Fines",
                "View Student's Fines",
                "Pay Fine (by Fine ID)",
                "Back"
            });
            int choice = readChoice(scanner, 0, 3);
            switch (choice) {
                case 1: {
                    printFineTable(fineService.getAllPendingFines(), "ALL PENDING FINES");
                    break;
                }
                case 2: {
                    String id = InputValidator.getString(scanner, "Student ID");
                    printFineTable(fineService.getPendingFines(id), "FINES FOR " + id);
                    break;
                }
                case 3: {
                    int fineId = InputValidator.getInt(scanner, "Fine ID to mark as paid", 1, Integer.MAX_VALUE);
                    if (fineService.payFine(fineId)) {
                        ConsoleUI.printSuccess("Fine #" + fineId + " marked as paid!");
                        auditService.log(actor, "Fine paid", "Fine ID " + fineId);
                    } else ConsoleUI.printError("Payment failed.");
                    break;
                }
                case 0: running = false; break;
            }
        }
    }

    static void printFineTable(java.util.List<model.FineRecord> fines, String title) {
        ConsoleUI.printSubHeader(title);
        if (fines.isEmpty()) { ConsoleUI.printSuccess("No pending fines!"); return; }
        String[][] rows = new String[fines.size()][6];
        for (int i = 0; i < fines.size(); i++) {
            model.FineRecord f = fines.get(i);
            rows[i] = new String[]{
                String.valueOf(f.getId()), f.getRecordId(), f.getStudentId(),
                String.valueOf(f.getDaysOverdue()),
                "Rs." + String.format("%.2f", f.getFineAmount()),
                f.isPaid() ? "PAID" : "PENDING"
            };
        }
        ConsoleUI.printTable(
            new String[]{"Fine ID","Record ID","Student","Days Overdue","Amount","Status"},
            rows);
    }

    // ════════════════════════════════════════════════════════════════
    //  SHARED: RESERVATION MANAGEMENT  (Admin + Librarian)
    // ════════════════════════════════════════════════════════════════

    static void manageReservations(String actor) {
        boolean running = true;
        while (running) {
            ConsoleUI.printSubHeader("RESERVATION MANAGEMENT");
            ConsoleUI.printMenu(new String[]{
                "View Waiting List for a Book",
                "Cancel a Reservation",
                "Back"
            });
            int choice = readChoice(scanner, 0, 2);
            switch (choice) {
                case 1: {
                    String bookId = InputValidator.getString(scanner, "Book ID");
                    java.util.List<model.Reservation> list = reservationSvc.getWaitingList(bookId);
                    printReservationTable(list, "WAITING LIST FOR " + bookId);
                    break;
                }
                case 2: {
                    String resId = InputValidator.getString(scanner, "Reservation ID to cancel");
                    if (reservationSvc.cancelReservation(resId)) {
                        ConsoleUI.printSuccess("Reservation " + resId + " cancelled.");
                        auditService.log(actor, "Cancelled reservation", resId);
                    } else ConsoleUI.printError("Cancellation failed.");
                    break;
                }
                case 0: running = false; break;
            }
        }
    }

    static void printReservationTable(java.util.List<model.Reservation> list, String title) {
        ConsoleUI.printSubHeader(title);
        if (list.isEmpty()) { ConsoleUI.printInfo("No reservations found."); return; }
        String[][] rows = new String[list.size()][5];
        for (int i = 0; i < list.size(); i++) {
            model.Reservation r = list.get(i);
            rows[i] = new String[]{
                r.getReservationId(), r.getStudentId(), r.getBookId(),
                r.getReservedAt().toString(), r.getStatus()
            };
        }
        ConsoleUI.printTable(
            new String[]{"Res. ID","Student","Book","Reserved At","Status"},
            rows);
    }

    // ════════════════════════════════════════════════════════════════
    //  ANALYTICS DASHBOARD
    // ════════════════════════════════════════════════════════════════

    static void showAnalytics() {
        ConsoleUI.printHeader("ANALYTICS DASHBOARD");
        Map<String, Object> stats = analyticsService.getStats();

        String[] labels = {
            "Total Books", "Available Books",
            "Currently Issued", "Reserved (Waiting)",
            "Total Students", "Overdue Books",
            "Total Pending Fines", "Most Borrowed Book"
        };

        String[] values = {
            String.valueOf(stats.get("totalBooks")),
            String.valueOf(stats.get("availableBooks")),
            String.valueOf(stats.get("issuedBooks")),
            String.valueOf(stats.get("reservedBooks")),
            String.valueOf(stats.get("totalStudents")),
            String.valueOf(stats.get("overdueBooks")),
            "Rs." + String.format("%.2f", stats.get("totalPendingFines")),
            String.valueOf(stats.get("mostBorrowedBook"))
        };

        ConsoleUI.printDashboard(labels, values);
    }

    // ════════════════════════════════════════════════════════════════
    //  AUDIT LOGS VIEWER
    // ════════════════════════════════════════════════════════════════

    static void viewAuditLogs() {
        ConsoleUI.printSubHeader("RECENT AUDIT LOGS (Last 20)");
        java.util.List<String> logs = auditService.getRecentLogs(20);
        if (logs.isEmpty()) { ConsoleUI.printInfo("No audit logs yet."); return; }
        for (int i = 0; i < logs.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + logs.get(i));
        }
        System.out.println();
    }

    // ════════════════════════════════════════════════════════════════
    //  STUDENT DASHBOARD
    // ════════════════════════════════════════════════════════════════

    static void showStudentDashboard(Student student) {
        // Reload student to get latest books_issued count
        Student s = student;
        boolean running = true;
        while (running) {
            ConsoleUI.printHeader("STUDENT DASHBOARD  —  Welcome, " + s.getName());
            ConsoleUI.printInfo("Student ID: " + s.getStudentId()
                + "  |  Books Currently Issued: " + s.getBooksIssued() + "/" + IssueService.BORROW_LIMIT);
            ConsoleUI.printMenu(new String[]{
                "Browse All Books",
                "Search Books",
                "My Current Issues",
                "My Borrowing History",
                "Reserve a Book",
                "My Reservations",
                "My Pending Fines",
                "Pay My Fine",
                "Book Recommendations",
                "Logout"
            });
            int choice = readChoice(scanner, 0, 9);
            switch (choice) {
                case 1: listAllBooks();                             break;
                case 2: searchBooksMenu();                         break;
                case 3: viewStudentCurrentIssues(s);               break;
                case 4: viewStudentHistory(s);                     break;
                case 5: studentReserveBook(s);                     break;
                case 6: viewStudentReservations(s);                break;
                case 7: viewStudentFines(s);                       break;
                case 8: studentPayFine(s);                         break;
                case 9: showRecommendations(s);                    break;
                case 0:
                    auditService.log(s.getStudentId(), "Logout", "Student dashboard");
                    ConsoleUI.printInfo("Logged out. Goodbye, " + s.getName() + "!");
                    running = false;
                    break;
            }
            // Refresh student object to get updated books_issued count
            if (running) {
                Student fresh = userService.getStudent(s.getStudentId());
                if (fresh != null) s = fresh;
            }
        }
    }

    static void viewStudentCurrentIssues(Student s) {
        printIssueTable(issueService.getCurrentIssues(s.getStudentId()), "MY CURRENT ISSUES");
    }

    static void viewStudentHistory(Student s) {
        printIssueTable(issueService.getBorrowingHistory(s.getStudentId()), "MY BORROWING HISTORY");
    }

    static void studentReserveBook(Student s) {
        ConsoleUI.printSubHeader("RESERVE A BOOK");
        String bookId = InputValidator.getString(scanner, "Book ID to reserve");
        Book book = bookService.getBookById(bookId);
        if (book == null) { ConsoleUI.printError("Book not found."); return; }
        if (book.isAvailable()) {
            ConsoleUI.printWarning("This book is currently available! You can issue it directly.");
        }
        if (reservationSvc.reserveBook(s.getStudentId(), bookId)) {
            ConsoleUI.printSuccess("Reserved: " + book.getTitle());
            auditService.log(s.getStudentId(), "Reserved book", bookId);
        }
    }

    static void viewStudentReservations(Student s) {
        printReservationTable(reservationSvc.getStudentReservations(s.getStudentId()),
                              "MY RESERVATIONS");
    }

    static void viewStudentFines(Student s) {
        printFineTable(fineService.getPendingFines(s.getStudentId()), "MY PENDING FINES");
    }

    static void studentPayFine(Student s) {
        java.util.List<model.FineRecord> fines = fineService.getPendingFines(s.getStudentId());
        if (fines.isEmpty()) { ConsoleUI.printSuccess("You have no pending fines!"); return; }
        printFineTable(fines, "SELECT FINE TO PAY");
        int fineId = InputValidator.getInt(scanner, "Fine ID to pay", 1, Integer.MAX_VALUE);
        if (fineService.payFine(fineId)) {
            ConsoleUI.printSuccess("Fine paid successfully!");
            auditService.log(s.getStudentId(), "Paid fine", "Fine ID " + fineId);
        } else ConsoleUI.printError("Payment failed. Check the fine ID.");
    }

    static void showRecommendations(Student s) {
        ConsoleUI.printSubHeader("BOOK RECOMMENDATIONS FOR YOU");
        java.util.List<Book> recs = recService.getRecommendations(s.getStudentId());
        if (recs.isEmpty()) {
            ConsoleUI.printInfo("No recommendations available yet. Borrow some books first!");
            return;
        }
        ConsoleUI.printInfo("Based on your reading history, you might enjoy:");
        printBookTable(recs);

        ConsoleUI.printSubHeader("MOST POPULAR BOOKS");
        printBookTable(recService.getPopularBooks());
    }

    // ════════════════════════════════════════════════════════════════
    //  UTILITY
    // ════════════════════════════════════════════════════════════════

    /**
     * Reads an integer choice from the user.
     * Loops until a valid number in [min, max] is entered.
     * This is called after printMenu() which already printed the prompt.
     */
    static int readChoice(Scanner sc, int min, int max) {
        while (true) {
            String line = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.print("  Please enter a number between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("  Invalid input. Enter a number: ");
            }
        }
    }
}
