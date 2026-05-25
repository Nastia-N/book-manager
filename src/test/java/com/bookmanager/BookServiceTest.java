package com.bookmanager;


import com.bookmanager.model.Book;
import com.bookmanager.repository.BookRepository;
import com.bookmanager.service.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book();
        testBook.setId(1L);
        testBook.setTitle("Война и мир");
        testBook.setAuthor("Лев Толстой");
        testBook.setPublicationYear(1869);
    }

    @Test
    void createBook_ShouldSaveAndReturnBook() {
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        Book result = bookService.createBook(testBook);

        assertNotNull(result);
        assertEquals("Война и мир", result.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void createBook_WithBlankTitle_ShouldThrowException() {
        Book invalidBook = new Book();
        invalidBook.setTitle("");
        invalidBook.setAuthor("Автор");
        invalidBook.setPublicationYear(2000);

        assertThrows(IllegalArgumentException.class, () -> bookService.createBook(invalidBook));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void getBookById_WhenExists_ShouldReturnBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("Война и мир", result.get().getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_WhenNotExists_ShouldReturnEmpty() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertFalse(result.isPresent());
        verify(bookRepository, times(1)).findById(99L);
    }

    @Test
    void getAllBooks_ShouldReturnList() {
        when(bookRepository.findAll()).thenReturn(List.of(testBook));

        List<Book> result = bookService.getAllBooks();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void updateBook_WhenExists_ShouldUpdateAndReturn() {
        Book updatedDetails = new Book();
        updatedDetails.setTitle("Война и мир (том 1)");
        updatedDetails.setAuthor("Лев Толстой");
        updatedDetails.setPublicationYear(1869);

        when(bookRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.update(any(Book.class))).thenReturn(1);

        Book result = bookService.updateBook(1L, updatedDetails);

        assertNotNull(result);
        assertEquals("Война и мир (том 1)", result.getTitle());
        verify(bookRepository, times(1)).existsById(1L);
        verify(bookRepository, times(1)).update(any(Book.class));
    }

    @Test
    void updateBook_WhenNotExists_ShouldThrowException() {
        Book updatedDetails = new Book();
        updatedDetails.setTitle("Новая книга");
        updatedDetails.setAuthor("Автор");
        updatedDetails.setPublicationYear(2020);

        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> bookService.updateBook(99L, updatedDetails));
        verify(bookRepository, never()).update(any());
    }

    @Test
    void deleteBook_WhenExists_ShouldDelete() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> bookService.deleteBook(1L));

        verify(bookRepository, times(1)).existsById(1L);
        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBook_WhenNotExists_ShouldThrowException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> bookService.deleteBook(99L));
        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    void bookExists_ShouldReturnTrueWhenExists() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        boolean result = bookService.bookExists(1L);

        assertTrue(result);
        verify(bookRepository, times(1)).existsById(1L);
    }
}
