import { Component, DestroyRef, OnInit, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AsyncPipe, CurrencyPipe, DatePipe, PercentPipe } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, debounceTime, filter, of, startWith, switchMap, tap } from 'rxjs';
import { ApiService, OptionChoix } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ModePaiement, OptionLoc, Reservation, Simulation, VehiculeDisponible } from '../core/models';
import { NotificationService, messageErreur } from '../core/notification.service';
import { SpinnerComponent, StatutBadgeComponent, PhotoVehiculeComponent } from '../shared/ui';
import { dateTimeIso, pasDansLePasse, periodeValide, versApi } from '../shared/validators';
import { SELECTION_KEY } from './recherche.component';

/** Tunnel de réservation : véhicule → options → récapitulatif (prix recalculé en temps réel) → acompte → confirmation. */
@Component({
  standalone: true,
  imports: [ReactiveFormsModule, AsyncPipe, CurrencyPipe, DatePipe, PercentPipe, RouterLink, SpinnerComponent, StatutBadgeComponent, PhotoVehiculeComponent],
  template: `
    <span class="eyebrow">Réservation</span>
    <h1>Encore <em>quatre</em> petites étapes.</h1>
    <ol class="steps">
      @for (s of etapes; track $index) {
        <li [class.actif]="etape() === $index + 1" [class.fait]="etape() > $index + 1">{{ s }}</li>
      }
    </ol>

    <div class="tunnel">
      <section class="card">
        @if (selection(); as sel) {
          <div class="veh-recap">
            <app-photo-vehicule class="veh-vignette" [url]="sel.vehicule.photoUrl" [alt]="sel.vehicule.marque + ' ' + sel.vehicule.modele"
              [categorie]="sel.vehicule.categorieLibelle" />
            <div>
              <span class="tag">{{ sel.vehicule.categorieLibelle }}</span>
              <h2>{{ sel.vehicule.marque }} {{ sel.vehicule.modele }}</h2>
              <p class="muted small" style="margin:0"><span class="plaque">{{ sel.vehicule.immatriculation }}</span> &nbsp;{{ sel.vehicule.nbPlaces }} places · départ {{ sel.vehicule.agenceNom }}</p>
            </div>
          </div>
        }

        @switch (etape()) {
          @case (1) {
            <form [formGroup]="form" novalidate>
              <div class="grid2">
                <label>Départ <input type="datetime-local" formControlName="dateDebut"></label>
                <label>Retour <input type="datetime-local" formControlName="dateFin"></label>
              </div>
              @if (form.errors?.['periode']) { <p class="err">{{ form.errors?.['periode'] }}</p> }
              @if (form.controls.dateDebut.errors?.['passe']) { <p class="err">Le départ ne peut pas être dans le passé</p> }
              <div class="grid2">
                <label>Agence de retour
                  <select formControlName="agenceRetourId">
                    <option [ngValue]="null">Même agence</option>
                    @for (a of api.agences$ | async; track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }
                  </select>
                </label>
                @if (!auth.hasRole('CLIENT')) {
                  <label>ID du client <input type="number" formControlName="clientId"></label>
                }
              </div>

              <h3>Options</h3>
              <div formArrayName="options" class="options">
                @for (o of optionsCtrl.controls; track $index; let i = $index) {
                  <div class="option" [formGroupName]="i">
                    <label class="check"><input type="checkbox" formControlName="selected"> {{ optionsRef()[i].libelle }}</label>
                    <span class="muted small">{{ optionsRef()[i].prixParJour | currency:'EUR' }}/jour</span>
                    @if (o.value.selected) {
                      <input class="qte" type="number" min="1" max="5" formControlName="quantite" aria-label="Quantité">
                    }
                  </div>
                }
              </div>
              <div class="actions">
                <button class="btn" type="button" [disabled]="form.invalid || !simulation()" (click)="etape.set(2)">Voir le récapitulatif <span class="fleche">→</span></button>
              </div>
            </form>
          }
          @case (2) {
            <h3>Récapitulatif</h3>
            <p>Du <b>{{ form.value.dateDebut | date:'EEEE d MMMM y, HH:mm' }}</b> au <b>{{ form.value.dateFin | date:'EEEE d MMMM y, HH:mm' }}</b></p>
            @if (simulation(); as s) {
              <table class="table">
                <tr><td>Location ({{ s.nbJours }} j, tarif saisonnier jour par jour)</td><td class="num">{{ s.prixLocation | currency:'EUR' }}</td></tr>
                @for (l of s.options; track l.optionId) {
                  <tr><td>{{ l.libelle }} × {{ l.quantite }}</td><td class="num">{{ l.total | currency:'EUR' }}</td></tr>
                }
                @if (s.remise > 0) { <tr><td>Remise longue durée ({{ s.tauxRemise | percent }})</td><td class="num">−{{ s.remise | currency:'EUR' }}</td></tr> }
                <tr class="total"><td>Total</td><td class="num">{{ s.total | currency:'EUR' }}</td></tr>
                <tr><td>Acompte à payer maintenant (30 %)</td><td class="num">{{ s.acompte | currency:'EUR' }}</td></tr>
                <tr><td class="muted">Caution (bloquée à la remise des clés)</td><td class="num muted">{{ s.caution | currency:'EUR' }}</td></tr>
              </table>
            }
            <div class="actions">
              <button class="btn btn-ghost" type="button" (click)="etape.set(1)">Modifier</button>
              <button class="btn" type="button" (click)="etape.set(3)">Continuer vers le paiement <span class="fleche">→</span></button>
            </div>
          }
          @case (3) {
            <h3>Paiement de l'acompte</h3>
            <p>Montant : <b>{{ (reservation()?.acompteRequis ?? simulation()?.acompte) | currency:'EUR' }}</b>.
              Le paiement de l'acompte confirme la réservation.</p>
            <label>Mode de paiement
              <select [value]="mode()" (change)="mode.set($any($event.target).value)">
                <option value="CARTE">Carte bancaire</option>
                <option value="VIREMENT">Virement</option>
                <option value="ESPECES">Espèces (en agence)</option>
              </select>
            </label>
            @if (erreur()) { <p class="alert alert-error">{{ erreur() }}</p> }
            <div class="actions">
              <button class="btn btn-ghost" type="button" [disabled]="envoi() || !!reservation()" (click)="etape.set(2)">Retour</button>
              <button class="btn btn-accent" type="button" [disabled]="envoi()" (click)="payer()">{{ envoi() ? 'Traitement…' : 'Payer et confirmer' }}</button>
            </div>
          }
          @case (4) {
            @if (reservation(); as r) {
              <div class="center">
                <h3>Réservation n° {{ r.id }} <app-statut [statut]="r.statut" /></h3>
                <p>Acompte payé : <b>{{ r.acomptePaye | currency:'EUR' }}</b> sur un total de {{ r.montantEstime | currency:'EUR' }}.</p>
                <p class="muted">Un e-mail de confirmation vous a été envoyé. Un rappel vous sera adressé la veille du départ.</p>
                @if (auth.hasRole('CLIENT')) { <a class="btn" routerLink="/mes-reservations">Voir mes réservations</a> }
                @else { <a class="btn" routerLink="/reservations">Voir les réservations</a> }
              </div>
            }
          }
        }
      </section>

      <aside class="card recap-prix">
        <h3>Total estimé</h3>
        @if (calcul()) { <app-spinner texte="Calcul…" /> }
        @else { @if (simulation(); as s) {
          <div class="total-big">{{ s.total | currency:'EUR' }}</div>
          <p class="muted small">{{ s.nbJours }} jour(s) · acompte {{ s.acompte | currency:'EUR' }}</p>
          @if (s.remise > 0) { <p class="remise">Remise {{ s.tauxRemise | percent }} : −{{ s.remise | currency:'EUR' }}</p> }
          <details>
            <summary class="small">Détail jour par jour</summary>
            <ul class="small jours">
              @for (j of s.detailJours; track j.jour) {
                <li>{{ j.jour | date:'EEE d MMM' }} — {{ j.prix | currency:'EUR' }} @if (j.coefficient != 1) { <span class="muted">(×{{ j.coefficient }})</span> }</li>
              }
            </ul>
          </details>
        } @else if (erreurSimulation()) {
          <p class="err">{{ erreurSimulation() }}</p>
        } }
      </aside>
    </div>
  `,
})
export class ReservationTunnelComponent implements OnInit {
  api = inject(ApiService);
  auth = inject(AuthService);
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private notif = inject(NotificationService);
  private destroyRef = inject(DestroyRef);

