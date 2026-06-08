import { Component, Inject, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-health-check-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatCheckboxModule, MatButtonModule],
  templateUrl: './health-check-form-dialog.component.html',
  styleUrl: './health-check-form-dialog.component.css',
})
export class HealthCheckFormDialog {
  private api         = inject(ApiService);
  private snack       = inject(MatSnackBar);
  private ref         = inject(MatDialogRef<HealthCheckFormDialog>);
  private currentUser = inject(CurrentUserService);
  private fb          = inject(FormBuilder);

  isEdit: boolean;
  form;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { check: any | null }) {
    this.isEdit = !!data?.check;
    const c = data?.check;
    this.form = this.fb.group({
      name:          [c?.name          ?? '', [Validators.required, Validators.minLength(3)]],
      targetType:    [c?.targetType    ?? 'NODE', Validators.required],
      targetId:      [c?.targetId      ?? null],
      conditionText: [c?.conditionText ?? '', [Validators.required, Validators.minLength(5)]],
      active:        [c?.active        ?? true],
      description:   [c?.description   ?? ''],
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const body: any = { ...this.form.value };
    if (!this.isEdit) body['createdBy'] = this.currentUser.userId();
    const op = this.isEdit
      ? this.api.updateHealthCheck(this.data.check.checkId, body)
      : this.api.createHealthCheck(body);
    op.subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Save failed', 'OK', { duration: 4000 }),
    });
  }
}