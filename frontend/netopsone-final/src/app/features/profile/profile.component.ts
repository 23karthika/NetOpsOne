import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, ReactiveFormsModule, FormBuilder, FormGroup, Validators, ValidationErrors } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDividerModule } from '@angular/material/divider';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';

import { HttpClient } from '@angular/common/http';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { User } from '../../core/models/user.model';
import { environment } from '../../../environments/environment';

function passwordMatch(g: AbstractControl): ValidationErrors | null {
  return g.get('newPassword')?.value === g.get('confirmPassword')?.value
    ? null : { mismatch: true };
}

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule,
    MatIconModule, MatProgressBarModule, MatDividerModule, MatChipsModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css',
})
export class ProfileComponent implements OnInit {
  private api    = inject(ApiService);
  private http   = inject(HttpClient);
  protected auth = inject(AuthService);
  private router = inject(Router);
  private snack  = inject(MatSnackBar);
  private fb     = inject(FormBuilder);

  // ── State ──────────────────────────────────────────────────────────
  user           = signal<User | null>(null);
  loading        = signal(true);
  profileSaving  = signal(false);
  pwdSaving      = signal(false);
  profileMsg     = signal<string | null>(null);
  profileError   = signal(false);
  pwdMsg         = signal<string | null>(null);
  pwdError       = signal(false);
  hideNew        = signal(true);

  // ── Forms ──────────────────────────────────────────────────────────
  profileForm: FormGroup = this.fb.group({
    name:  ['', [Validators.required, Validators.minLength(6), Validators.maxLength(15)]],
    phone: ['', [Validators.pattern(/^\d{10}$/)]],
  });

  pwdForm: FormGroup = this.fb.group({
    newPassword:     ['', [Validators.required, Validators.minLength(8),
                      Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()\-_=+]).+$/)]],
    confirmPassword: ['', Validators.required],
  }, { validators: passwordMatch });

  // ── Derived ────────────────────────────────────────────────────────
  initials = computed(() => {
    const u = this.user();
    if (!u?.name) return '?';
    return u.name.split(/\s+/).map(p => p[0]).slice(0, 2).join('').toUpperCase();
  });

  roleClass(): string {
    return ({ ADMIN: 'admin', MANAGER: 'manager', NETWORK_ENGINEER: 'network',
              FIELD_ENGINEER: 'field', AUDITOR: 'auditor' } as Record<string, string>)
      [this.user()?.role ?? ''] ?? 'auditor';
  }

  pf(n: string)  { return this.profileForm.get(n)!; }
  pf2(n: string) { return this.pwdForm.get(n)!; }

  strengthPct(): number {
    const p: string = this.pf2('newPassword').value || '';
    let s = 0;
    if (p.length >= 8)              s += 25;
    if (/[A-Z]/.test(p))            s += 25;
    if (/\d/.test(p))               s += 25;
    if (/[!@#$%^&*\-_=+]/.test(p)) s += 25;
    return s;
  }

  strengthLabel(): string {
    const p = this.strengthPct();
    if (p <= 25) return 'weak';
    if (p <= 50) return 'fair';
    if (p <= 75) return 'good';
    return 'strong';
  }

  // ── Lifecycle ──────────────────────────────────────────────────────
  ngOnInit() { this.loadUser(); }

  private loadUser() {
    const myEmail = this.auth.email();
    if (!myEmail) {
      this.loading.set(false);
      return;
    }
    this.loading.set(true);
    this.api.users().subscribe({
      next: (list) => {
        const me = (list as User[]).find(u => u.email === myEmail) ?? null;
        this.user.set(me);
        if (me) {
          this.profileForm.patchValue({ name: me.name ?? '', phone: me.phone ?? '' });
        }
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  // ── Actions ────────────────────────────────────────────────────────
  saveProfile() {
    if (this.profileForm.invalid) { this.profileForm.markAllAsTouched(); return; }
    const me = this.user();
    if (!me) return;

    this.profileSaving.set(true);
    this.profileMsg.set(null);
    const { name, phone } = this.profileForm.value;

    // UserRequestDto has @NotEmpty on email + password — include them to pass bean validation
    const body = { name, phone: phone || '', email: me.email, password: '__profile_update__', role: me.role };

    this.http.put(`${environment.apiUrl}/update-profile?email=${encodeURIComponent(me.email)}`, body, { responseType: 'text' }).subscribe({
      next: (text) => {
        this.profileSaving.set(false);
        this.profileError.set(false);
        this.profileMsg.set(text || 'Profile updated successfully.');
        this.user.set({ ...me, name, phone });
        this.snack.open('Profile saved', 'OK', { duration: 2500 });
      },
      error: (err) => {
        this.profileSaving.set(false);
        this.profileError.set(true);
        this.profileMsg.set(typeof err?.error === 'string' ? err.error : (err?.error?.message ?? 'Save failed.'));
      },
    });
  }

  changePassword() {
    if (this.pwdForm.invalid) { this.pwdForm.markAllAsTouched(); return; }
    const me = this.user();
    if (!me) return;

    this.pwdSaving.set(true);
    this.pwdMsg.set(null);

    this.auth.forgotPassword({ email: me.email, newPassword: this.pf2('newPassword').value })
      .subscribe({
        next: () => {
          this.pwdSaving.set(false);
          this.pwdError.set(false);
          this.pwdForm.reset();
          this.snack.open('Password updated — please log in again', 'OK', { duration: 4000 });
          setTimeout(() => { this.auth.logout(); this.router.navigate(['/login']); }, 1500);
        },
        error: (err) => {
          this.pwdSaving.set(false);
          this.pwdError.set(true);
          this.pwdMsg.set(typeof err?.error === 'string' ? err.error : (err?.error?.message ?? 'Password change failed.'));
        },
      });
  }
}