  vehiculeId = input.required<string>();

  etapes = ['Dates & options', 'Récapitulatif', 'Acompte', 'Confirmation'];
  etape = signal(1);
  selection = signal<VehiculeDisponible | null>(null);
  optionsRef = signal<OptionLoc[]>([]);
  simulation = signal<Simulation | null>(null);
  erreurSimulation = signal<string | null>(null);
  calcul = signal(false);
  reservation = signal<Reservation | null>(null);
  mode = signal<ModePaiement>('CARTE');
  envoi = signal(false);
  erreur = signal<string | null>(null);

  form = this.fb.group({
    dateDebut: ['', [Validators.required, pasDansLePasse()]],
    dateFin: ['', Validators.required],
    agenceRetourId: [null as number | null],
    clientId: [null as number | null],
    options: this.fb.array<ReturnType<typeof this.ligneOption>>([]),
  }, { validators: periodeValide('dateDebut', 'dateFin', 30) });

  get optionsCtrl() { return this.form.controls.options as FormArray; }

  private ligneOption() {
    return this.fb.nonNullable.group({ selected: false, quantite: [1, [Validators.min(1), Validators.max(5)]] });
  }

  ngOnInit() {
    const q = this.route.snapshot.queryParamMap;
    const debut = q.get('debut');
    const fin = q.get('fin');
    const demain = new Date(Date.now() + 86400000);
    demain.setHours(10, 0, 0, 0);
    this.form.patchValue({
      dateDebut: debut ? `${debut}T10:00` : dateTimeIso(demain),
      dateFin: fin ? `${fin}T10:00` : dateTimeIso(new Date(demain.getTime() + 3 * 86400000)),
    });
    try {
      const sel = JSON.parse(sessionStorage.getItem(SELECTION_KEY) ?? 'null') as VehiculeDisponible | null;
      if (sel && String(sel.vehicule.id) === this.vehiculeId()) this.selection.set(sel);
    } catch { /* sélection absente */ }

    this.api.options$.subscribe(opts => {
      this.optionsRef.set(opts);
      opts.forEach(() => this.optionsCtrl.push(this.ligneOption()));
      this.brancherSimulation();
    });
  }

