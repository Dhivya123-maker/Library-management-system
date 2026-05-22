package com.library.service;

import com.library.dto.request.BookRequest;
import com.library.dto.response.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {

    BookResponse createBook(BookRequest request);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    BookResponse getBookById(Long id);

    Page<BookResponse> searchBooks(String search, String category, Pageable pageable);
}
