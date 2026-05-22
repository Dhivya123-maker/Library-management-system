import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { BookService } from '../../../core/services/book.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center gap-2 mb-4">
      <a routerLink="/books" class="btn btn-sm btn-outline-secondary">
        <i class="bi bi-arrow-left"></i>
      </a>
      <div>
        <h4 class="mb-0 fw-bold">{{ isEdit ? 'Edit Book' : 'Add New Book' }}</h4>
        <p class="text-muted mb-0 small">{{ isEdit ? 'Update book details' : 'Register a new book in the library' }}</p>
      </div>
    </div>

    @if (loadingBook()) {
      <div class="loading-overlay"><div class="spinner-border text-primary"></div></div>
    } @else {
      <div class="row justify-content-center">
        <div class="col-lg-8">
          <div class="form-card">
            <form [formGroup]="form" (ngSubmit)="onSubmit()">
              <div class="row g-3">

                <div class="col-md-6">
                  <label class="form-label">Title <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="title"
                         placeholder="e.g. Clean Code"
                         [class.is-invalid]="isInvalid('title')">
                  @if (isInvalid('title')) {
                    <div class="invalid-feedback">{{ getError('title') }}</div>
                  }
                </div>

                <div class="col-md-6">
                  <label class="form-label">Author <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="author"
                         placeholder="e.g. Robert C. Martin"
                         [class.is-invalid]="isInvalid('author')">
                  @if (isInvalid('author')) {
                    <div class="invalid-feedback">{{ getError('author') }}</div>
                  }
                </div>

                <div class="col-md-6">
                  <label class="form-label">ISBN <span class="text-danger">*</span></label>
                  <input type="text" class="form-control" formControlName="isbn"
                         placeholder="e.g. 9780132350884"
                         [class.is-invalid]="isInvalid('isbn')">
                  @if (isInvalid('isbn')) {
                    <div class="invalid-feedback">{{ getError('isbn') }}</div>
                  }
                </div>

                <div class="col-md-6">
                  <label class="form-label">Category</label>
                  <input type="text" class="form-control" formControlName="category"
                         placeholder="e.g. Software Engineering">
                </div>

                <div class="col-md-4">
                  <label class="form-label">Total Copies <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="totalCopies"
                         min="0" placeholder="0"
                         [class.is-invalid]="isInvalid('totalCopies')">
                  @if (isInvalid('totalCopies')) {
                    <div class="invalid-feedback">{{ getError('totalCopies') }}</div>
                  }
                </div>

                <div class="col-md-4">
                  <label class="form-label">Available Copies</label>
                  <input type="number" class="form-control" formControlName="availableCopies"
                         min="0" placeholder="Leave blank to match total"
                         [class.is-invalid]="isInvalid('availableCopies')">
                  @if (isInvalid('availableCopies')) {
                    <div class="invalid-feedback">{{ getError('availableCopies') }}</div>
                  }
                  <div class="form-text">Leave blank to equal total copies</div>
                </div>

                <div class="col-md-4">
                  <label class="form-label">Shelf Location</label>
                  <input type="text" class="form-control" formControlName="shelfLocation"
                         placeholder="e.g. A1-01">
                </div>

              </div>

              <hr class="my-4">

              <div class="d-flex gap-2 justify-content-end">
                <a routerLink="/books" class="btn btn-outline-secondary">Cancel</a>
                <button type="submit" class="btn btn-primary" [disabled]="submitting()">
                  @if (submitting()) {
                    <span class="spinner-border spinner-border-sm me-2"></span>
                  }
                  {{ isEdit ? 'Update Book' : 'Create Book' }}
                </button>
              </div>

            </form>
          </div>
        </div>
      </div>
    }
  `
})
export class BookFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly bookService = inject(BookService);
  private readonly toastService = inject(ToastService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  isEdit = false;
  bookId: number | null = null;
  loadingBook = signal(false);
  submitting = signal(false);

  form = this.fb.group({
    title:           ['', [Validators.required, Validators.maxLength(255)]],
    author:          ['', [Validators.required, Validators.maxLength(255)]],
    isbn:            ['', [Validators.required, Validators.maxLength(20)]],
    category:        [''],
    totalCopies:     [1,  [Validators.required, Validators.min(0)]],
    availableCopies: [null as number | null, [Validators.min(0)]],
    shelfLocation:   ['']
  }, { validators: this.copiesValidator });

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.bookId = +id;
      this.loadBook(this.bookId);
    }
  }

  loadBook(id: number) {
    this.loadingBook.set(true);
    this.bookService.getBook(id).subscribe({
      next: book => {
        this.form.patchValue({
          title: book.title,
          author: book.author,
          isbn: book.isbn,
          category: book.category ?? '',
          totalCopies: book.totalCopies,
          availableCopies: book.availableCopies,
          shelfLocation: book.shelfLocation ?? ''
        });
        this.loadingBook.set(false);
      },
      error: () => { this.loadingBook.set(false); this.router.navigate(['/books']); }
    });
  }

  onSubmit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting.set(true);

    const value = this.form.value;
    const request = {
      title: value.title!,
      author: value.author!,
      isbn: value.isbn!,
      category: value.category ?? undefined,
      totalCopies: value.totalCopies!,
      availableCopies: value.availableCopies ?? undefined,
      shelfLocation: value.shelfLocation ?? undefined
    };

    const op$ = this.isEdit
      ? this.bookService.updateBook(this.bookId!, request)
      : this.bookService.createBook(request);

    op$.subscribe({
      next: () => {
        this.toastService.success(`Book ${this.isEdit ? 'updated' : 'created'} successfully`);
        this.router.navigate(['/books']);
      },
      error: () => this.submitting.set(false)
    });
  }

  isInvalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c?.invalid && c.touched);
  }

  getError(field: string): string {
    const c = this.form.get(field);
    if (!c?.errors) return '';
    if (c.errors['required'])   return 'This field is required';
    if (c.errors['maxlength'])  return `Max ${c.errors['maxlength'].requiredLength} characters`;
    if (c.errors['min'])        return `Minimum value is ${c.errors['min'].min}`;
    return 'Invalid value';
  }

  private copiesValidator(group: AbstractControl): ValidationErrors | null {
    const total = group.get('totalCopies')?.value;
    const available = group.get('availableCopies')?.value;
    if (available !== null && available !== undefined && total !== null && available > total) {
      group.get('availableCopies')?.setErrors({ exceedsTotal: true });
      return { exceedsTotal: true };
    }
    return null;
  }
}
