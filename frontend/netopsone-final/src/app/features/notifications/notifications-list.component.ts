import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';

import { ApiService } from '../../core/services/api.service';
import { CurrentUserService } from '../../core/services/current-user.service';

@Component({
  selector: 'app-notifications-list',
  standalone: true,
  imports: [
    CommonModule, DatePipe, FormsModule,
    MatButtonModule, MatIconModule, MatButtonToggleModule,
    MatProgressBarModule, MatTooltipModule,
  ],
  templateUrl: './notifications-list.component.html',
  styleUrl: './notifications-list.component.css',
})
export class NotificationsListComponent implements OnInit {
  private api         = inject(ApiService);
  private currentUser = inject(CurrentUserService);
  private snack       = inject(MatSnackBar);

  rows    = signal<any[]>([]);
  loading = signal(true);
  filter: 'all' | 'unread' = 'all';

  ngOnInit() {
    // Use /me — works for all roles, no 403
    this.currentUser.resolveId().subscribe((id) => {
      if (id) this.load(id);
      else this.loading.set(false);
    });
  }

  load(userId?: number) {
    const id = userId ?? this.currentUser.userId();
    if (!id) return;
    this.loading.set(true);
    const obs = this.filter === 'unread'
      ? this.api.unreadNotifications(id)
      : this.api.notifications(id);
    obs.subscribe({
      next: (r) => { this.rows.set(r); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  onFilterChange() { this.load(); }

  markRead(id: number) {
    this.api.markNotificationRead(id).subscribe({
      next: () => { this.snack.open('Marked as read', 'OK', { duration: 1800 }); this.load(); },
      error: (err: any) => this.snack.open(err?.error?.message ?? 'Failed', 'OK', { duration: 3000 }),
    });
  }
}
