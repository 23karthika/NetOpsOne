import { Component, Inject, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-kpi-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './kpi-form-dialog.component.html',
  styleUrl: './kpi-form-dialog.component.css',
})
export class KpiFormDialog {
  private api   = inject(ApiService);
  private snack = inject(MatSnackBar);
  private ref   = inject(MatDialogRef<KpiFormDialog>);
  private fb    = inject(FormBuilder);

  isEdit: boolean;  // ← declared here, NOT initialized with this.data
  form;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { kpi: any | null }) {
    this.isEdit = !!data?.kpi;  // ← set here inside constructor
    const k = data?.kpi;
    this.form = this.fb.group({
      name:            [k?.name            ?? '', [Validators.required, Validators.minLength(3)]],
      definition:      [k?.definition      ?? '', [Validators.required, Validators.minLength(5)]],
      targetValue:     [k?.targetValue     ?? null, Validators.required],
      currentValue:    [k?.currentValue    ?? null],
      reportingPeriod: [k?.reportingPeriod ?? 'MONTHLY', Validators.required],
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const op = this.isEdit
      ? this.api.updateKpi(this.data.kpi.kpiId, this.form.value)
      : this.api.createKpi(this.form.value);
    op.subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Save failed', 'OK', { duration: 4000 }),
    });
  }
}