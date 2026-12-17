import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AsyncPipe, CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../core/api.service';
import { NotificationService } from '../core/notification.service';
import { VehiculeDisponible } from '../core/models';
import { PhotoVehiculeComponent, VoitureComponent } from '../shared/ui';
import { aujourdhui, pasDansLePasse, periodeValide, plusJours } from '../shared/validators';

type Tri = 'prix-asc' | 'prix-desc' | 'marque' | 'places';

export const SELECTION_KEY = 'loc.selection';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, AsyncPipe, CurrencyPipe, DatePipe, TitleCasePipe, VoitureComponent, PhotoVehiculeComponent],
  template: `
    <section class="hero">
      <div>
        <span class="eyebrow">{{ form.value.debut | date:'EEEE d MMMM' }}</span>
        <h1>Où allez-vous <em>cette fois</em>&nbsp;?</h1>
        <p>Choisissez vos dates, on vous montre ce qui est libre, avec le prix final déjà calculé (saisons, options, remises).</p>
      </div>
      <svg class="hero-road" viewBox="0 0 420 150" aria-hidden="true">
        <circle cx="330" cy="46" r="30" fill="#c4531f" opacity=".9"/>
        <path d="M0 120 Q 120 100 210 112 T 420 96" fill="none" stroke="#1e1b17" stroke-width="2"/>
        <path d="M0 132 Q 130 116 220 126 T 420 112" fill="none" stroke="#1e1b17" stroke-width="2" stroke-dasharray="10 9"/>
        <g fill="#4c6131"><path d="M58 112 q-6 -30 0 -48 q6 18 0 48z"/><path d="M58 70 q-18 -6 -24 -2 q14 -6 24 2z M58 70 q18 -6 24 -2 q-14 -6 -24 2z M58 66 q-12 -14 -20 -14 q14 2 20 14z M58 66 q12 -14 20 -14 q-14 2 -20 14z"/></g>
      </svg>
    </section>

    <form class="searchbar" [formGroup]="form" (ngSubmit)="rechercher()" novalidate>
      <label class="seg"><span>Agence de départ</span>
        <select formControlName="agenceId">
          <option [ngValue]="null">Toutes les agences</option>
          @for (a of api.agences$ | async; track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }
        </select>
      </label>
      <label class="seg"><span>Départ</span><input type="date" formControlName="debut" [min]="today"></label>
      <label class="seg"><span>Retour</span><input type="date" formControlName="fin" [min]="form.value.debut || today"></label>
      <label class="seg"><span>Catégorie</span>
        <select formControlName="categorie">
          <option [ngValue]="null">Toutes</option>
          @for (c of api.categories$ | async; track c.id) { <option [ngValue]="c.libelle">{{ c.libelle | titlecase }}</option> }
        </select>
      </label>
      <button class="btn btn-accent" [disabled]="loading()">Rechercher <span class="fleche">→</span></button>
    </form>
    @if (form.errors?.['periode']) { <p class="err">{{ form.errors?.['periode'] }}</p> }
    @if (form.controls.debut.errors?.['passe']) { <p class="err">La date de départ ne peut pas être dans le passé</p> }

    <div class="filtres-plus" [formGroup]="form">
      <span class="chip-label">Affiner :</span>
      <select formControlName="carburant" (change)="rechercher()" aria-label="Carburant">
        <option [ngValue]="null">Tout carburant</option>
        @for (c of carburants; track c) { <option [ngValue]="c">{{ c | titlecase }}</option> }
      </select>
      <input type="number" min="1" max="9" formControlName="nbPlaces" placeholder="Places min." (change)="rechercher()" aria-label="Places minimum">
      <select [ngModel]="filtreBoite()" [ngModelOptions]="{ standalone: true }" (ngModelChange)="filtreBoite.set($event)" aria-label="Boîte">
        <option value="">Toute boîte</option><option value="MANUELLE">Manuelle</option><option value="AUTOMATIQUE">Automatique</option>
      </select>
    </div>

    @if (loading()) {
      <div class="cards">@for (i of [1, 2, 3]; track i) { <div class="skeleton"></div> }</div>
    } @else if (resultats() !== null) {
      <div class="resultats-head">
        <h2>Disponibles <span>{{ filtres().length }} véhicule{{ filtres().length > 1 ? 's' : '' }}</span></h2>
        <div class="tri">
          <input type="number" min="0" step="10" [ngModel]="prixMax()" (ngModelChange)="prixMax.set($event)" placeholder="Budget max €" aria-label="Budget maximum">
          <select [ngModel]="tri()" (ngModelChange)="tri.set($event)" aria-label="Tri">
            <option value="prix-asc">Moins cher d'abord</option>
            <option value="prix-desc">Plus cher d'abord</option>
            <option value="marque">Par marque</option>
            <option value="places">Plus de places</option>
          </select>
        </div>
      </div>
      <div class="cards stagger">
        @for (r of filtres(); track r.vehicule.id) {
          <article class="ticket" [class]="'cat-' + r.vehicule.categorieLibelle">
            <div class="ticket-visuel" [class.avec-photo]="!!r.vehicule.photoUrl">
              <app-photo-vehicule [url]="r.vehicule.photoUrl" [credit]="r.vehicule.photoCredit"
                [alt]="r.vehicule.marque + ' ' + r.vehicule.modele" [categorie]="r.vehicule.categorieLibelle" />
              <span class="tag">{{ r.vehicule.categorieLibelle }}</span>
              <span class="agence">{{ r.vehicule.agenceNom }}</span>
            </div>
            <div class="ticket-corps">
              <h3>{{ r.vehicule.marque }} {{ r.vehicule.modele }}</h3>
              <span class="plaque">{{ r.vehicule.immatriculation }}</span>
              <ul class="specs">
                <li><svg viewBox="0 0 16 16"><path fill="currentColor" d="M8 2a2.5 2.5 0 1 1 0 5 2.5 2.5 0 0 1 0-5zm-5 12c0-3 2.2-5 5-5s5 2 5 5z"/></svg>{{ r.vehicule.nbPlaces }} places</li>
                <li><svg viewBox="0 0 16 16"><path fill="none" stroke="currentColor" stroke-width="1.6" d="M4 2v12M12 2v12M4 8h8M8 2v6"/></svg>{{ r.vehicule.boiteVitesse === 'AUTOMATIQUE' ? 'Auto' : 'Manuelle' }}</li>
                <li><svg viewBox="0 0 16 16"><path fill="currentColor" d="M3 2h6v12H3zM10 5l2 1.5V12a1 1 0 0 0 2 0V7l-2-3z"/></svg>{{ r.vehicule.carburant | titlecase }}</li>
                <li>{{ r.vehicule.annee }}</li>
              </ul>
            </div>
            <div class="perfo"><span></span></div>
            <div class="ticket-pied">
              <div class="ticket-prix">
                <b>{{ r.prix.total | currency:'EUR':'symbol':'1.0-0' }}</b>
                <span>{{ r.prix.nbJours }} j · {{ r.vehicule.prixJournalier | currency:'EUR':'symbol':'1.0-0' }}/jour</span>
                @if (r.prix.remise > 0) { <span class="remise"> · −{{ r.prix.tauxRemise * 100 }} %</span> }
              </div>
              <button class="btn" type="button" (click)="reserver(r)">Réserver <span class="fleche">→</span></button>
            </div>
          </article>
        } @empty {
          <div class="vide card" style="grid-column:1/-1">
            <app-voiture categorie="BERLINE" />
            <p><b>Rien de libre avec ces critères.</b><br>Essayez d'autres dates ou une autre agence.</p>
          </div>
        }
      </div>
    }
  `,
})
export class RechercheComponent implements OnInit {
  api = inject(ApiService);
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private notif = inject(NotificationService);

