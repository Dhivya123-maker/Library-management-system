package com.library.service.impl;

import com.library.dto.response.DashboardStatsResponse;
import com.library.entity.MemberStatus;
import com.library.entity.TransactionStatus;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import com.library.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public DashboardStatsResponse getStats() {
        Long availableCopies = bookRepository.sumAvailableCopies();
        return DashboardStatsResponse.builder()
                .totalBooks(bookRepository.countActive())
                .totalMembers(memberRepository.count())
                .activeMembers(memberRepository.countByStatus(MemberStatus.ACTIVE))
                .totalAvailableCopies(availableCopies != null ? availableCopies : 0L)
                .activeIssues(transactionRepository.countByStatus(TransactionStatus.ISSUED))
                .overdueIssues(transactionRepository.countByStatus(TransactionStatus.OVERDUE))
                .totalTransactions(transactionRepository.count())
                .build();
    }
}
