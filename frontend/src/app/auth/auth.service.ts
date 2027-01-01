import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';

export const LOGIN_URL = 'http://localhost:8080/api/v1/auth/login';
const TOKEN_KEY = 'nexus-token';

/** The part of the token that we read. "exp" is the expiry time in seconds. */
interface TokenClaims {
  sub: string;
  role: 'OPERATOR' | 'VIEWER';
  exp: number;
}

/** Logs in and out, and remembers the token until the browser tab is closed. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly token = signal(sessionStorage.getItem(TOKEN_KEY));
  private readonly claims = computed(() => readClaims(this.token()));
  readonly username = computed(() => this.claims()?.sub ?? null);

  // This only decides which buttons to show. The backend makes the real check on every request.
  readonly isOperator = computed(() => this.claims()?.role === 'OPERATOR');

  isLoggedIn(): boolean {
    const claims = this.claims();
    return claims !== null && claims.exp * 1000 > Date.now();
  }

  login(username: string, password: string): Observable<void> {
    return this.http.post<{ token: string }>(LOGIN_URL, { username, password }).pipe(
      tap(({ token }) => {
        sessionStorage.setItem(TOKEN_KEY, token);
        this.token.set(token);
      }),
      map(() => undefined),
    );
  }

  logout(): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.token.set(null);
    this.router.navigate(['/login']);
  }
}

/** A token is header.claims.signature. The claims are encoded, not encrypted, so we can read them. */
function readClaims(token: string | null): TokenClaims | null {
  if (!token) {
    return null;
  }
  try {
    return JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
  } catch {
    return null;
  }
}
