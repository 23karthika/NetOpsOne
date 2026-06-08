import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-new-ticket-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule, MatProgressBarModule],
  templateUrl: './new-ticket-dialog.component.html',
  styleUrl: './new-ticket-dialog.component.css',
})
export class NewTicketDialogComponent implements OnInit {
  private api         = inject(ApiService);
  private snack       = inject(MatSnackBar);
  private ref         = inject(MatDialogRef<NewTicketDialogComponent>);
  private currentUser = inject(CurrentUserService);
  private fb          = inject(FormBuilder);

  faults        = signal<any[]>([]);
  assignees     = signal<any[]>([]);
  loadingFaults = signal(true);

  form = this.fb.group({ faultId: [null as number|null, Validators.required], priority: ['P3', Validators.required], assignedToId: [null as number|null] });

  ngOnInit() {
    this.currentUser.resolveId().subscribe();
    this.api.faultReports().subscribe({
      next: f => { this.faults.set(f.filter((x:any)=>!['CLOSED','RESOLVED'].includes((x.status||'').toUpperCase()))); this.loadingFaults.set(false); },
      error: () => this.loadingFaults.set(false),
    });
    this.api.users().subscribe({
      next: u => this.assignees.set(u.filter((x:any)=>(x.role==='NETWORK_ENGINEER'||x.role==='FIELD_ENGINEER')&&(x.status||'').toUpperCase()==='ACTIVE')),
      error: () => this.assignees.set([]),
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const me = this.currentUser.userId();
    if (!me) { this.snack.open('User id not resolved', 'OK', { duration: 3000 }); return; }
    const body: any = { faultId: this.form.value.faultId, createdById: me, priority: this.form.value.priority };
    if (this.form.value.assignedToId) body.assignedToId = this.form.value.assignedToId;
    this.api.createTicket(body).subscribe({
      next: created => this.ref.close(created),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Could not open ticket', 'OK', { duration: 4000 }),
    });
  }
}
