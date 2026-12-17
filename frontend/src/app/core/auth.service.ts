import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from './config';
import { AuthResponse, RegisterRequest, Role, SessionUser } from './models';

const REFRESH_KEY = 'loc.refresh';
const USER_KEY = 'loc.user';

/**
 * Stockage des jetons :
 *  - jeton d'accès (15 min) gardé uniquement en mémoire : jamais écrit dans le stockage du navigateur ;
 *  - jeton de rafraîchissement en sessionStorage (effacé à la fermeture de l'onglet), utilisé pour
 *    obtenir un nouveau jeton d'accès au rechargement de la page ou après une réponse 401.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private accessToken: string | null = null;

  readonly user = signal<SessionUser | null>(this.lireUser());
  readonly isLoggedIn = computed(() => this.user() !== null);

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/api/auth/login`, { username, password })
      .pipe(tap(r => this.enregistrer(r)));
  }

  register(req: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/api/auth/register`, req).pipe(tap(r => this.enregistrer(r)));
  }

  refresh(): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/api/auth/refresh`, { refreshToken: this.refreshToken() })
      .pipe(tap(r => this.enregistrer(r)));
  }

  logout(redirect = true) {
    this.accessToken = null;
    sessionStorage.removeItem(REFRESH_KEY);
    sessionStorage.removeItem(USER_KEY);
    this.user.set(null);
    if (redirect) this.router.navigate(['/login']);
  }

  getAccessToken() { return this.accessToken; }
  refreshToken() { return sessionStorage.getItem(REFRESH_KEY); }
  hasRefreshToken() { return !!this.refreshToken(); }

  hasRole(...roles: Role[]): boolean {
    const u = this.user();
    return !!u && roles.some(r => u.roles.includes(r));
  }

  /** Page d'accueil selon le rôle principal. */
  homeUrl(): string {
    if (this.hasRole('ADMIN')) return '/statistiques';
    if (this.hasRole('GESTIONNAIRE_FLOTTE')) return '/planning';
    if (this.hasRole('AGENT')) return '/agent';
    return '/recherche';
  }

  private enregistrer(r: AuthResponse) {
    this.accessToken = r.accessToken;
    sessionStorage.setItem(REFRESH_KEY, r.refreshToken);
    const u: SessionUser = { userId: r.userId, username: r.username, roles: r.roles, clientId: r.clientId, agenceId: r.agenceId };
    sessionStorage.setItem(USER_KEY, JSON.stringify(u));
    this.user.set(u);
  }

  private lireUser(): SessionUser | null {
    try {
      const s = sessionStorage.getItem(USER_KEY);
      return s && sessionStorage.getItem(REFRESH_KEY) ? JSON.parse(s) : null;
    } catch {
      return null;
    }
  }
}
