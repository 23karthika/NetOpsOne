import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink, 
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './forgot-password.component.html',
  styleUrl: './forgot-password.component.css',
})
export class ForgotPasswordComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  private snack = inject(MatSnackBar);

  hidePassword = signal(true);
  msg = signal<string | null>(null);
  isError = signal(false);
  submitting = signal(false);

  // ─── Reactive Form Definition ──────────────────────
  forgotForm = new FormGroup(
    {
      email: new FormControl('', [
        Validators.required,
        Validators.pattern(
          /^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/,
        ),
      ]),

      newPassword: new FormControl('', [
        Validators.required,
        Validators.pattern(
          /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/,
        ),
      ]),

      confirmPassword: new FormControl('', [Validators.required]),
    },
    { validators: this.passwordMatchValidator },
  ); // ← custom validator!

  // ─── Easy Access to Fields ─────────────────────────
  get email() {
    return this.forgotForm.get('email');
  }
  get newPassword() {
    return this.forgotForm.get('newPassword');
  }
  get confirmPassword() {
    return this.forgotForm.get('confirmPassword');
  }

  // ─── Custom Validator — Password Match ─────────────
  passwordMatchValidator(form: any) {
    const newPassword = form.get('newPassword').value;
    const confirmPassword = form.get('confirmPassword').value;

    if (newPassword !== confirmPassword) {
      return { passwordMismatch: true }; // ← error
    }
    return null; // ← no error
  }

  // ─── Toggle Password Visibility ────────────────────
  togglePassword() { 
    this.hidePassword.update(v => !v); 
  }

  // ─── Submit ────────────────────────────────────────
  submit() {
    if (this.forgotForm.invalid) {
      this.forgotForm.markAllAsTouched(); // show all errors
      return;
    }

    const { email, newPassword } = this.forgotForm.value;

    this.submitting.set(true);
    this.msg.set(null);

    this.auth
      .forgotPassword({
        email: email!,
        newPassword: newPassword!,
      })
      .subscribe({
        next: (text) => {
          this.submitting.set(false);
          this.isError.set(false);
          this.msg.set(text || 'Password updated successfully.');
          this.snack.open(
            'Password reset — please log in with your new password',
            'OK',
            { duration: 4000 },
          );
          setTimeout(() => this.router.navigate(['/login']), 1500);
        },
        error: (err) => {
          this.submitting.set(false);
          this.isError.set(true);
          const text =
            typeof err?.error === 'string'
              ? err.error
              : (err?.error?.message ?? 'Reset failed.');
          this.msg.set(text);
        },
      });
  }
}