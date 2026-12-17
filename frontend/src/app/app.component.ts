import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { Role } from './core/models';
import { ToastsComponent } from './shared/toasts.component';
import { LogoComponent } from './shared/logo';

interface MenuItem { label: string; url: string; roles: Role[]; }

/** Menus affichés selon le rôle. */
const MENU: MenuItem[] = [
  { label: 'Rechercher', url: '/recherche', roles: ['CLIENT', 'AGENT', 'ADMIN'] },
  { label: 'Mes réservations', url: '/mes-reservations', roles: ['CLIENT'] },
  { label: 'Départs & retours', url: '/agent', roles: ['AGENT', 'ADMIN'] },
  { label: 'Réservations', url: '/reservations', roles: ['ADMIN', 'AGENT', 'GESTIONNAIRE_FLOTTE'] },
  { label: 'Planning', url: '/planning', roles: ['ADMIN', 'AGENT', 'GESTIONNAIRE_FLOTTE'] },
  { label: 'Statistiques', url: '/statistiques', roles: ['ADMIN', 'GESTIONNAIRE_FLOTTE'] },
];

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ToastsComponent, LogoComponent],
  template: `
    <header class="topbar">
      <a class="brand" routerLink="/" aria-label="LocaCar, accueil">
        <app-logo class="brand-mark" [taille]="38" />
        <span>
          <span class="brand-name">Loca<i>car</i></span>
          <small>Sfax · Tunis · Sousse</small>
        </span>
      </a>
      @if (auth.isLoggedIn()) {
        <nav class="menu">
          @for (m of menu(); track m.url) {
            <a [routerLink]="m.url" routerLinkActive="actif">{{ m.label }}</a>
          }
        </nav>
        <div class="user">
          <span class="avatar" aria-hidden="true">{{ initiale() }}</span>
          <span class="user-meta"><b>{{ auth.user()?.username }}</b><span>{{ roles() }}</span></span>
          <button class="btn btn-ghost btn-sm" (click)="auth.logout()">Se déconnecter</button>
        </div>
      } @else {
        <nav class="menu">
          <a routerLink="/login" routerLinkActive="actif">Connexion</a>
          <a routerLink="/inscription" routerLinkActive="actif">Inscription</a>
        </nav>
      }
    </header>
    <main class="container"><router-outlet /></main>
    <app-toasts />
  `,
})
export class AppComponent {
  auth = inject(AuthService);
  menu = computed(() => {
    const u = this.auth.user();
    return u ? MENU.filter(m => m.roles.some(r => u.roles.includes(r))) : [];
  });
  initiale = computed(() => (this.auth.user()?.username ?? '?').charAt(0).toUpperCase());
  roles = computed(() => (this.auth.user()?.roles ?? []).map(r => r.replaceAll('_', ' ').toLowerCase()).join(', '));
}
