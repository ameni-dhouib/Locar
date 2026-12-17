import { Component, OnInit, inject, input, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { ModePaiement, Reservation } from '../core/models';
import { NotificationService, messageErreur } from '../core/notification.service';
import { SpinnerComponent, StatutBadgeComponent } from '../shared/ui';

/** Écran de remise du véhicule : encaissement éventuel de l'acompte puis création du contrat. */
@Component({
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, RouterLink, SpinnerComponent, StatutBadgeComponent],
  template: `
    <a routerLink="/agent" class="small">← Départs et retours</a>
    <span class="eyebrow">Comptoir · départ</span>
    <h1>Remise <em>des clés</em></h1>
    @if (!resa()) { <app-spinner /> }
    @else {
      @let r = resa()!;
      <div class="grid2 top">
        <section class="card">
          <h2>Réservation n° {{ r.id }} <app-statut [statut]="r.statut" /></h2>
          <dl class="dl">
            <dt>Client</dt><dd>{{ r.clientNom }}</dd>
            <dt>Véhicule</dt><dd>{{ r.vehiculeLibelle }} — {{ r.immatriculation }} ({{ r.categorie }})</dd>
            <dt>Période</dt><dd>{{ r.dateDebut | date:'dd/MM/yyyy HH:mm' }} → {{ r.dateFin | date:'dd/MM/yyyy HH:mm' }}</dd>
            <dt>Retour prévu</dt><dd>{{ r.agenceRetourNom }}</dd>
            <dt>Montant</dt><dd>{{ r.montantEstime | currency:'EUR' }}</dd>
            <dt>Acompte</dt><dd>{{ r.acomptePaye | currency:'EUR' }} / {{ r.acompteRequis | currency:'EUR' }}</dd>
            @for (o of r.options; track o.optionId) { <dt>Option</dt><dd>{{ o.libelle }} × {{ o.quantite }}</dd> }
          </dl>
        </section>
        <section class="card">
          @if (r.statut === 'EN_ATTENTE') {
            <p class="alert alert-info">L'acompte n'est pas encore payé : encaissez-le pour confirmer la réservation.</p>
            <label>Mode <select [value]="mode()" (change)="mode.set($any($event.target).value)">
              <option value="ESPECES">Espèces</option><option value="CARTE">Carte</option><option value="VIREMENT">Virement</option>
            </select></label>
            <button class="btn" [disabled]="envoi()" (click)="encaisser(r)">Encaisser {{ (r.acompteRequis - r.acomptePaye) | currency:'EUR' }}</button>
          } @else if (r.statut === 'CONFIRMEE') {
            <form [formGroup]="form" (ngSubmit)="remettre(r)" novalidate>
              <label>Niveau de carburant au départ : <b>{{ form.value.niveauCarburantDepart }} %</b>
                <input type="range" min="0" max="100" step="5" formControlName="niveauCarburantDepart">
              </label>
              <label>Observations (état du véhicule, rayures…)
                <textarea rows="4" formControlName="observations" maxlength="1000"></textarea>
              </label>
              @if (erreur()) { <p class="alert alert-error">{{ erreur() }}</p> }
              <button class="btn btn-block" [disabled]="envoi()">{{ envoi() ? 'Création du contrat…' : 'Remettre les clés et créer le contrat' }}</button>
            </form>
          } @else {
            <p class="muted">Cette réservation est au statut {{ r.statut }} : aucune remise possible.</p>
          }
        </section>
      </div>
    }
  `,
})
export class RemiseComponent implements OnInit {
  private api = inject(ApiService);
  private notif = inject(NotificationService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  reservationId = input.required<string>();
  resa = signal<Reservation | null>(null);
  envoi = signal(false);
  erreur = signal<string | null>(null);
  mode = signal<ModePaiement>('ESPECES');
  form = this.fb.nonNullable.group({
    niveauCarburantDepart: [100, [Validators.required, Validators.min(0), Validators.max(100)]],
    observations: [''],
  });

  ngOnInit() { this.charger(); }

  charger() {
    this.api.reservation(Number(this.reservationId())).subscribe({
      next: r => this.resa.set(r),
      error: e => { this.notif.httpError(e); this.router.navigate(['/agent']); },
    });
  }

  encaisser(r: Reservation) {
    this.envoi.set(true);
    this.api.enregistrerPaiement({ reservationId: r.id, montant: +(r.acompteRequis - r.acomptePaye).toFixed(2),
      type: 'ACOMPTE', mode: this.mode() }).subscribe({
      next: () => { this.envoi.set(false); this.notif.success('Acompte encaissé, réservation confirmée'); this.charger(); },
      error: e => { this.envoi.set(false); this.notif.httpError(e); },
    });
  }

  remettre(r: Reservation) {
    if (this.form.invalid) return;
    this.envoi.set(true);
    this.erreur.set(null);
    this.api.remettre(r.id, this.form.getRawValue()).subscribe({
      next: c => { this.notif.success(`Contrat n° ${c.id} créé, véhicule remis`); this.router.navigate(['/agent']); },
      error: e => { this.erreur.set(messageErreur(e)); this.envoi.set(false); },
    });
  }
}
