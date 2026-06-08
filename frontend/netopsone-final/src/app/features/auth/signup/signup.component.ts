import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../../core/services/auth.service';
import { UserRole } from '../../../core/models/user.model';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, MatIconModule],
  templateUrl: './signup.component.html',
  styleUrl: './signup.component.css',
})
export class SignupComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  private snack = inject(MatSnackBar);

  hidePassword = signal(true);
  loading = signal(false);
  msg = signal<string | null>(null);
  isError = signal(false);
  roles: UserRole[] = [
    'MANAGER',
    'NETWORK_ENGINEER',
    'FIELD_ENGINEER',
    'AUDITOR',
  ];

  signupForm = new FormGroup(
    {
      name: new FormControl('', [Validators.required, Validators.minLength(3)]),
      email: new FormControl('', [
        Validators.required,
        Validators.pattern(
          /^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/,
        ),
      ]),
      phone: new FormControl('', [
        Validators.required,
        Validators.pattern(/^[6-9][0-9]{9}$/),
      ]),
      password: new FormControl('', [
        Validators.required,
        Validators.pattern(
          /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]).{8,}$/,
        ),
      ]),
      confirmPassword: new FormControl('', [Validators.required]),
      role: new FormControl<UserRole>('NETWORK_ENGINEER', [
        Validators.required,
      ]),
    },
    { validators: this.passwordMatchValidator },
  );

  get name() {
    return this.signupForm.get('name');
  }
  get email() {
    return this.signupForm.get('email');
  }
  get phone() {
    return this.signupForm.get('phone');
  }
  get password() {
    return this.signupForm.get('password');
  }
  get confirmPassword() {
    return this.signupForm.get('confirmPassword');
  }
  get role() {
    return this.signupForm.get('role');
  }

  passwordMatchValidator(form: any) {
    return form.get('password').value === form.get('confirmPassword').value
      ? null
      : { passwordMismatch: true };
  }

  togglePassword() { 
    this.hidePassword.update(v => !v); 
  }

  submit() {
    if (this.signupForm.invalid) {
      this.signupForm.markAllAsTouched();
      return;
    }
    const { name, email, phone, password, role } = this.signupForm.value;
    this.auth
      .signup({
        name: name!,
        email: email!,
        password: password!,
        phone: phone!,
        role: role!,
      })
      .subscribe({
        next: (text) => {
          this.isError.set(false);
          this.msg.set(text);
          this.snack.open('Account created — wait for admin approval', 'OK', {
            duration: 4000,
          });
          setTimeout(() => this.router.navigate(['/login']), 1500);
        },
        error: (err) => {
          this.isError.set(true);
          this.msg.set(
            typeof err?.error === 'string' ? err.error : 'Sign up failed.',
          );
        },
      });
  }
}