import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/guards';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'recherche' },
  { path: 'login', canActivate: [guestGuard], loadComponent: () => import('./pages/login.component').then(m => m.LoginComponent) },
  { path: 'inscription', canActivate: [guestGuard], loadComponent: () => import('./pages/register.component').then(m => m.RegisterComponent) },
  { path: 'recherche', canActivate: [roleGuard], data: { roles: ['CLIENT', 'AGENT', 'ADMIN'] },
    loadComponent: () => import('./pages/recherche.component').then(m => m.RechercheComponent) },
  { path: 'reserver/:vehiculeId', canActivate: [roleGuard], data: { roles: ['CLIENT', 'AGENT', 'ADMIN'] },
    loadComponent: () => import('./pages/reservation-tunnel.component').then(m => m.ReservationTunnelComponent) },
  { path: 'mes-reservations', canActivate: [roleGuard], data: { roles: ['CLIENT'] },
    loadComponent: () => import('./pages/mes-reservations.component').then(m => m.MesReservationsComponent) },
  { path: 'agent', canActivate: [roleGuard], data: { roles: ['AGENT', 'ADMIN'] },
    loadComponent: () => import('./pages/agent-dashboard.component').then(m => m.AgentDashboardComponent) },
  { path: 'agent/remise/:reservationId', canActivate: [roleGuard], data: { roles: ['AGENT'] },
    loadComponent: () => import('./pages/remise.component').then(m => m.RemiseComponent) },
  { path: 'agent/retour/:contratId', canActivate: [roleGuard], data: { roles: ['AGENT'] },
    loadComponent: () => import('./pages/retour.component').then(m => m.RetourComponent) },
  { path: 'reservations', canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT', 'GESTIONNAIRE_FLOTTE'] },
    loadComponent: () => import('./pages/reservations.component').then(m => m.ReservationsComponent) },
  { path: 'planning', canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT', 'GESTIONNAIRE_FLOTTE'] },
    loadComponent: () => import('./pages/planning.component').then(m => m.PlanningComponent) },
  { path: 'statistiques', canActivate: [roleGuard], data: { roles: ['ADMIN', 'GESTIONNAIRE_FLOTTE'] },
    loadComponent: () => import('./pages/statistiques.component').then(m => m.StatistiquesComponent) },
  { path: 'acces-refuse', canActivate: [authGuard],
    loadComponent: () => import('./pages/acces-refuse.component').then(m => m.AccesRefuseComponent) },
  { path: '**', redirectTo: 'recherche' },
];
