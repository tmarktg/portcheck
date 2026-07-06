import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, LoginResponse } from './models/auth.model';

const STORAGE_KEY = 'portcheck.auth';

interface StoredAuth {
  token: string;
  username: string;
  role: LoginResponse['role'];
  expiresAt: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly authState = signal<StoredAuth | null>(this.readStoredAuth());

  readonly username = computed(() => this.authState()?.username ?? null);
  readonly role = computed(() => this.authState()?.role ?? null);
  readonly isLoggedIn = computed(() => {
    const auth = this.authState();
    return auth !== null && new Date(auth.expiresAt).getTime() > Date.now();
  });

  login(username: string, password: string): Observable<LoginResponse> {
    const request: LoginRequest = { username, password };
    return this.http.post<LoginResponse>(`${environment.apiBaseUrl}/api/v1/auth/login`, request).pipe(
      tap((response) => {
        const stored: StoredAuth = { token: response.token, username, role: response.role, expiresAt: response.expiresAt };
        localStorage.setItem(STORAGE_KEY, JSON.stringify(stored));
        this.authState.set(stored);
      }),
    );
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.authState.set(null);
  }

  getToken(): string | null {
    return this.isAuthenticated() ? this.authState()!.token : null;
  }

  isAuthenticated(): boolean {
    const auth = this.authState();
    if (!auth) {
      return false;
    }
    return new Date(auth.expiresAt).getTime() > Date.now();
  }

  private readStoredAuth(): StoredAuth | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as StoredAuth;
    } catch {
      return null;
    }
  }
}
