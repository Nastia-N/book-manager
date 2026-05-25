package com.bookmanager;

import com.bookmanager.model.Book;
import com.bookmanager.repository.BookRepository;
import com.bookmanager.repository.BookRowMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
class BookRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepository(jdbcTemplate, new BookRowMapper());
        jdbcTemplate.execute("DELETE FROM books");
    }

    @Test
    void save_ShouldGenerateId() {
        Book book = new Book(null, "Война и мир", "Лев Толстой", 1869);
        Book saved = bookRepository.save(book);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Война и мир");
    }

    @Test
    void findById_WhenExists_ShouldReturnBook() {
        Book saved = bookRepository.save(new Book(null, "Тест", "Автор", 2020));
        Optional<Book> found = bookRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Тест");
    }

    @Test
    void findById_WhenNotExists_ShouldReturnEmpty() {
        Optional<Book> found = bookRepository.findById(999L);
        assertThat(found).isEmpty();
    }

    @Test
    void findAll_ShouldReturnAllBooks() {
        bookRepository.save(new Book(null, "Книга 1", "Автор 1", 2000));
        bookRepository.save(new Book(null, "Книга 2", "Автор 2", 2010));

        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSize(2);
    }

    @Test
    void update_ShouldChangeBook() {
        Book saved = bookRepository.save(new Book(null, "Старое название", "Автор", 2020));
        saved.setTitle("Новое название");
        saved.setAuthor("Новый автор");
        saved.setPublicationYear(2021);

        int updated = bookRepository.update(saved);
        assertThat(updated).isEqualTo(1);

        Optional<Book> found = bookRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Новое название");
    }

    @Test
    void deleteById_ShouldRemoveBook() {
        Book saved = bookRepository.save(new Book(null, "Удалить", "Автор", 2020));
        int deleted = bookRepository.deleteById(saved.getId());

        assertThat(deleted).isEqualTo(1);
        assertThat(bookRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void existsById_WhenExists_ShouldReturnTrue() {
        Book saved = bookRepository.save(new Book(null, "Тест", "Автор", 2020));
        assertThat(bookRepository.existsById(saved.getId())).isTrue();
    }

    @Test
    void existsById_WhenNotExists_ShouldReturnFalse() {
        assertThat(bookRepository.existsById(999L)).isFalse();
    }
}