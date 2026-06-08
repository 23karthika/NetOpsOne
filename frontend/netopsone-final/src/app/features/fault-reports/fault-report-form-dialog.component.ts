import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-fault-report-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatProgressBarModule, MatIconModule],
  templateUrl: './fault-report-form-dialog.component.html',
  styleUrl: './fault-report-form-dialog.component.css',
})
export class FaultReportFormDialog implements OnInit {
  private api         = inject(ApiService);
  private snack       = inject(MatSnackBar);
  private ref         = inject(MatDialogRef<FaultReportFormDialog>);
  private currentUser = inject(CurrentUserService);
  private fb          = inject(FormBuilder);

  severities    = ['CRITICAL','HIGH','MEDIUM','LOW'];
  sites         = signal<any[]>([]);
  nodes         = signal<any[]>([]);
  interfaces    = signal<any[]>([]);
  loadingNodes  = signal(false);
  loadingIfaces = signal(false);
  resolvingUser = signal(true);

  form = this.fb.group({
    siteId:      [null as number|null, Validators.required],
    nodeId:      [null as number|null, Validators.required],
    interfaceId: [null as number|null, Validators.required],
    severity:    ['MEDIUM', Validators.required],
    description: ['', [Validators.required, Validators.minLength(10)]],
  });

  ngOnInit() {
    this.currentUser.resolveId().subscribe({
      next: id => { this.resolvingUser.set(false); if (!id) this.snack.open('Could not resolve account. Re-login.', 'OK', { duration: 4000 }); },
      error: () => { this.resolvingUser.set(false); },
    });
    this.api.sites().subscribe({ next: s => this.sites.set(s), error: () => {} });

    this.form.get('siteId')!.valueChanges.subscribe(siteId => {
      this.form.patchValue({ nodeId: null, interfaceId: null });
      this.nodes.set([]); this.interfaces.set([]);
      if (!siteId) return;
      this.loadingNodes.set(true);
      this.api.nodesBySite(siteId).subscribe({ next: n => { this.nodes.set(n); this.loadingNodes.set(false); }, error: () => this.loadingNodes.set(false) });
    });

    this.form.get('nodeId')!.valueChanges.subscribe(nodeId => {
      this.form.patchValue({ interfaceId: null });
      this.interfaces.set([]);
      if (!nodeId) return;
      this.loadingIfaces.set(true);
      this.api.interfacesByNode(nodeId).subscribe({ next: i => { this.interfaces.set(i); this.loadingIfaces.set(false); }, error: () => this.loadingIfaces.set(false) });
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const userId = this.currentUser.userId();
    if (!userId) { this.snack.open('Could not identify your account. Re-login.', 'OK', { duration: 4000 }); return; }
    this.api.createFaultReport({ reportedById: userId, ...this.form.value }).subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Submission failed', 'OK', { duration: 4000 }),
    });
  }
}