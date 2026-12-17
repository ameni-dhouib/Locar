import { Injectable, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

export interface Toast { id: number; type: 'success' | 'error' | 'info'; message: string; }

/** Notifications utilisateur (toasts). */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly toasts = signal<Toast[]>([]);
  private seq = 0;

  success(message: string) { this.push('success', message); }
  info(message: string) { this.push('info', message); }
  error(message: string) { this.push('error', message, 7000); }

  /** Affiche le message d'une erreur HTTP renvoyée au format ApiError par le backend. */
  httpError(err: unknown, prefixe = '') {
    this.error(prefixe + messageErreur(err));
  }

  dismiss(id: number) { this.toasts.update(t => t.filter(x => x.id !== id)); }

  private push(type: Toast['type'], message: string, duree = 4000) {
    const id = ++this.seq;
    this.toasts.update(t => [...t, { id, type, message }]);
    setTimeout(() => this.dismiss(id), duree);
  }
}

export function messageErreur(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Serveur injoignable. Vérifiez que l\'API est démarrée.';
    const body = err.error;
    if (body && typeof body === 'object' && body.message) {
      const champs = body.fieldErrors ? Object.entries(body.fieldErrors).map(([k, v]) => `${k} : ${v}`).join(' ; ') : '';
      return champs ? `${body.message} (${champs})` : body.message;
    }
    return `Erreur ${err.status}`;
  }
  return 'Erreur inattendue';
}
