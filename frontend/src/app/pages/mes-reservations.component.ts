import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { Annulation, Reservation } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { telecharger } from '../shared/telechargement';
import { SpinnerComponent, StatutBadgeComponent } from '../shared/ui';

/** Espace client : réservations, annulation avec remboursement prévu, téléchargement du contrat. */
@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe, RouterLink, SpinnerComponent, StatutBadgeComponent],
  template: `
    <div class="toolbar">
      <div><span class="eyebrow">Mon carnet</span><h1>Mes <em>réservations</em></h1></div>
      <span class="spacer"></span>
      <a class="btn" routerLink="/recherche">Nouvelle réservation</a>
    </div>

    @if (loading()) { <app-spinner /> }
    @else {
      <div class="table-wrap card">
        <table class="table">
          <thead>
            <tr><th>N°</th><th>Véhicule</th><th>Période</th><th>Agences</th><th>Statut</th><th class="num">Montant</th><th class="num">Acompte payé</th><th></th></tr>
          </thead>
          <tbody>
            @for (r of reservations(); track r.id) {
              <tr>
                <td>{{ r.id }}</td>
                <td>{{ r.vehiculeLibelle }}<br><span class="muted small">{{ r.categorie }} · {{ r.immatriculation }}</span></td>
                <td>{{ r.dateDebut | date:'dd/MM/yy HH:mm' }}<br>{{ r.dateFin | date:'dd/MM/yy HH:mm' }}</td>
                <td class="small">{{ r.agenceDepartNom }}@if (r.agenceRetourId !== r.agenceDepartId) { → {{ r.agenceRetourNom }} }</td>
                <td><app-statut [statut]="r.statut" /></td>
                <td class="num">{{ r.montantEstime | currency:'EUR' }}</td>
                <td class="num">{{ r.acomptePaye | currency:'EUR' }}</td>
                <td class="row-actions">
                  @if (r.statut === 'EN_ATTENTE') {
                    <button class="btn btn-sm" (click)="payer(r)">Payer l'acompte</button>
                  }
                  @if (r.statut === 'EN_ATTENTE' || r.statut === 'CONFIRMEE') {
                    <button class="btn btn-sm btn-danger" (click)="preparerAnnulation(r)">Annuler</button>
                  }
                  @if (r.contratId) {
                    <button class="btn btn-sm btn-ghost" (click)="contrat(r.contratId)">Contrat</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="muted center">Aucune réservation pour le moment.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }

    @if (annulation(); as a) {
      <div class="modal-backdrop" (click)="annulation.set(null)">
        <div class="modal card" (click)="$event.stopPropagation()" role="dialog" aria-modal="true">
          <h2>Annuler la réservation n° {{ a.reservationId }} ?</h2>
          <p>{{ a.regle }}.</p>
          <table class="table">
            <tr><td>Début dans</td><td class="num">{{ a.heuresAvantDebut }} h</td></tr>
            <tr><td>Acompte payé</td><td class="num">{{ a.acomptePaye | currency:'EUR' }}</td></tr>
            <tr class="total"><td>Remboursement prévu ({{ a.pourcentageRembourse }} %)</td><td class="num">{{ a.montantRembourse | currency:'EUR' }}</td></tr>
            <tr><td>Montant retenu</td><td class="num">{{ a.montantRetenu | currency:'EUR' }}</td></tr>
          </table>
          <div class="actions">
            <button class="btn btn-ghost" (click)="annulation.set(null)">Garder ma réservation</button>
            <button class="btn btn-danger" [disabled]="envoi()" (click)="confirmerAnnulation(a.reservationId)">Confirmer l'annulation</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class MesReservationsComponent implements OnInit {
  private api = inject(ApiService);
  private notif = inject(NotificationService);

  loading = signal(true);
  envoi = signal(false);
  reservations = signal<Reservation[]>([]);
  annulation = signal<Annulation | null>(null);

  ngOnInit() { this.charger(); }

  charger() {
    this.loading.set(true);
    this.api.reservations({ size: 50, sort: 'dateDebut,desc' }).subscribe({
      next: p => { this.reservations.set(p.content); this.loading.set(false); },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }

  payer(r: Reservation) {
    this.api.payerAcompte(r.id, 'CARTE').subscribe({
      next: () => { this.notif.success(`Acompte payé, réservation n° ${r.id} confirmée`); this.charger(); },
      error: e => this.notif.httpError(e),
    });
  }

  preparerAnnulation(r: Reservation) {
    this.api.previsualiserAnnulation(r.id).subscribe({
      next: a => this.annulation.set(a),
      error: e => this.notif.httpError(e),
    });
  }

  confirmerAnnulation(id: number) {
    this.envoi.set(true);
    this.api.annuler(id).subscribe({
      next: a => {
        this.envoi.set(false);
        this.annulation.set(null);
        this.notif.success(`Réservation annulée. Remboursement : ${a.montantRembourse.toFixed(2)} €`);
        this.charger();
      },
      error: e => { this.envoi.set(false); this.notif.httpError(e); },
    });
  }

  contrat(id: number) {
    this.api.documentContrat(id).subscribe({
      next: b => telecharger(b, `contrat-${id}.html`),
      error: e => this.notif.httpError(e),
    });
  }
}
