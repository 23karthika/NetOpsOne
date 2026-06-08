import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSnackBar } from '@angular/material/snack-bar';
import { SiteService } from '../site.service';
import { Site } from '../../../core/models/site.model';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-sites-list',
  standalone: true,
  imports: [CommonModule, RouterLink, MatButtonModule, MatIconModule, MatProgressBarModule, MatTooltipModule],
  templateUrl: './sites-list.component.html',
  styleUrl: './sites-list.component.css',
})
export class SitesListComponent {
  protected auth = inject(AuthService);
  private siteService = inject(SiteService);
  private snack = inject(MatSnackBar);
  sites   = signal<Site[]>([]);
  loading = signal(true);
  constructor() { this.refresh(); }
  refresh() {
    this.loading.set(true);
    this.siteService.list().subscribe({
      next: s => { this.sites.set(s); this.loading.set(false); },
      error: (err: any) => { this.loading.set(false); this.snack.open('Could not load sites: ' + (err?.message ?? 'error'), 'OK', { duration: 4000 }); },
    });
  }
}
