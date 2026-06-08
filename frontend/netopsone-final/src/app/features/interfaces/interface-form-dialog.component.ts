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
  selector: 'app-interface-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './interface-form-dialog.component.html',
  styleUrl: './interface-form-dialog.component.css',
})
export class InterfaceFormDialog implements OnInit {
  private api   = inject(ApiService);
  private snack = inject(MatSnackBar);
  private ref   = inject(MatDialogRef<InterfaceFormDialog>);
  private fb    = inject(FormBuilder);

  sites  = signal<any[]>([]);
  nodes  = signal<any[]>([]);
  isEdit: boolean;
  form;

  constructor(@Inject(MAT_DIALOG_DATA) public data: { iface: any | null }) {
    this.isEdit = !!data?.iface;
    const i = data?.iface;
    this.form = this.fb.group({
      siteId:       [null as number | null, this.isEdit ? [] : [Validators.required]],
      nodeId:       [null as number | null, this.isEdit ? [] : [Validators.required]],
      name:         [i?.name         ?? '', [Validators.required, Validators.minLength(2)]],
      type:         [i?.type         ?? 'FIBER', Validators.required],
      capacityMbps: [i?.capacityMbps ?? 1000,   [Validators.required, Validators.min(1)]],
      adminStatus:  [i?.adminStatus  ?? 'UP',    Validators.required],
      operStatus:   [i?.operStatus   ?? 'UP',    Validators.required],
    });
  }

  ngOnInit() {
    if (!this.isEdit) {
      this.api.sites().subscribe({ next: s => this.sites.set(s), error: () => {} });
      this.form.get('siteId')!.valueChanges.subscribe(siteId => {
        this.form.patchValue({ nodeId: null });
        this.nodes.set([]);
        if (siteId) this.api.nodesBySite(siteId).subscribe({ next: n => this.nodes.set(n), error: () => {} });
      });
    }
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const { siteId, nodeId, ...rest } = this.form.value;
    const op = this.isEdit
      ? this.api.updateInterface(this.data.iface.interfaceId, rest)
      : this.api.createInterface(nodeId!, rest);
    op.subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Save failed', 'OK', { duration: 4000 }),
    });
  }
}