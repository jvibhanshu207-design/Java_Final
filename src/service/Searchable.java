/*
 * Project: Smart Library Management System
 * Developed By: Member 2 - [Student Name]
 * Module: Book Management
 */
package service;

import model.Book;
import java.util.List;

/**
 * Interface that defines search capabilities for books.
 * BookService implements this interface (demonstrates Interface concept in OOP).
 */
public interface Searchable {
    List<Book> searchByTitle(String title);
    List<Book> searchByAuthor(String author);
    Book       searchByISBN(String isbn);
    List<Book> searchByCategory(String category);
}
