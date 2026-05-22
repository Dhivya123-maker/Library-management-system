package com.library.controller;

import com.library.dto.request.IssueRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.TransactionResponse;
import com.library.entity.TransactionStatus;
import com.library.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Issue and return book APIs")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/issue")
    @Operation(summary = "Issue a book to a member")
    public ResponseEntity<ApiResponse<TransactionResponse>> issueBook(
            @Valid @RequestBody IssueRequest request) {
        TransactionResponse response = transactionService.issueBook(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Book issued successfully", response));
    }

    @PatchMapping("/{id}/return")
    @Operation(summary = "Return a previously issued book")
    public ResponseEntity<ApiResponse<TransactionResponse>> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully",
                transactionService.returnBook(id)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getTransactionById(id)));
    }

    @GetMapping
    @Operation(summary = "Search/list transactions with optional filters")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> searchTransactions(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<TransactionResponse> transactions = transactionService.searchTransactions(
                memberId, bookId, status,
                PageRequest.of(page, size, Sort.by("issuedAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @PostMapping("/sync-overdue")
    @Operation(summary = "Manually trigger overdue sync (scheduled automatically)")
    public ResponseEntity<ApiResponse<Integer>> syncOverdue() {
        int count = transactionService.syncOverdueTransactions();
        return ResponseEntity.ok(ApiResponse.success("Overdue sync completed", count));
    }
}
