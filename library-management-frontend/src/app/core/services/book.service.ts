import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, Book, BookRequest, Page } from '../../shared/models/models';

@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/books`;

  getBooks(params: {
    search?: string;
    category?: string;
    page?: number;
    size?: number;
    sortBy?: string;
    sortDir?: string;
  }): Observable<Page<Book>> {
    let httpParams = new HttpParams();
    if (params.search)   httpParams = httpParams.set('search', params.search);
    if (params.category) httpParams = httpParams.set('category', params.category);
    httpParams = httpParams
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 10)
      .set('sortBy', params.sortBy ?? 'title')
      .set('sortDir', params.sortDir ?? 'asc');

    return this.http.get<ApiResponse<Page<Book>>>(this.base, { params: httpParams })
      .pipe(map(r => r.data));
  }

  getBook(id: number): Observable<Book> {
    return this.http.get<ApiResponse<Book>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  createBook(request: BookRequest): Observable<Book> {
    return this.http.post<ApiResponse<Book>>(this.base, request)
      .pipe(map(r => r.data));
  }

  updateBook(id: number, request: BookRequest): Observable<Book> {
    return this.http.put<ApiResponse<Book>>(`${this.base}/${id}`, request)
      .pipe(map(r => r.data));
  }

  deleteBook(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.base}/${id}`)
      .pipe(map(() => void 0));
  }
}
