import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService, LOGIN_URL } from './auth.service';

/** Runs for every request: adds the token, and goes to the login page if the backend says 401. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.url === LOGIN_URL) {
    return next(request);
  }

  const auth = inject(AuthService);
  const token = auth.token();
  const withToken = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  return next(withToken).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        auth.logout();
      }
      return throwError(() => error);
    }),
  );
};