  private choix(): OptionChoix[] {
    return this.optionsCtrl.controls
      .map((c, i) => ({ v: c.value, o: this.optionsRef()[i] }))
      .filter(x => x.v.selected)
      .map(x => ({ optionId: x.o.id, quantite: Number(x.v.quantite) || 1 }));
  }

  /** Simulation rappelée à chaque modification du formulaire (debounce). */
  private brancherSimulation() {
    this.form.valueChanges.pipe(
      startWith(this.form.value),
      debounceTime(300),
      tap(() => { if (this.form.invalid) this.simulation.set(null); }),
      filter(() => this.form.valid),
      tap(() => { this.calcul.set(true); this.erreurSimulation.set(null); }),
      switchMap(() => {
        const v = this.form.getRawValue();
        return this.api.simuler({ vehiculeId: Number(this.vehiculeId()), dateDebut: versApi(v.dateDebut!),
          dateFin: versApi(v.dateFin!), options: this.choix() }).pipe(
          catchError(e => { this.erreurSimulation.set(messageErreur(e)); return of(null); }));
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe(s => { this.simulation.set(s); this.calcul.set(false); });
  }

  payer() {
    this.envoi.set(true);
    this.erreur.set(null);
    const v = this.form.getRawValue();
    const creation$ = this.reservation()
      ? of(this.reservation()!)
      : this.api.creerReservation({ clientId: v.clientId, vehiculeId: Number(this.vehiculeId()),
        agenceRetourId: v.agenceRetourId, dateDebut: versApi(v.dateDebut!), dateFin: versApi(v.dateFin!),
        options: this.choix() }).pipe(tap(r => this.reservation.set(r)));
    creation$.pipe(switchMap(r => this.api.payerAcompte(r.id, this.mode()))).subscribe({
      next: r => {
        this.reservation.set(r);
        this.envoi.set(false);
        this.etape.set(4);
        sessionStorage.removeItem(SELECTION_KEY);
        this.notif.success(`Réservation n° ${r.id} confirmée`);
      },
      error: e => { this.erreur.set(messageErreur(e)); this.envoi.set(false); },
    });
  }
}
