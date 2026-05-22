package com.library.service;

import com.library.config.LibraryProperties;
import com.library.dto.request.IssueRequest;
import com.library.dto.response.TransactionResponse;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.mapper.TransactionMapper;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import com.library.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @Mock BookRepository bookRepository;
    @Mock MemberRepository memberRepository;
    @Mock TransactionMapper transactionMapper;
    @Mock LibraryProperties libraryProperties;
    @InjectMocks TransactionServiceImpl transactionService;

    private Book book;
    private Member member;
    private IssueRequest issueRequest;

    @BeforeEach
    void setUp() {
        book = Book.builder()
                .id(1L).title("Clean Code").isbn("ISBN")
                .totalCopies(3).availableCopies(3).deleted(false).build();

        member = Member.builder()
                .id(1L).name("Alice").email("alice@test.com")
                .status(MemberStatus.ACTIVE).build();

        issueRequest = new IssueRequest();
        issueRequest.setBookId(1L);
        issueRequest.setMemberId(1L);

        lenient().when(libraryProperties.getDefaultLoanDays()).thenReturn(14);
        lenient().when(libraryProperties.getMaxBooksPerMember()).thenReturn(5);
    }

    @Test
    @DisplayName("issueBook: success when book available and member active")
    void issueBook_success() {
        when(bookRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(transactionRepository.existsByBookIdAndMemberIdAndStatus(1L, 1L, TransactionStatus.ISSUED))
                .thenReturn(false);
        when(transactionRepository.countByMemberIdAndStatus(1L, TransactionStatus.ISSUED)).thenReturn(0L);

        Transaction saved = Transaction.builder()
                .id(1L).book(book).member(member)
                .issuedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(14))
                .status(TransactionStatus.ISSUED).build();

        when(transactionRepository.save(any())).thenReturn(saved);
        when(transactionMapper.toResponse(any())).thenReturn(new TransactionResponse());

        TransactionResponse result = transactionService.issueBook(issueRequest);

        assertThat(result).isNotNull();
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        verify(bookRepository).save(book);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("issueBook: throws BusinessException when no copies available")
    void issueBook_noCopies() {
        book.setAvailableCopies(0);
        when(bookRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> transactionService.issueBook(issueRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("No available copies");
    }

    @Test
    @DisplayName("issueBook: throws BusinessException when member already has book")
    void issueBook_alreadyIssued() {
        when(bookRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(transactionRepository.existsByBookIdAndMemberIdAndStatus(1L, 1L, TransactionStatus.ISSUED))
                .thenReturn(true);

        assertThatThrownBy(() -> transactionService.issueBook(issueRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already has an active issue");
    }

    @Test
    @DisplayName("issueBook: throws BusinessException when member is inactive")
    void issueBook_inactiveMember() {
        member.setStatus(MemberStatus.INACTIVE);
        when(bookRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> transactionService.issueBook(issueRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("INACTIVE");
    }

    @Test
    @DisplayName("returnBook: throws BusinessException for already-returned transaction")
    void returnBook_alreadyReturned() {
        Transaction tx = Transaction.builder()
                .id(1L).book(book).member(member)
                .status(TransactionStatus.RETURNED).build();
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(tx));

        assertThatThrownBy(() -> transactionService.returnBook(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already been returned");
    }
}