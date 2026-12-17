import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AsyncPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { PlanningEvenement, PlanningVehicule } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { SpinnerComponent } from '../shared/ui';
import { aujourdhui, plusJours } from '../shared/validators';

interface Barre { evt: PlanningEvenement; left: number; width: number; }

/** Planning de la flotte : diagramme de Gantt (une ligne par véhicule, une colonne par jour). */
@Component({
  standalone: true,
  imports: [AsyncPipe, DatePipe, FormsModule, SpinnerComponent],
  template: `
    <div class="toolbar">
      <div><span class="eyebrow">Flotte</span><h1>Planning <em>de la flotte</em></h1></div>
      <span class="spacer"></span>
      <button class="btn btn-ghost btn-sm" (click)="decaler(-7)">← 7 j</button>
      <label class="inline">Du <input type="date" [ngModel]="du()" (ngModelChange)="du.set($event); charger()"></label>
      <button class="btn btn-ghost btn-sm" (click)="decaler(7)">7 j →</button>
      <label class="inline">Durée
        <select [ngModel]="nbJours()" (ngModelChange)="nbJours.set(+$event); charger()">
          <option [ngValue]="14">2 semaines</option><option [ngValue]="31">1 mois</option><option [ngValue]="62">2 mois</option>
        </select>
      </label>
      @if (!auth.hasRole('AGENT') || auth.hasRole('ADMIN')) {
        <label class="inline">Agence
          <select [ngModel]="agenceId()" (ngModelChange)="agenceId.set($event); charger()">
            <option [ngValue]="null">Toutes</option>
            @for (a of api.agences$ | async; track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }
          </select>
        </label>
      }
    </div>
    <div class="legende small">
      <span><i class="lg lg-CONFIRMEE"></i>Confirmée</span>
      <span><i class="lg lg-EN_COURS"></i>En cours</span>
      <span><i class="lg lg-EN_ATTENTE"></i>En attente</span>
      <span><i class="lg lg-TERMINEE"></i>Terminée</span>
      <span><i class="lg lg-MAINTENANCE"></i>Maintenance</span>
    </div>

    @if (loading()) { <app-spinner /> }
    @else {
      <div class="gantt card" [style.--jours]="jours().length">
        <div class="g-head">
          <div class="g-label">Véhicule</div>
          <div class="g-days">
            @for (j of jours(); track j) {
              <div class="g-day" [class.we]="estWeekend(j)" [class.today]="j === today">
                <span>{{ j | date:'EEE' }}</span><b>{{ j | date:'d' }}</b>
              </div>
            }
          </div>
        </div>
        @for (v of lignes(); track v.vehicule.vehiculeId) {
          <div class="g-row">
            <div class="g-label">
              <b>{{ v.vehicule.immatriculation }}</b>
              <span class="muted small">{{ v.vehicule.libelle }} · {{ v.vehicule.categorie }}</span>
            </div>
            <div class="g-track">
              @for (j of jours(); track j) { <div class="g-cell" [class.we]="estWeekend(j)"></div> }
              @for (b of v.barres; track b.evt.type + b.evt.id) {
                <div class="g-bar" [class]="'g-bar bar-' + (b.evt.type === 'MAINTENANCE' ? 'MAINTENANCE' : b.evt.statut)"
                     [style.left.%]="b.left" [style.width.%]="b.width"
                     [title]="titre(b.evt)">{{ b.evt.type === 'MAINTENANCE' ? '🔧 ' : '' }}{{ b.evt.libelle }}</div>
              }
            </div>
          </div>
        } @empty { <p class="muted center">Aucun véhicule.</p> }
      </div>
    }
  `,
})
export class PlanningComponent implements OnInit {
  api = inject(ApiService);
  auth = inject(AuthService);
  private notif = inject(NotificationService);

  today = aujourdhui();
  du = signal(plusJours(this.today, -3));
  nbJours = signal(14);
  agenceId = signal<number | null>(null);
  loading = signal(true);
  data = signal<PlanningVehicule[]>([]);

  jours = computed(() => Array.from({ length: this.nbJours() }, (_, i) => plusJours(this.du(), i)));

  /** Position des barres en % de la fenêtre affichée. */
  lignes = computed(() => {
    const debut = new Date(this.du() + 'T00:00:00').getTime();
    const total = this.nbJours() * 86400000;
    return this.data().map(v => ({
      vehicule: v,
      barres: v.evenements.map(evt => {
        const s = Math.max(new Date(evt.debut).getTime(), debut);
        const e = Math.min(new Date(evt.fin).getTime(), debut + total);
        return { evt, left: ((s - debut) / total) * 100, width: Math.max(((e - s) / total) * 100, 0.8) } as Barre;
      }).filter(b => b.left < 100 && b.width > 0),
    }));
  });

  ngOnInit() { this.charger(); }

  charger() {
    this.loading.set(true);
    const au = plusJours(this.du(), this.nbJours() - 1);
    this.api.planning(this.du(), au, this.agenceId()).subscribe({
      next: d => { this.data.set(d); this.loading.set(false); },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }

  decaler(n: number) { this.du.set(plusJours(this.du(), n)); this.charger(); }
  estWeekend(j: string) { const d = new Date(j + 'T00:00:00').getDay(); return d === 0 || d === 6; }
  titre(e: PlanningEvenement) {
    const f = (s: string) => new Date(s).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
    return `${e.type === 'MAINTENANCE' ? 'Maintenance ' + e.libelle : 'Réservation n° ' + e.id + ' — ' + e.libelle} (${e.statut})\n${f(e.debut)} → ${f(e.fin)}`;
  }
}
