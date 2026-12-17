import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AsyncPipe, CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, startWith, switchMap } from 'rxjs';
import { ApiService } from '../core/api.service';
import { METIER } from '../core/config';
import { Categorie, Contrat, Reservation } from '../core/models';
import { NotificationService, messageErreur } from '../core/notification.service';
import { SpinnerComponent } from '../shared/ui';
import { dateTimeIso, versApi } from '../shared/validators';

/** Écran de retour : saisie du kilométrage et du carburant, calcul des frais (R7, R8, R9). */
@Component({
  standalone: true,
  imports: [ReactiveFormsModule, AsyncPipe, CurrencyPipe, DatePipe, DecimalPipe, RouterLink, SpinnerComponent],
  template: `
    <a routerLink="/agent" class="small">← Départs et retours</a>
    <span class="eyebrow">Comptoir · retour</span>
    <h1>Retour <em>du véhicule</em></h1>
    @if (!contrat() || !resa()) { <app-spinner /> }
    @else {
      @let c = contrat()!;
      @let r = resa()!;
      <div class="grid2 top">
        <section class="card">
          <h2>Contrat n° {{ c.id }} — {{ c.vehiculeLibelle }}</h2>
          <dl class="dl">
            <dt>Client</dt><dd>{{ c.clientNom }}</dd>
            <dt>Immatriculation</dt><dd>{{ c.immatriculation }}</dd>
            <dt>Remise</dt><dd>{{ c.dateRemise | date:'dd/MM/yyyy HH:mm' }} — {{ c.kmDepart | number }} km — {{ c.niveauCarburantDepart }} %</dd>
            <dt>Retour prévu</dt><dd>{{ r.dateFin | date:'dd/MM/yyyy HH:mm' }} à {{ r.agenceRetourNom }}</dd>
            <dt>Montant location</dt><dd>{{ c.montantLocation | currency:'EUR' }}</dd>
          </dl>

          @if (c.dateRetourEffective) {
            <h3>Retour enregistré</h3>
            <table class="table">
              <tr><td>Pénalité de retard</td><td class="num">{{ c.penaliteRetard | currency:'EUR' }}</td></tr>
              <tr><td>Kilomètres supplémentaires</td><td class="num">{{ c.fraisKmSupplementaires | currency:'EUR' }}</td></tr>
              <tr><td>Frais de transfert</td><td class="num">{{ c.fraisTransfert | currency:'EUR' }}</td></tr>
              <tr class="total"><td>Montant final</td><td class="num">{{ c.montantFinal | currency:'EUR' }}</td></tr>
            </table>
            <a class="btn" routerLink="/agent">Terminer</a>
          }
        </section>

        @if (!c.dateRetourEffective) {
          <section class="card">
            <form [formGroup]="form" (ngSubmit)="valider()" novalidate>
              <label>Date et heure de retour <input type="datetime-local" formControlName="dateRetourEffective"></label>
              <label>Kilométrage au retour
                <input type="number" formControlName="kmRetour" [min]="c.kmDepart">
              </label>
              @if (form.controls.kmRetour.errors?.['kmInferieur']) {
                <small class="err">Doit être ≥ au kilométrage de départ ({{ c.kmDepart | number }} km)</small>
              }
              <label>Carburant au retour : <b>{{ form.value.niveauCarburantRetour }} %</b>
                <input type="range" min="0" max="100" step="5" formControlName="niveauCarburantRetour">
              </label>
              <label>Agence de retour
                <select formControlName="agenceRetourId">
                  @for (a of api.agences$ | async; track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }
                </select>
              </label>
              <label>Observations <textarea rows="3" formControlName="observations"></textarea></label>

              @if (estimation(); as e) {
                <h3>Frais estimés</h3>
                <table class="table">
                  <tr><td>Retard : {{ e.joursRetard }} jour(s) entamé(s) × 1,5 × {{ e.prixJournalier | currency:'EUR' }}</td><td class="num">{{ e.penalite | currency:'EUR' }}</td></tr>
                  <tr><td>{{ e.kmParcourus | number }} km parcourus, {{ e.kmInclus | number }} inclus → {{ e.kmSupp | number }} × 0,20 €</td><td class="num">{{ e.fraisKm | currency:'EUR' }}</td></tr>
                  <tr><td>Transfert vers une autre agence</td><td class="num">{{ e.transfert | currency:'EUR' }}</td></tr>
                  <tr class="total"><td>Total estimé</td><td class="num">{{ e.total | currency:'EUR' }}</td></tr>
                </table>
                @if (e.carburantManquant > 0) { <p class="alert alert-info">Carburant inférieur de {{ e.carburantManquant }} % au niveau de départ (à noter dans les observations).</p> }
                <p class="muted small">Estimation : le montant définitif est calculé par le serveur.</p>
              }
              @if (erreur()) { <p class="alert alert-error">{{ erreur() }}</p> }
              <button class="btn btn-block" [disabled]="envoi() || form.invalid">{{ envoi() ? 'Enregistrement…' : 'Enregistrer le retour' }}</button>
            </form>
          </section>
        }
      </div>
    }
  `,
})
export class RetourComponent implements OnInit {
  api = inject(ApiService);
  private notif = inject(NotificationService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  contratId = input.required<string>();
  contrat = signal<Contrat | null>(null);
  resa = signal<Reservation | null>(null);
  categories = signal<Categorie[]>([]);
  envoi = signal(false);
  erreur = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    dateRetourEffective: [dateTimeIso(new Date()), Validators.required],
    kmRetour: [0, [Validators.required, Validators.min(0), (c: AbstractControl) => this.kmValide(c)]],
    niveauCarburantRetour: [100, Validators.required],
    agenceRetourId: [0, Validators.required],
    observations: [''],
  });
  private valeurs = toSignal(this.form.valueChanges.pipe(startWith(this.form.value)));

  private kmValide(c: AbstractControl): ValidationErrors | null {
    const k = this.contrat()?.kmDepart;
    return k !== undefined && c.value !== null && c.value < k ? { kmInferieur: true } : null;
  }

  /** Estimation côté client des frais de retour (mêmes règles que le serveur). */
  estimation = computed(() => {
    const v = this.valeurs();
    const c = this.contrat();
    const r = this.resa();
    if (!v || !c || !r) return null;
    const prixJournalier = this.categories().find(x => x.libelle === r.categorie)?.prixJournalier ?? 0;
    const jour = 86400000;
    const nbJours = Math.max(1, Math.ceil((new Date(r.dateFin).getTime() - new Date(r.dateDebut).getTime()) / jour));
    const retardMs = new Date(v.dateRetourEffective ?? '').getTime() - new Date(r.dateFin).getTime();
    const joursRetard = retardMs > 0 ? Math.ceil(retardMs / jour) : 0;
    const penalite = joursRetard * METIER.coefPenaliteRetard * prixJournalier;
    const kmParcourus = Math.max(0, (v.kmRetour ?? 0) - c.kmDepart);
    const kmInclus = nbJours * METIER.kmInclusParJour;
    const kmSupp = Math.max(0, kmParcourus - kmInclus);
    const fraisKm = kmSupp * METIER.prixKmSupplementaire;
    const transfert = v.agenceRetourId && v.agenceRetourId !== r.agenceDepartId ? METIER.fraisTransfert : 0;
    return {
      prixJournalier, joursRetard, penalite, kmParcourus, kmInclus, kmSupp, fraisKm, transfert,
      carburantManquant: Math.max(0, c.niveauCarburantDepart - (v.niveauCarburantRetour ?? 0)),
      total: c.montantLocation + penalite + fraisKm + transfert,
    };
  });

  ngOnInit() {
    this.api.categories$.subscribe(c => this.categories.set(c));
    this.api.contrat(Number(this.contratId())).pipe(
      switchMap(c => forkJoin({ c: [c], r: this.api.reservation(c.reservationId) })),
    ).subscribe({
      next: ({ c, r }) => {
        this.contrat.set(c);
        this.resa.set(r);
        this.form.patchValue({ kmRetour: c.kmDepart, agenceRetourId: r.agenceRetourId });
      },
      error: e => { this.notif.httpError(e); this.router.navigate(['/agent']); },
    });
  }

  valider() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    this.envoi.set(true);
    this.erreur.set(null);
    this.api.retour(Number(this.contratId()), {
      dateRetourEffective: versApi(v.dateRetourEffective), kmRetour: v.kmRetour,
      niveauCarburantRetour: v.niveauCarburantRetour, agenceRetourId: v.agenceRetourId,
      observations: v.observations || undefined,
    }).subscribe({
      next: c => { this.contrat.set(c); this.envoi.set(false); this.notif.success(`Retour enregistré : ${c.montantFinal?.toFixed(2)} €`); },
      error: e => { this.erreur.set(messageErreur(e)); this.envoi.set(false); },
    });
  }
}
