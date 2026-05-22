import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TransactionService } from '../../../core/services/transaction.service';
import { ToastService } from '../../../core/services/toast.service';
import { Page, Transaction, TransactionStatus } from '../../../shared/models/models';

@Component({
  selector: 'app-transaction-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './transaction-list.component.html',
  styleUrl: './transaction-list.component.scss'
})
export class TransactionListComponent implements OnInit {
  private readonly txService = inject(TransactionService);
  private readonly toastService = inject(ToastService);
  private readonly route = inject(ActivatedRoute);

  page = signal<Page<Transaction> | null>(null);
  loading = signal(true);
  returning = signal(false);
  currentPage = signal(0);
  statusFilter = '';
  memberIdFilter: number | null = null;
  bookIdFilter: number | null = null;
  txToReturn = signal<Transaction | null>(null);

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      if (params['memberId']) this.memberIdFilter = +params['memberId'];
      if (params['bookId'])   this.bookIdFilter   = +params['bookId'];
      if (params['status'])   this.statusFilter   = params['status'];
      this.loadTransactions();
    });
  }

  loadTransactions() {
    this.loading.set(true);
    this.txService.getTransactions({
      status:   (this.statusFilter as TransactionStatus) || undefined,
      memberId: this.memberIdFilter ?? undefined,
      bookId:   this.bookIdFilter   ?? undefined,
      page:     this.currentPage(),
      size:     10
    }).subscribe({
      next: page => { this.page.set(page); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  search() { this.currentPage.set(0); this.loadTransactions(); }

  clearFilters() {
    this.statusFilter = '';
    this.memberIdFilter = null;
    this.bookIdFilter = null;
    this.search();
  }

  goToPage(p: number) { this.currentPage.set(p); this.loadTransactions(); }
  confirmReturn(tx: Transaction) { this.txToReturn.set(tx); }

  isOverdue(tx: Transaction): boolean {
    return tx.status !== 'RETURNED' && new Date(tx.dueDate) < new Date();
  }

  returnBook() {
    const tx = this.txToReturn()!;
    this.returning.set(true);
    this.txService.returnBook(tx.id).subscribe({
      next: () => {
        this.toastService.success(`"${tx.bookTitle}" returned successfully`);
        this.txToReturn.set(null);
        this.returning.set(false);
        this.loadTransactions();
      },
      error: () => { this.returning.set(false); this.txToReturn.set(null); }
    });
  }

  pageNumbers(): number[] {
    return Array.from({ length: this.page()?.totalPages ?? 0 }, (_, i) => i);
  }
}
