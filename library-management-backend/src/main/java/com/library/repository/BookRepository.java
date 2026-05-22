package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbnAndDeletedFalse(String isbn);

    boolean existsByIsbnAndDeletedFalse(String isbn);

    boolean existsByIsbnAndDeletedFalseAndIdNot(String isbn, Long id);

    Optional<Book> findByIdAndDeletedFalse(Long id);

    @Query("""
            SELECT b FROM Book b
            WHERE b.deleted = false
            AND (:search IS NULL OR :search = ''
                OR LOWER(b.title)    LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(b.author)   LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(b.isbn)     LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(b.category) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:category IS NULL OR :category = '' OR LOWER(b.category) = LOWER(:category))
            """)
    Page<Book> searchBooks(@Param("search") String search,
                           @Param("category") String category,
                           Pageable pageable);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.deleted = false")
    long countActive();

    @Query("SELECT SUM(b.availableCopies) FROM Book b WHERE b.deleted = false")
    Long sumAvailableCopies();
}
