import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { BookService } from '../../../core/services/book.service';
import { ToastService } from '../../../core/services/toast.service';
import { Book, Page } from '../../../shared/models/models';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './book-list.component.html',
  styleUrl: './book-list.component.scss'
})
export class BookListComponent implements OnInit {
  private readonly bookService = inject(BookService);
  private readonly toastService = inject(ToastService);

  page = signal<Page<Book> | null>(null);
  loading = signal(true);
  currentPage = signal(0);
  searchQuery = '';
  categoryFilter = '';
  bookToDelete = signal<Book | null>(null);

  ngOnInit() { this.loadBooks(); }

  loadBooks() {
    this.loading.set(true);
    this.bookService.getBooks({
      search: this.searchQuery || undefined,
      category: this.categoryFilter || undefined,
      page: this.currentPage(),
      size: 10
    }).subscribe({
      next: page => { this.page.set(page); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  search() { this.currentPage.set(0); this.loadBooks(); }
  clearFilters() { this.searchQuery = ''; this.categoryFilter = ''; this.search(); }
  goToPage(p: number) { this.currentPage.set(p); this.loadBooks(); }
  confirmDelete(book: Book) { this.bookToDelete.set(book); }

  deleteBook() {
    const book = this.bookToDelete()!;
    this.bookService.deleteBook(book.id).subscribe({
      next: () => {
        this.toastService.success(`"${book.title}" deleted successfully`);
        this.bookToDelete.set(null);
        this.loadBooks();
      }
    });
  }

  pageNumbers(): number[] {
    return Array.from({ length: this.page()?.totalPages ?? 0 }, (_, i) => i);
  }
}
