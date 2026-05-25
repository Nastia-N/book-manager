package com.bookmanager.service;

import com.bookmanager.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Book createBook(Book book);
    Optional<Book> getBookById(Long id);
    List<Book> getAllBooks();
    Book updateBook(Long id, Book bookDetails);
    void deleteBook(Long id);
    boolean bookExists(Long id);
}
