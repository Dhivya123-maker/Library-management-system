package com.library.service.impl;

import com.library.config.LibraryProperties;
import com.library.dto.request.IssueRequest;
import com.library.dto.response.TransactionResponse;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.TransactionMapper;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import com.library.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionMapper transactionMapper;
    private final LibraryProperties libraryProperties;

    @Override
    @Transactional
    public TransactionResponse issueBook(IssueRequest request) {
        log.debug("Issuing book id={} to member id={}", request.getBookId(), request.getMemberId());

        Book book = findActiveBook(request.getBookId());
        Member member = findActiveMember(request.getMemberId());

        // Rule: member must be active
        if (!member.isActive()) {
            throw new BusinessException("Cannot issue book to an INACTIVE member: " + member.getName());
        }

        // Rule: book must have available copies
        if (!book.hasAvailableCopies()) {
            throw new BusinessException(
                    "No available copies for book: '" + book.getTitle() + "'. All copies are currently issued.");
        }

        // Rule: member cannot issue the same book twice without returning
        boolean alreadyIssued = transactionRepository
                .existsByBookIdAndMemberIdAndStatus(book.getId(), member.getId(), TransactionStatus.ISSUED);
        if (alreadyIssued) {
            throw new BusinessException(
                    "Member '" + member.getName() + "' already has an active issue for book: '" + book.getTitle() + "'");
        }

        // Rule: member cannot exceed max books limit
        long activeCount = transactionRepository.countByMemberIdAndStatus(member.getId(), TransactionStatus.ISSUED);
        if (activeCount >= libraryProperties.getMaxBooksPerMember()) {
            throw new BusinessException(
                    "Member '" + member.getName() + "' has reached the maximum limit of "
                    + libraryProperties.getMaxBooksPerMember() + " active issued book(s).");
        }

        // Decrement available copies (entity method guards against invalid state)
        book.decrementAvailableCopies();
        bookRepository.save(book);

        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = Transaction.builder()
                .book(book)
                .member(member)
                .issuedAt(now)
                .dueDate(now.plusDays(libraryProperties.getDefaultLoanDays()))
                .status(TransactionStatus.ISSUED)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Issued transaction id={}, book='{}', member='{}'",
                saved.getId(), book.getTitle(), member.getName());
        return transactionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse returnBook(Long transactionId) {
        log.debug("Returning transaction id={}", transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", transactionId));

        if (transaction.isReturned()) {
            throw new BusinessException("This book has already been returned (transaction id: " + transactionId + ")");
        }

        Book book = transaction.getBook();
        book.incrementAvailableCopies();
        bookRepository.save(book);

        transaction.setReturnedAt(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.RETURNED);
        Transaction saved = transactionRepository.save(transaction);

        log.info("Returned transaction id={}, book='{}', member='{}'",
                saved.getId(), book.getTitle(), transaction.getMember().getName());
        return transactionMapper.toResponse(saved);
    }

    @Override
    public TransactionResponse getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
        return transactionMapper.toResponse(transaction);
    }

    @Override
    public Page<TransactionResponse> searchTransactions(Long memberId, Long bookId,
                                                        TransactionStatus status, Pageable pageable) {
        return transactionRepository.searchTransactions(memberId, bookId, status, pageable)
                .map(transactionMapper::toResponse);
    }

    @Override
    @Transactional
    @Scheduled(fixedDelayString = "PT1H") // runs every hour
    public int syncOverdueTransactions() {
        int updated = transactionRepository.markOverdueTransactions(LocalDateTime.now());
        if (updated > 0) {
            log.info("Marked {} transaction(s) as OVERDUE", updated);
        }
        return updated;
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private Book findActiveBook(Long bookId) {
        return bookRepository.findByIdAndDeletedFalse(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
    }

    private Member findActiveMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", memberId));
    }
}
