import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';


const PUBLIC_PATHS = ['/login', '/signup', '/forgot-password'];


export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);

  // Public endpoints: send the request as-is (no Authorization header).
  if (PUBLIC_PATHS.some((p) => req.url.endsWith(p))) {
    return next(req);
  }

  const token = auth.token();
  if (!token) return next(req);

  return next(req.clone({
    setHeaders: { Authorization: `Bearer ${token}` },
  }));
};
