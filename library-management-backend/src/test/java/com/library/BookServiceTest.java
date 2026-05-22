package com.library.service;

import com.library.dto.request.BookRequest;
import com.library.dto.response.BookResponse;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock BookRepository bookRepository;
    @Mock BookMapper bookMapper;
    @InjectMocks BookServiceImpl bookService;

    private BookRequest validRequest;
    private Book savedBook;
    private BookResponse bookResponse;

    @BeforeEach
    void setUp() {
        validRequest = new BookRequest();
        validRequest.setTitle("Clean Code");
        validRequest.setAuthor("Robert C. Martin");
        validRequest.setIsbn("9780132350884");
        validRequest.setCategory("Software Engineering");
        validRequest.setTotalCopies(3);

        savedBook = Book.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("9780132350884")
                .totalCopies(3)
                .availableCopies(3)
                .deleted(false)
                .build();

        bookResponse = new BookResponse();
        bookResponse.setId(1L);
        bookResponse.setTitle("Clean Code");
    }

    @Test
    @DisplayName("createBook: success with valid request")
    void createBook_success() {
        when(bookRepository.existsByIsbnAndDeletedFalse(anyString())).thenReturn(false);
        when(bookMapper.toEntity(any())).thenReturn(savedBook);
        when(bookRepository.save(any())).thenReturn(savedBook);
        when(bookMapper.toResponse(any())).thenReturn(bookResponse);

        BookResponse result = bookService.createBook(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("createBook: throws DuplicateResourceException for duplicate ISBN")
    void createBook_duplicateIsbn() {
        when(bookRepository.existsByIsbnAndDeletedFalse("9780132350884")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("9780132350884");

        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("createBook: throws BusinessException when availableCopies > totalCopies")
    void createBook_invalidCopies() {
        validRequest.setTotalCopies(2);
        validRequest.setAvailableCopies(5);
        when(bookRepository.existsByIsbnAndDeletedFalse(anyString())).thenReturn(false);

        assertThatThrownBy(() -> bookService.createBook(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Available copies cannot exceed total copies");
    }

    @Test
    @DisplayName("getBookById: throws ResourceNotFoundException for unknown ID")
    void getBookById_notFound() {
        when(bookRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("deleteBook: soft-deletes existing book")
    void deleteBook_softDelete() {
        when(bookRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(savedBook));
        when(bookRepository.save(any())).thenReturn(savedBook);

        bookService.deleteBook(1L);

        assertThat(savedBook.getDeleted()).isTrue();
        verify(bookRepository).save(savedBook);
    }
}
