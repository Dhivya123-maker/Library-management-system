import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-member-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './member-form.component.html',
  styleUrl: './member-form.component.scss'
})
export class MemberFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly memberService = inject(MemberService);
  private readonly toastService = inject(ToastService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  isEdit = false;
  memberId: number | null = null;
  loadingMember = signal(false);
  submitting = signal(false);

  form = this.fb.group({
    name:   ['', [Validators.required, Validators.maxLength(255)]],
    email:  ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    phone:  ['', [Validators.maxLength(20)]],
    status: ['ACTIVE']
  });

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.memberId = +id;
      this.loadMember(this.memberId);
    }
  }

  loadMember(id: number) {
    this.loadingMember.set(true);
    this.memberService.getMember(id).subscribe({
      next: member => {
        this.form.patchValue({
          name: member.name, email: member.email,
          phone: member.phone ?? '', status: member.status
        });
        this.loadingMember.set(false);
      },
      error: () => { this.loadingMember.set(false); this.router.navigate(['/members']); }
    });
  }

  onSubmit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting.set(true);

    const value = this.form.value;
    const request = {
      name: value.name!, email: value.email!,
      phone: value.phone ?? undefined,
      status: value.status as 'ACTIVE' | 'INACTIVE'
    };

    const op$ = this.isEdit
      ? this.memberService.updateMember(this.memberId!, request)
      : this.memberService.createMember(request);

    op$.subscribe({
      next: () => {
        this.toastService.success(`Member ${this.isEdit ? 'updated' : 'created'} successfully`);
        this.router.navigate(['/members']);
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
    if (c.errors['required'])  return 'This field is required';
    if (c.errors['email'])     return 'Enter a valid email address';
    if (c.errors['maxlength']) return `Max ${c.errors['maxlength'].requiredLength} characters`;
    return 'Invalid value';
  }
}