  today = aujourdhui();
  carburants = ['ESSENCE', 'DIESEL', 'HYBRIDE', 'ELECTRIQUE'];
  loading = signal(false);
  resultats = signal<VehiculeDisponible[] | null>(null);
  filtreBoite = signal('');
  prixMax = signal<number | null>(null);
  tri = signal<Tri>('prix-asc');

  form = this.fb.group({
    agenceId: [null as number | null],
    debut: [plusJours(this.today, 1), [Validators.required, pasDansLePasse()]],
    fin: [plusJours(this.today, 4), Validators.required],
    categorie: [null as string | null],
    carburant: [null as string | null],
    nbPlaces: [null as number | null, [Validators.min(1), Validators.max(9)]],
  }, { validators: periodeValide('debut', 'fin', 30) });

  /** Filtres et tri appliqués côté client sur les résultats. */
  filtres = computed(() => {
    const boite = this.filtreBoite();
    const max = this.prixMax();
    const liste = (this.resultats() ?? [])
      .filter(r => !boite || r.vehicule.boiteVitesse === boite)
      .filter(r => max === null || max === undefined || r.prix.total <= max);
    const tri = this.tri();
    return [...liste].sort((a, b) => {
      switch (tri) {
        case 'prix-desc': return b.prix.total - a.prix.total;
        case 'marque': return (a.vehicule.marque + a.vehicule.modele).localeCompare(b.vehicule.marque + b.vehicule.modele);
        case 'places': return b.vehicule.nbPlaces - a.vehicule.nbPlaces;
        default: return a.prix.total - b.prix.total;
      }
    });
  });

  ngOnInit() { this.rechercher(); }

  rechercher() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    this.loading.set(true);
    this.api.disponibles({ agenceId: v.agenceId, debut: v.debut!, fin: v.fin!, categorie: v.categorie,
      carburant: v.carburant, nbPlaces: v.nbPlaces }).subscribe({
      next: r => { this.resultats.set(r); this.loading.set(false); },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }

  reserver(r: VehiculeDisponible) {
    const v = this.form.getRawValue();
    sessionStorage.setItem(SELECTION_KEY, JSON.stringify(r));
    this.router.navigate(['/reserver', r.vehicule.id], { queryParams: { debut: v.debut, fin: v.fin } });
  }
}
