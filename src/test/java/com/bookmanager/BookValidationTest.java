package com.bookmanager;

import com.bookmanager.model.Book;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class BookValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void bookWithEmptyTitle_ShouldHaveViolation() {
        Book book = new Book(null, "", "Автор", 2020);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("Название книги обязательно");
    }

    @Test
    void bookWithNegativeYear_ShouldHaveViolation() {
        Book book = new Book(null, "Название", "Автор", -100);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("Год публикации не может быть отрицательным");
    }
}
