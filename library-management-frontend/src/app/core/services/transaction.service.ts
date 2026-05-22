import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, IssueRequest, Page, Transaction, TransactionStatus } from '../../shared/models/models';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/transactions`;

  getTransactions(params: {
    memberId?: number;
    bookId?: number;
    status?: TransactionStatus;
    page?: number;
    size?: number;
  }): Observable<Page<Transaction>> {
    let httpParams = new HttpParams();
    if (params.memberId) httpParams = httpParams.set('memberId', params.memberId);
    if (params.bookId)   httpParams = httpParams.set('bookId', params.bookId);
    if (params.status)   httpParams = httpParams.set('status', params.status);
    httpParams = httpParams
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 10);

    return this.http.get<ApiResponse<Page<Transaction>>>(this.base, { params: httpParams })
      .pipe(map(r => r.data));
  }

  getTransaction(id: number): Observable<Transaction> {
    return this.http.get<ApiResponse<Transaction>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  issueBook(request: IssueRequest): Observable<Transaction> {
    return this.http.post<ApiResponse<Transaction>>(`${this.base}/issue`, request)
      .pipe(map(r => r.data));
  }

  returnBook(transactionId: number): Observable<Transaction> {
    return this.http.patch<ApiResponse<Transaction>>(`${this.base}/${transactionId}/return`, {})
      .pipe(map(r => r.data));
  }
}
