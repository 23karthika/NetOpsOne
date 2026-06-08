import { Component, Inject, OnInit, inject, signal } from '@angular/core';
import { MAT_DIALOG_DATA } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-assign-ticket-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatSelectModule, MatButtonModule],
  templateUrl: './assign-ticket-dialog.component.html',
  styleUrl: './assign-ticket-dialog.component.css',
})
export class AssignTicketDialogComponent implements OnInit {
  private api   = inject(ApiService);
  private snack = inject(MatSnackBar);
  private ref   = inject(MatDialogRef<AssignTicketDialogComponent>);
  private fb    = inject(FormBuilder);

  assignees = signal<any[]>([]);
  form = this.fb.group({ assignedToId: [null as number|null, Validators.required] });

  constructor(@Inject(MAT_DIALOG_DATA) public data: { ticket: any }) {}

  ngOnInit() {
    this.api.users().subscribe({
      next: u => this.assignees.set(u.filter((x:any)=>(x.role==='NETWORK_ENGINEER'||x.role==='FIELD_ENGINEER')&&(x.status||'').toUpperCase()==='ACTIVE')),
      error: () => this.assignees.set([]),
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.api.assignTicket(this.data.ticket.ticketId, this.form.value.assignedToId!).subscribe({
      next: () => this.ref.close(true),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Assign failed', 'OK', { duration: 4000 }),
    });
  }
}
