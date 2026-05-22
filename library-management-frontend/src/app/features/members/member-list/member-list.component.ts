import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';
import { Member, MemberStatus, Page } from '../../../shared/models/models';

@Component({
  selector: 'app-member-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './member-list.component.html',
  styleUrl: './member-list.component.scss'
})
export class MemberListComponent implements OnInit {
  private readonly memberService = inject(MemberService);
  private readonly toastService = inject(ToastService);

  page = signal<Page<Member> | null>(null);
  loading = signal(true);
  currentPage = signal(0);
  searchQuery = '';
  statusFilter = '';
  memberToDeactivate = signal<Member | null>(null);

  ngOnInit() { this.loadMembers(); }

  loadMembers() {
    this.loading.set(true);
    this.memberService.getMembers({
      search: this.searchQuery || undefined,
      status: (this.statusFilter as MemberStatus) || undefined,
      page: this.currentPage(),
      size: 10
    }).subscribe({
      next: page => { this.page.set(page); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }

  search() { this.currentPage.set(0); this.loadMembers(); }
  clearFilters() { this.searchQuery = ''; this.statusFilter = ''; this.search(); }
  goToPage(p: number) { this.currentPage.set(p); this.loadMembers(); }
  confirmDeactivate(member: Member) { this.memberToDeactivate.set(member); }

  deactivateMember() {
    const member = this.memberToDeactivate()!;
    this.memberService.deactivateMember(member.id).subscribe({
      next: () => {
        this.toastService.success(`${member.name} has been deactivated`);
        this.memberToDeactivate.set(null);
        this.loadMembers();
      },
      error: () => this.memberToDeactivate.set(null)
    });
  }

  pageNumbers(): number[] {
    return Array.from({ length: this.page()?.totalPages ?? 0 }, (_, i) => i);
  }
}
