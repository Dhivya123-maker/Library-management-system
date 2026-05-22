package com.library.repository;

import com.library.entity.Transaction;
import com.library.entity.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Check if a member has an active (unreturned) issue for a specific book */
    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, TransactionStatus status);

    /** Count active issues for a member */
    long countByMemberIdAndStatus(Long memberId, TransactionStatus status);

    /** Find active issue for a book+member combination */
    Optional<Transaction> findByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, TransactionStatus status);

    /** Get all transactions for a member */
    Page<Transaction> findByMemberId(Long memberId, Pageable pageable);

    /** Get all transactions for a book */
    Page<Transaction> findByBookId(Long bookId, Pageable pageable);

    /** Bulk update overdue transactions */
    @Modifying
    @Query("""
            UPDATE Transaction t SET t.status = 'OVERDUE'
            WHERE t.status = 'ISSUED'
            AND t.dueDate < :now
            """)
    int markOverdueTransactions(@Param("now") LocalDateTime now);

    /** Search transactions with filters */
    @Query("""
            SELECT t FROM Transaction t
            JOIN FETCH t.book b
            JOIN FETCH t.member m
            WHERE (:memberId IS NULL OR t.member.id = :memberId)
            AND (:bookId IS NULL OR t.book.id = :bookId)
            AND (:status IS NULL OR t.status = :status)
            ORDER BY t.issuedAt DESC
            """)
    Page<Transaction> searchTransactions(@Param("memberId") Long memberId,
                                         @Param("bookId") Long bookId,
                                         @Param("status") TransactionStatus status,
                                         Pageable pageable);

    /** Overdue records whose due date has passed but are still ISSUED */
    List<Transaction> findByStatusAndDueDateBefore(TransactionStatus status, LocalDateTime dateTime);

    long countByStatus(TransactionStatus status);
}
