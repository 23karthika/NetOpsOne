import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, MatIconModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
})
export class LoginComponent implements OnInit {
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snack = inject(MatSnackBar);

  hide = signal(true);
  loading = signal(false);
  errorMsg = signal<string | null>(null);

  loginForm = new FormGroup({
    email: new FormControl('', [
      Validators.required,
      Validators.pattern(/^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/),
    ]),
    password: new FormControl('', [
      Validators.required,
      Validators.minLength(4),
    ]),
  });

  get email() {
    return this.loginForm.get('email');
  }
  get password() {
    return this.loginForm.get('password');
  }

  ngOnInit() {
    if (this.route.snapshot.queryParamMap.get('reason') === 'expired') {
      this.errorMsg.set('Your session has expired. Please sign in again.');
    }
  }

  submit() {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.errorMsg.set(null);
    this.loading.set(true);
    this.auth
      .login({
        email: this.loginForm.value.email!,
        password: this.loginForm.value.password!,
      })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.snack.open('Welcome back!', 'OK', { duration: 2000 });
          this.router.navigate(['/dashboard']);
        },
        error: (err: any) => {
          this.loading.set(false);
          this.errorMsg.set(this.explainError(err));
        },
      });
  }

  togglePassword() {
    this.hide.update((v) => !v);
  }

  private explainError(err: any): string {
  const status = err?.status ?? 0;
  const body = typeof err?.error === 'string' ? err.error : (err?.error?.message ?? '');
  switch (status) {
    case 0:
      return 'Cannot reach the backend. Is the API gateway running on port 8082?';
    case 401:
      if (body.toLowerCase().includes('bad credentials'))
        return 'Account not found. This account may have been deleted.';
      return body || 'Wrong email or password.';
    case 403:
      return body || 'Account inactive or suspended. Contact an admin.';
    case 404:
      return 'Login endpoint not found — gateway misconfigured.';
    case 500:
      if (body.toLowerCase().includes('bad credentials'))
        return 'Account not found. This account may have been deleted.';
      return 'Server error. Please try again later.';
    case 503:
      return 'Service unavailable. Wait ~30 seconds for Eureka registration.';
    default:
      return `Login failed (HTTP ${status}). ${body}`.trim();
    }
  }
}