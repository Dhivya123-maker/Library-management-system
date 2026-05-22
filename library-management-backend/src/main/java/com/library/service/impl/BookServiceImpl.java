package com.library.service.impl;

import com.library.dto.request.BookRequest;
import com.library.dto.response.BookResponse;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        log.debug("Creating book with ISBN: {}", request.getIsbn());

        if (bookRepository.existsByIsbnAndDeletedFalse(request.getIsbn())) {
            throw new DuplicateResourceException("Book", "ISBN", request.getIsbn());
        }

        validateCopies(request.getTotalCopies(),
                request.getAvailableCopies() != null ? request.getAvailableCopies() : request.getTotalCopies());

        Book book = bookMapper.toEntity(request);
        Book saved = bookRepository.save(book);
        log.info("Created book id={}, isbn={}", saved.getId(), saved.getIsbn());
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        log.debug("Updating book id={}", id);

        Book book = findActiveBookById(id);

        if (bookRepository.existsByIsbnAndDeletedFalseAndIdNot(request.getIsbn(), id)) {
            throw new DuplicateResourceException("Book", "ISBN", request.getIsbn());
        }

        int newAvailable = request.getAvailableCopies() != null
                ? request.getAvailableCopies()
                : book.getAvailableCopies();
        validateCopies(request.getTotalCopies(), newAvailable);

        // If total copies decrease, ensure available doesn't exceed new total
        if (newAvailable > request.getTotalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies");
        }

        bookMapper.updateEntity(book, request);
        if (request.getAvailableCopies() != null) {
            book.setAvailableCopies(request.getAvailableCopies());
        }

        Book saved = bookRepository.save(book);
        log.info("Updated book id={}", saved.getId());
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        log.debug("Soft-deleting book id={}", id);
        Book book = findActiveBookById(id);
        book.setDeleted(true);
        bookRepository.save(book);
        log.info("Soft-deleted book id={}", id);
    }

    @Override
    public BookResponse getBookById(Long id) {
        return bookMapper.toResponse(findActiveBookById(id));
    }

    @Override
    public Page<BookResponse> searchBooks(String search, String category, Pageable pageable) {
        return bookRepository.searchBooks(search, category, pageable)
                .map(bookMapper::toResponse);
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private Book findActiveBookById(Long id) {
        return bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    private void validateCopies(int total, int available) {
        if (total < 0) {
            throw new BusinessException("Total copies must be >= 0");
        }
        if (available < 0) {
            throw new BusinessException("Available copies must be >= 0");
        }
        if (available > total) {
            throw new BusinessException("Available copies cannot exceed total copies");
        }
    }
}
