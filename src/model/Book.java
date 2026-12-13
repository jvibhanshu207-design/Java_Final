/*
 * Project: Smart Library Management System
 * Developed By: Member 2 - [Student Name]
 * Module: Book Management
 */
package model;

/**
 * Represents a Book in the library.
 * Encapsulates all book data with private fields and public getters/setters.
 */
public class Book {

    private int    id;
    private String bookId;          // e.g. BK001
    private String title;
    private String author;
    private String isbn;
    private String category;
    private int    totalCopies;
    private int    availableCopies;
    private int    timesBorrowed;   // used for popularity/recommendation

    public Book(int id, String bookId, String title, String author,
                String isbn, String category, int totalCopies,
                int availableCopies, int timesBorrowed) {
        this.id              = id;
        this.bookId          = bookId;
        this.title           = title;
        this.author          = author;
        this.isbn            = isbn;
        this.category        = category;
        this.totalCopies     = totalCopies;
        this.availableCopies = availableCopies;
        this.timesBorrowed   = timesBorrowed;
    }

    // ── Getters ───────────────────────────────────────────────────
    public int    getId()              { return id; }
    public String getBookId()          { return bookId; }
    public String getTitle()           { return title; }
    public String getAuthor()          { return author; }
    public String getIsbn()            { return isbn; }
    public String getCategory()        { return category; }
    public int    getTotalCopies()     { return totalCopies; }
    public int    getAvailableCopies() { return availableCopies; }
    public int    getTimesBorrowed()   { return timesBorrowed; }

    // ── Setters ───────────────────────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setBookId(String bookId)            { this.bookId = bookId; }
    public void setTitle(String title)              { this.title = title; }
    public void setAuthor(String author)            { this.author = author; }
    public void setIsbn(String isbn)                { this.isbn = isbn; }
    public void setCategory(String category)        { this.category = category; }
    public void setTotalCopies(int n)               { this.totalCopies = n; }
    public void setAvailableCopies(int n)           { this.availableCopies = n; }
    public void setTimesBorrowed(int n)             { this.timesBorrowed = n; }

    /** Convenience method: true if at least one copy is free. */
    public boolean isAvailable() {
        return availableCopies > 0;
    }

    @Override
    public String toString() {
        return "[" + bookId + "] " + title + " by " + author
             + " (" + category + ") — Available: " + availableCopies + "/" + totalCopies;
    }
}
