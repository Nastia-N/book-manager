package com.bookmanager;

import com.bookmanager.controller.BookController;
import com.bookmanager.model.Book;
import com.bookmanager.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    void getAllBooks_ShouldReturnList() throws Exception {
        Book book = new Book(1L, "Тест", "Автор", 2020);
        when(bookService.getAllBooks()).thenReturn(List.of(book));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Тест"));
    }

    @Test
    void getBookById_ShouldReturnBook() throws Exception {
        Book book = new Book(1L, "Тест", "Автор", 2020);
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Тест"));
    }

    @Test
    void createBook_ShouldReturnCreated() throws Exception {
        Book book = new Book(null, "Новая", "Автор", 2023);
        Book saved = new Book(1L, "Новая", "Автор", 2023);
        when(bookService.createBook(any(Book.class))).thenReturn(saved);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Новая\",\"author\":\"Автор\",\"publicationYear\":2023}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateBook_WhenNotFound_ShouldReturn404() throws Exception {
        when(bookService.updateBook(eq(999L), any(Book.class)))
                .thenThrow(new IllegalArgumentException("Книга с ID 999 не найдена"));

        String json = "{\"title\":\"Обновление\",\"author\":\"Автор\",\"publicationYear\":2020}";

        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_WhenNotFound_ShouldReturn404() throws Exception {
        doThrow(new IllegalArgumentException("Книга с ID 999 не найдена"))
                .when(bookService).deleteBook(999L);

        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_WithInvalidData_ShouldReturn400() throws Exception {
        String invalidJson = "{\"title\":\"\",\"author\":\"\",\"publicationYear\":-5}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
