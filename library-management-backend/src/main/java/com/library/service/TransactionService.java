package com.library.service;

import com.library.dto.request.IssueRequest;
import com.library.dto.response.TransactionResponse;
import com.library.entity.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    TransactionResponse issueBook(IssueRequest request);

    TransactionResponse returnBook(Long transactionId);

    TransactionResponse getTransactionById(Long id);

    Page<TransactionResponse> searchTransactions(Long memberId, Long bookId,
                                                 TransactionStatus status, Pageable pageable);

    int syncOverdueTransactions();
}
