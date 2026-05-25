package com.bookmanager.service;

import com.bookmanager.model.Book;
import com.bookmanager.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book createBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Название книги не может быть пустым");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Автор не может быть пустым");
        }
        if (book.getPublicationYear() == null || book.getPublicationYear() < 0) {
            throw new IllegalArgumentException("Год публикации должен быть корректным");
        }

        return bookRepository.save(book);
    }

    @Override
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Book updateBook(Long id, Book bookDetails) {
        if (!bookRepository.existsById(id)) {
            throw new IllegalArgumentException("Книга с ID " + id + " не найдена");
        }

        if (bookDetails.getTitle() == null || bookDetails.getTitle().isBlank()) {
            throw new IllegalArgumentException("Название книги не может быть пустым");
        }
        if (bookDetails.getAuthor() == null || bookDetails.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Автор не может быть пустым");
        }
        if (bookDetails.getPublicationYear() == null || bookDetails.getPublicationYear() < 0) {
            throw new IllegalArgumentException("Год публикации должен быть корректным");
        }

        Book bookToUpdate = new Book();
        bookToUpdate.setId(id);
        bookToUpdate.setTitle(bookDetails.getTitle());
        bookToUpdate.setAuthor(bookDetails.getAuthor());
        bookToUpdate.setPublicationYear(bookDetails.getPublicationYear());

        int updatedRows = bookRepository.update(bookToUpdate);
        if (updatedRows == 0) {
            throw new IllegalStateException("Не удалось обновить книгу");
        }

        return bookToUpdate;
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new IllegalArgumentException("Книга с ID " + id + " не найдена");
        }

        int deletedRows = bookRepository.deleteById(id);
        if (deletedRows == 0) {
            throw new IllegalStateException("Не удалось удалить книгу");
        }
    }

    @Override
    public boolean bookExists(Long id) {
        return bookRepository.existsById(id);
    }
}