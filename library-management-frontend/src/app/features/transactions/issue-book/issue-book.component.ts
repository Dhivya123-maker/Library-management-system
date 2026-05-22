import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, Subject, switchMap } from 'rxjs';
import { TransactionService } from '../../../core/services/transaction.service';
import { BookService } from '../../../core/services/book.service';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';
import { Book, Member, Transaction } from '../../../shared/models/models';

@Component({
  selector: 'app-issue-book',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterLink],
  templateUrl: './issue-book.component.html',
  styleUrl: './issue-book.component.scss'
})
export class IssueBookComponent {
  private readonly fb = inject(FormBuilder);
  private readonly txService = inject(TransactionService);
  private readonly bookService = inject(BookService);
  private readonly memberService = inject(MemberService);
  private readonly toastService = inject(ToastService);
  private readonly router = inject(Router);

  form = this.fb.group({
    bookId:   [null as number | null, Validators.required],
    memberId: [null as number | null, Validators.required]
  });

  bookSearch = '';
  memberSearch = '';
  bookSearchResults = signal<Book[]>([]);
  memberSearchResults = signal<Member[]>([]);
  selectedBook = signal<Book | null>(null);
  selectedMember = signal<Member | null>(null);
  submitting = signal(false);
  issuedTransaction = signal<Transaction | null>(null);

  private bookSearch$ = new Subject<string>();
  private memberSearch$ = new Subject<string>();

  constructor() {
    this.bookSearch$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(q => this.bookService.getBooks({ search: q, size: 8 }))
    ).subscribe(page => this.bookSearchResults.set(page.content));

    this.memberSearch$.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(q => this.memberService.getMembers({ search: q, size: 8 }))
    ).subscribe(page => this.memberSearchResults.set(page.content));
  }

  onBookSearch(q: string) {
    this.selectedBook.set(null);
    this.form.patchValue({ bookId: null });
    if (q.trim().length >= 2) this.bookSearch$.next(q);
    else this.bookSearchResults.set([]);
  }

  onMemberSearch(q: string) {
    this.selectedMember.set(null);
    this.form.patchValue({ memberId: null });
    if (q.trim().length >= 2) this.memberSearch$.next(q);
    else this.memberSearchResults.set([]);
  }

  selectBook(book: Book) {
    if (book.availableCopies === 0) {
      this.toastService.warning('No available copies for this book');
      return;
    }
    this.selectedBook.set(book);
    this.form.patchValue({ bookId: book.id });
    this.bookSearchResults.set([]);
  }

  selectMember(member: Member) {
    if (member.status === 'INACTIVE') {
      this.toastService.warning('Cannot issue to an inactive member');
      return;
    }
    this.selectedMember.set(member);
    this.form.patchValue({ memberId: member.id });
    this.memberSearchResults.set([]);
  }

  clearBook() {
    this.selectedBook.set(null);
    this.bookSearch = '';
    this.bookSearchResults.set([]);
    this.form.patchValue({ bookId: null });
  }

  clearMember() {
    this.selectedMember.set(null);
    this.memberSearch = '';
    this.memberSearchResults.set([]);
    this.form.patchValue({ memberId: null });
  }

  onSubmit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting.set(true);

    this.txService.issueBook({
      bookId:   this.form.value.bookId!,
      memberId: this.form.value.memberId!
    }).subscribe({
      next: tx => {
        this.issuedTransaction.set(tx);
        this.submitting.set(false);
      },
      error: () => this.submitting.set(false)
    });
  }

  reset() {
    this.issuedTransaction.set(null);
    this.form.reset();
    this.clearBook();
    this.clearMember();
  }
}
