import { Component, OnInit, inject, signal } from '@angular/core';
import { AsyncPipe, CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Page, Reservation } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { SpinnerComponent, StatutBadgeComponent } from '../shared/ui';
import { periodeValide } from '../shared/validators';

/** Recherche multicritère paginée des réservations (le périmètre est restreint par le serveur selon le rôle). */
@Component({
  standalone: true,
  imports: [ReactiveFormsModule, AsyncPipe, CurrencyPipe, DatePipe, RouterLink, SpinnerComponent, StatutBadgeComponent],
  template: `
    <span class="eyebrow">Registre</span>
    <h1>Toutes les <em>réservations</em></h1>
    <form class="card search" [formGroup]="filtres" (ngSubmit)="page.set(0); charger()">
      <label>Statut
        <select formControlName="statut">
          <option [ngValue]="null">Tous</option>
          @for (s of statuts; track s) { <option [ngValue]="s">{{ s }}</option> }
        </select>
      </label>
      <label>Du <input type="date" formControlName="du"></label>
      <label>Au <input type="date" formControlName="au"></label>
      @if (!auth.hasRole('AGENT') || auth.hasRole('ADMIN')) {
        <label>Agence
          <select formControlName="agenceId">
            <option [ngValue]="null">Toutes</option>
            @for (a of api.agences$ | async; track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }
          </select>
        </label>
      }
      <label>ID client <input type="number" formControlName="clientId"></label>
      <label>Tri
        <select formControlName="sort">
          <option value="dateDebut,desc">Départ (récent)</option>
          <option value="dateDebut,asc">Départ (ancien)</option>
          <option value="montantEstime,desc">Montant décroissant</option>
          <option value="dateCreation,desc">Création (récente)</option>
        </select>
      </label>
      <button class="btn" [disabled]="filtres.invalid">Filtrer</button>
      @if (filtres.errors?.['periode']) { <p class="err full">{{ filtres.errors?.['periode'] }}</p> }
    </form>

    @if (loading()) { <app-spinner /> }
    @if (!loading() && resultat(); as p) {
      <div class="table-wrap card">
        <table class="table">
          <thead><tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Agence</th><th>Statut</th><th class="num">Montant</th><th></th></tr></thead>
          <tbody>
            @for (r of p.content; track r.id) {
              <tr>
                <td>{{ r.id }}</td>
                <td>{{ r.clientNom }}</td>
                <td>{{ r.vehiculeLibelle }}<br><span class="muted small">{{ r.immatriculation }}</span></td>
                <td class="small">{{ r.dateDebut | date:'dd/MM/yy HH:mm' }} → {{ r.dateFin | date:'dd/MM/yy HH:mm' }}</td>
                <td class="small">{{ r.agenceDepartNom }}</td>
                <td><app-statut [statut]="r.statut" /></td>
                <td class="num">{{ r.montantEstime | currency:'EUR' }}</td>
                <td class="row-actions">
                  @if (auth.hasRole('AGENT') && (r.statut === 'CONFIRMEE' || r.statut === 'EN_ATTENTE')) {
                    <a class="btn btn-sm" [routerLink]="['/agent/remise', r.id]">Remise</a>
                  }
                  @if (auth.hasRole('AGENT') && r.statut === 'EN_COURS' && r.contratId) {
                    <a class="btn btn-sm" [routerLink]="['/agent/retour', r.contratId]">Retour</a>
                  }
                </td>
              </tr>
            } @empty { <tr><td colspan="8" class="muted center">Aucun résultat.</td></tr> }
          </tbody>
        </table>
      </div>
      <div class="pager">
        <button class="btn btn-ghost btn-sm" [disabled]="p.number === 0" (click)="aller(p.number - 1)">← Précédent</button>
        <span>Page {{ p.number + 1 }} / {{ p.totalPages || 1 }} · {{ p.totalElements }} réservation(s)</span>
        <button class="btn btn-ghost btn-sm" [disabled]="p.number + 1 >= p.totalPages" (click)="aller(p.number + 1)">Suivant →</button>
      </div>
    }
  `,
})
export class ReservationsComponent implements OnInit {
  api = inject(ApiService);
  auth = inject(AuthService);
  private fb = inject(FormBuilder);
  private notif = inject(NotificationService);

  statuts = ['EN_ATTENTE', 'CONFIRMEE', 'EN_COURS', 'TERMINEE', 'ANNULEE'];
  page = signal(0);
  loading = signal(true);
  resultat = signal<Page<Reservation> | null>(null);
  filtres = this.fb.group({
    statut: [null as string | null],
    du: [''],
    au: [''],
    agenceId: [null as number | null],
    clientId: [null as number | null],
    sort: ['dateDebut,desc'],
  }, { validators: periodeValide('du', 'au') });

  ngOnInit() { this.charger(); }

  aller(p: number) { this.page.set(p); this.charger(); }

  charger() {
    this.loading.set(true);
    this.api.reservations({ ...this.filtres.getRawValue(), page: this.page(), size: 10 }).subscribe({
      next: p => { this.resultat.set(p); this.loading.set(false); },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }
}
