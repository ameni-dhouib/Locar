import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, shareReplay, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/** Un seul rafraîchissement en vol, partagé par toutes les requêtes ayant reçu un 401. */
let refreshEnCours$: Observable<string> | null = null;

const avecJeton = (req: HttpRequest<unknown>, token: string) =>
  req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });

/**
 * Ajoute l'en-tête Authorization et, en cas de 401, rafraîchit le jeton puis rejoue la requête.
 * Si le rafraîchissement échoue, l'utilisateur est déconnecté.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const appelAuth = req.url.includes('/api/auth/');
  const token = auth.getAccessToken();
  const requete = token && !appelAuth ? avecJeton(req, token) : req;

  return next(requete).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status !== 401 || appelAuth || !auth.hasRefreshToken()) return throwError(() => err);
      refreshEnCours$ ??= auth.refresh().pipe(
        map(r => r.accessToken),
        shareReplay(1),
        finalize(() => (refreshEnCours$ = null)),
      );
      return refreshEnCours$.pipe(
        catchError(e => {
          auth.logout(false);
          router.navigate(['/login'], { queryParams: { expire: 1 } });
          return throwError(() => e);
        }),
        switchMap(t => next(avecJeton(req, t))),
      );
    }),
  );
};
