import { Component, Inject, OnInit, inject, signal } from '@angular/core';
import { MAT_DIALOG_DATA } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-escalate-to-ticket-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './escalate-to-ticket-dialog.component.html',
  styleUrl: './escalate-to-ticket-dialog.component.css',
})
export class EscalateToTicketDialog implements OnInit {
  private api         = inject(ApiService);
  private snack       = inject(MatSnackBar);
  private ref         = inject(MatDialogRef<EscalateToTicketDialog>);
  private currentUser = inject(CurrentUserService);
  private fb          = inject(FormBuilder);

  assignees = signal<any[]>([]);

  form;
  constructor(@Inject(MAT_DIALOG_DATA) public data: { fault: any }) {
    const sev = (data.fault.severity||'').toUpperCase();
    const pri = sev==='CRITICAL'?'P1':sev==='HIGH'?'P2':sev==='MEDIUM'?'P3':'P4';
    this.form = this.fb.group({ priority: [pri, Validators.required], assignedToId: [null as number|null] });
  }

  ngOnInit() {
    this.currentUser.resolveId().subscribe();
    this.api.users().subscribe({
      next: u => this.assignees.set(u.filter((x:any)=>(x.role==='NETWORK_ENGINEER'||x.role==='FIELD_ENGINEER')&&(x.status||'').toUpperCase()==='ACTIVE')),
      error: () => this.api.me().subscribe({ next: user => { if(user){this.assignees.set([user]);this.form.patchValue({assignedToId:user.userId});} }, error: ()=>{} }),
    });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const me = this.currentUser.userId();
    if (!me) { this.snack.open('User id not resolved', 'OK', { duration: 3000 }); return; }
    const body: any = { faultId: this.data.fault.faultId, createdById: me, priority: this.form.value.priority };
    if (this.form.value.assignedToId) body.assignedToId = this.form.value.assignedToId;
    this.api.createTicket(body).subscribe({
      next: created => this.ref.close(created),
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Could not open ticket', 'OK', { duration: 4000 }),
    });
  }
}
