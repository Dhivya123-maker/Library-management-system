// ─── API Response wrapper ─────────────────────────────────────────
export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

// ─── Book ─────────────────────────────────────────────────────────
export interface Book {
  id: number;
  title: string;
  author: string;
  isbn: string;
  category?: string;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string;
  createdAt: string;
  updatedAt: string;
}

export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category?: string;
  totalCopies: number;
  availableCopies?: number;
  shelfLocation?: string;
}

// ─── Member ───────────────────────────────────────────────────────
export type MemberStatus = 'ACTIVE' | 'INACTIVE';

export interface Member {
  id: number;
  name: string;
  email: string;
  phone?: string;
  status: MemberStatus;
  createdAt: string;
  updatedAt: string;
}

export interface MemberRequest {
  name: string;
  email: string;
  phone?: string;
  status?: MemberStatus;
}

// ─── Transaction ──────────────────────────────────────────────────
export type TransactionStatus = 'ISSUED' | 'RETURNED' | 'OVERDUE';

export interface Transaction {
  id: number;
  bookId: number;
  bookTitle: string;
  bookIsbn: string;
  memberId: number;
  memberName: string;
  memberEmail: string;
  issuedAt: string;
  dueDate: string;
  returnedAt?: string;
  status: TransactionStatus;
  createdAt: string;
  updatedAt: string;
}

export interface IssueRequest {
  bookId: number;
  memberId: number;
}

// ─── Dashboard ────────────────────────────────────────────────────
export interface DashboardStats {
  totalBooks: number;
  totalMembers: number;
  activeMembers: number;
  totalAvailableCopies: number;
  activeIssues: number;
  overdueIssues: number;
  totalTransactions: number;
}

// ─── Pagination params ────────────────────────────────────────────
export interface PaginationParams {
  page: number;
  size: number;
  sortBy?: string;
  sortDir?: 'asc' | 'desc';
}
