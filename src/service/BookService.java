/*
 * Project: Smart Library Management System
 * Developed By: Member 2 - [Student Name]
 * Module: Book Management
 */
package service;

import database.DatabaseConnection;
import model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookService handles all book-related operations:
 * adding, removing, updating, searching and availability checks.
 *
 * Implements the Searchable interface (Interface concept in OOP).
 * Uses PreparedStatements for all DB queries (security best practice).
 */
public class BookService implements Searchable {

    // ════════════════════════════════
    //  ADD / REMOVE / UPDATE
    // ════════════════════════════════

    /**
     * Adds a new book to the library.
     * Rejects if the ISBN already exists (prevents duplicates using HashSet-like logic via DB query).
     */
    public boolean addBook(String bookId, String title, String author,
                           String isbn, String category, int totalCopies) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Duplicate ISBN check
            if (isISBNDuplicate(isbn)) {
                System.out.println("  A book with ISBN '" + isbn + "' already exists.");
                return false;
            }

            // Duplicate bookId check
            PreparedStatement chk = conn.prepareStatement(
                "SELECT COUNT(*) FROM books WHERE book_id = ?");
            chk.setString(1, bookId);
            ResultSet r = chk.executeQuery();
            r.next();
            if (r.getInt(1) > 0) {
                System.out.println("  Book ID '" + bookId + "' already exists.");
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO books (book_id, title, author, isbn, category, total_copies, available_copies, times_borrowed)"
                + " VALUES (?,?,?,?,?,?,?,0)");
            ps.setString(1, bookId);
            ps.setString(2, title);
            ps.setString(3, author);
            ps.setString(4, isbn);
            ps.setString(5, category);
            ps.setInt(6, totalCopies);
            ps.setInt(7, totalCopies); // initially all copies are available
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("  Error adding book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Removes a book from the library.
     * Refuses to remove if the book has active issues (not yet returned).
     */
    public boolean removeBook(String bookId) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check for active issues
            PreparedStatement chk = conn.prepareStatement(
                "SELECT COUNT(*) FROM issue_records WHERE book_id = ? AND status IN ('ISSUED','OVERDUE')");
            chk.setString(1, bookId);
            ResultSet r = chk.executeQuery();
            r.next();
            if (r.getInt(1) > 0) {
                System.out.println("  Cannot remove: this book has active issues. Wait for all returns.");
                return false;
            }

            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM books WHERE book_id = ?");
            ps.setString(1, bookId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  Book ID not found: " + bookId);
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("  Error removing book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates title, author and category of an existing book.
     */
    public boolean updateBook(String bookId, String title, String author, String category) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE books SET title = ?, author = ?, category = ? WHERE book_id = ?");
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, bookId);
            int rows = ps.executeUpdate();
            if (rows == 0) System.out.println("  Book ID not found: " + bookId);
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("  Error updating book: " + e.getMessage());
            return false;
        }
    }

    // ════════════════════════════════
    //  SEARCH  (Searchable interface)
    // ════════════════════════════════

    /** Search books by partial title (case-insensitive). */
    @Override
    public List<Book> searchByTitle(String title) {
        return searchBooks("LOWER(title) LIKE LOWER(?)", "%" + title + "%");
    }

    /** Search books by partial author name. */
    @Override
    public List<Book> searchByAuthor(String author) {
        return searchBooks("LOWER(author) LIKE LOWER(?)", "%" + author + "%");
    }

    /** Search book by exact ISBN. */
    @Override
    public Book searchByISBN(String isbn) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books WHERE isbn = ?");
            ps.setString(1, isbn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBook(rs);
        } catch (SQLException e) {
            System.out.println("  Error searching by ISBN: " + e.getMessage());
        }
        return null;
    }

    /** Search books by partial category. */
    @Override
    public List<Book> searchByCategory(String category) {
        return searchBooks("LOWER(category) LIKE LOWER(?)", "%" + category + "%");
    }

    /** Returns all books sorted by title. */
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books ORDER BY title");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) {
            System.out.println("  Error fetching books: " + e.getMessage());
        }
        return list;
    }

    /** Returns a book by its book_id, or null if not found. */
    public Book getBookById(String bookId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books WHERE book_id = ?");
            ps.setString(1, bookId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBook(rs);
        } catch (SQLException e) {
            System.out.println("  Error fetching book: " + e.getMessage());
        }
        return null;
    }

    // ════════════════════════════════
    //  AVAILABILITY / VALIDATION
    // ════════════════════════════════

    /** True if the book has at least one available copy. */
    public boolean isAvailable(String bookId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT available_copies FROM books WHERE book_id = ?");
            ps.setString(1, bookId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("available_copies") > 0;
        } catch (SQLException e) {
            System.out.println("  Error checking availability: " + e.getMessage());
        }
        return false;
    }

    /** True if another book with the same ISBN already exists. */
    public boolean isISBNDuplicate(String isbn) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM books WHERE isbn = ?");
            ps.setString(1, isbn);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ════════════════════════════════
    //  PRIVATE HELPERS
    // ════════════════════════════════

    /**
     * Generic search helper -- avoids repeating the same query structure.
     * condition: a SQL WHERE condition like "LOWER(title) LIKE LOWER(?)"
     * value: the parameter value to bind
     */
    private List<Book> searchBooks(String condition, String value) {
        List<Book> list = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM books WHERE " + condition + " ORDER BY title");
            ps.setString(1, value);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) {
            System.out.println("  Search error: " + e.getMessage());
        }
        return list;
    }

    /** Maps a ResultSet row into a Book object. */
    private Book mapBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("book_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getString("category"),
            rs.getInt("total_copies"),
            rs.getInt("available_copies"),
            rs.getInt("times_borrowed")
        );
    }
}
