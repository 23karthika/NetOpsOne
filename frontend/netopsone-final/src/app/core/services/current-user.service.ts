import { Injectable, inject, signal } from '@angular/core';
import { Observable, of } from 'rxjs';
import { AuthService } from './auth.service';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class CurrentUserService {
  private auth = inject(AuthService);
  private api  = inject(ApiService);

  readonly userId  = signal<number | null>(null);
  private cachedFor: string | null = null;

  resolveId(): Observable<number | null> {
    const currentEmail = this.auth.email();

    if (this.userId() != null && this.cachedFor === currentEmail) {
      return of(this.userId());
    }

    this.userId.set(null);
    this.cachedFor = null;

    return new Observable((sub) => {
      this.api.me().subscribe({
        next: (user) => {
          const id = user?.userId ?? null;
          this.userId.set(id);
          this.cachedFor = currentEmail;
          sub.next(id);
          sub.complete();
        },
        error: () => { sub.next(null); sub.complete(); },
      });
    });
  }

  reset() {
    this.userId.set(null);
    this.cachedFor = null;
  }
}