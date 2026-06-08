import { Component, Inject, OnInit, inject, signal } from '@angular/core';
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
  selector: 'app-node-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './node-form-dialog.component.html',
  styleUrl: './node-form-dialog.component.css',
})
export class NodeFormDialog implements OnInit {
  private api   = inject(ApiService);
  private snack = inject(MatSnackBar);
  private ref   = inject(MatDialogRef<NodeFormDialog>);
  private fb    = inject(FormBuilder);

  sites  = signal<any[]>([]);
  isEdit: boolean;
  form;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { node: any | null }) {
    this.isEdit = !!data?.node;
    const n = data?.node;
    this.form = this.fb.group({
      siteId:       [null as number | null, this.isEdit ? [] : [Validators.required]],
      hostname:     [n?.hostname     ?? '', [Validators.required, Validators.minLength(2)]],
      model:        [n?.model        ?? ''],
      serialNumber: [n?.serialNumber ?? ''],
      managementIp: [n?.managementIp ?? ''],
      status:       [n?.status       ?? 'ONLINE', Validators.required],
      installedAt:  [n?.installedAt?.substring(0, 10) ?? ''],
    });
  }

  ngOnInit() {
    if (!this.isEdit) this.api.sites().subscribe({ next: s => this.sites.set(s), error: () => {} });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const { siteId, ...rest } = this.form.value;
    const op = this.isEdit
      ? this.api.updateNode(this.data.node.nodeId, rest)
      : this.api.createNode(siteId!, rest);
    op.subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Save failed', 'OK', { duration: 4000 }),
    });
  }
}