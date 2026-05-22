import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent),
    title: 'Dashboard'
  },
  {
    path: 'books',
    loadComponent: () =>
      import('./features/books/book-list/book-list.component').then(m => m.BookListComponent),
    title: 'Books'
  },
  {
    path: 'books/new',
    loadComponent: () =>
      import('./features/books/book-form/book-form.component').then(m => m.BookFormComponent),
    title: 'Add Book'
  },
  {
    path: 'books/:id/edit',
    loadComponent: () =>
      import('./features/books/book-form/book-form.component').then(m => m.BookFormComponent),
    title: 'Edit Book'
  },
  {
    path: 'members',
    loadComponent: () =>
      import('./features/members/member-list/member-list.component').then(m => m.MemberListComponent),
    title: 'Members'
  },
  {
    path: 'members/new',
    loadComponent: () =>
      import('./features/members/member-form/member-form.component').then(m => m.MemberFormComponent),
    title: 'Add Member'
  },
  {
    path: 'members/:id/edit',
    loadComponent: () =>
      import('./features/members/member-form/member-form.component').then(m => m.MemberFormComponent),
    title: 'Edit Member'
  },
  {
    path: 'transactions',
    loadComponent: () =>
      import('./features/transactions/transaction-list/transaction-list.component').then(m => m.TransactionListComponent),
    title: 'Transactions'
  },
  {
    path: 'transactions/issue',
    loadComponent: () =>
      import('./features/transactions/issue-book/issue-book.component').then(m => m.IssueBookComponent),
    title: 'Issue Book'
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];