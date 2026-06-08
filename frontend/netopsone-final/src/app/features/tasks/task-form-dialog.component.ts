import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatIconModule } from '@angular/material/icon';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-task-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './task-form-dialog.component.html',
  styleUrl: './task-form-dialog.component.css',
})
export class TaskFormDialog implements OnInit {
  private api   = inject(ApiService);
  private snack = inject(MatSnackBar);
  private ref   = inject(MatDialogRef<TaskFormDialog>);
  private fb    = inject(FormBuilder);

  users = signal<any[]>([]);

  form = this.fb.group({
    userId:          [null as number | null, Validators.required],
    description:     ['', [Validators.required, Validators.minLength(5)]],
    relatedEntityId: [null as number | null],
    dueDate:         [null as string | null],
  });

  ngOnInit() {
    this.api.users().subscribe({ next: u => this.users.set(u), error: () => {} });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.api.createTask({ ...this.form.value, status: 'PENDING' }).subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Assignment failed', 'OK', { duration: 4000 }),
    });
  }
}