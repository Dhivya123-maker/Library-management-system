import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, Member, MemberRequest, MemberStatus, Page } from '../../shared/models/models';

@Injectable({ providedIn: 'root' })
export class MemberService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/members`;

  getMembers(params: {
    search?: string;
    status?: MemberStatus;
    page?: number;
    size?: number;
    sortBy?: string;
    sortDir?: string;
  }): Observable<Page<Member>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.status) httpParams = httpParams.set('status', params.status);
    httpParams = httpParams
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 10)
      .set('sortBy', params.sortBy ?? 'name')
      .set('sortDir', params.sortDir ?? 'asc');

    return this.http.get<ApiResponse<Page<Member>>>(this.base, { params: httpParams })
      .pipe(map(r => r.data));
  }

  getMember(id: number): Observable<Member> {
    return this.http.get<ApiResponse<Member>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  createMember(request: MemberRequest): Observable<Member> {
    return this.http.post<ApiResponse<Member>>(this.base, request)
      .pipe(map(r => r.data));
  }

  updateMember(id: number, request: MemberRequest): Observable<Member> {
    return this.http.put<ApiResponse<Member>>(`${this.base}/${id}`, request)
      .pipe(map(r => r.data));
  }

  deactivateMember(id: number): Observable<Member> {
    return this.http.patch<ApiResponse<Member>>(`${this.base}/${id}/deactivate`, {})
      .pipe(map(r => r.data));
  }
}
