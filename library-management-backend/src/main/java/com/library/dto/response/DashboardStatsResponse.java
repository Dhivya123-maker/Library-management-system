package com.library.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsResponse {
    private long totalBooks;
    private long totalMembers;
    private long activeMembers;
    private long totalAvailableCopies;
    private long activeIssues;
    private long overdueIssues;
    private long totalTransactions;
}
