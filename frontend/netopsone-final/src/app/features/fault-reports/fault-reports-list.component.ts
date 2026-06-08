import { FaultReportFormDialog } from './fault-report-form-dialog.component';
import { EscalateToTicketDialog } from './escalate-to-ticket-dialog.component';
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-fault-reports-list',
  standalone: true,
  imports: [CommonModule, DatePipe, MatButtonModule, MatIconModule, MatDialogModule, MatProgressBarModule, MatMenuModule, MatTooltipModule],
  templateUrl: './fault-reports-list.component.html',
  styleUrl: './fault-reports-list.component.css',
})
export class FaultReportsListComponent implements OnInit {
  protected auth = inject(AuthService);
  private api    = inject(ApiService);
  private currentUser = inject(CurrentUserService);
  private dialog = inject(MatDialog);
  private snack  = inject(MatSnackBar);

  rows    = signal<any[]>([]);
  loading = signal(true);

  ngOnInit() { this.currentUser.resolveId().subscribe(); this.refresh(); }

  refresh() {
    this.loading.set(true);
    forkJoin({
      faults: this.api.faultReports(),
      users:  this.api.users().pipe(catchError(() => of([]))),
    }).subscribe({
      next: ({ faults, users }) => {
        const userMap = new Map(users.map((u: any) => [u.userId, u.name]));
        this.rows.set(faults.map((f: any) => ({
          ...f,
          reportedByName: userMap.get(f.reportedById) ?? `User #${f.reportedById}`,
        })));
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  updateStatus(faultId: number, status: string) {
    this.api.updateFaultStatus(faultId, status).subscribe({
      next: () => { this.snack.open(`Status updated to ${status}`, 'OK', { duration: 2500 }); this.refresh(); },
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Update failed', 'OK', { duration: 4000 }),
    });
  }

  openCreate() {
    const ref = this.dialog.open(FaultReportFormDialog, { width: '540px' });
    ref.afterClosed().subscribe(ok => { if (ok) { this.snack.open('Fault report submitted', 'OK', { duration: 2500 }); this.refresh(); } });
  }

  escalate(fault: any) {
    const ref = this.dialog.open(EscalateToTicketDialog, { width: '460px', data: { fault } });
    ref.afterClosed().subscribe(created => { if (created) { this.snack.open(`Ticket #${created.ticketId} opened`, 'OK', { duration: 3000 }); this.refresh(); } });
  }
}