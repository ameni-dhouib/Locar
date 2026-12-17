import { AfterViewInit, Component, ElementRef, OnDestroy, inject, signal, viewChildren } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { forkJoin, of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { StatItem, StatsActivite, StatsFlotte } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { SpinnerComponent } from '../shared/ui';

Chart.register(...registerables);
Chart.defaults.font.family = '"Bricolage Grotesque", system-ui, sans-serif';
Chart.defaults.color = '#4b443a';
Chart.defaults.borderColor = '#e0d6c4';

const PALETTE = ['#c4531f', '#1d5c70', '#4c6131', '#d79a1e', '#1e1b17', '#b0352f', '#7c9aa3', '#a59a88'];
const COULEURS_STATUT: Record<string, string> = {
  DISPONIBLE: '#4c6131', LOUE: '#c4531f', MAINTENANCE: '#d79a1e', HORS_SERVICE: '#a59a88',
  EN_ATTENTE: '#d79a1e', CONFIRMEE: '#1d5c70', EN_COURS: '#c4531f', TERMINEE: '#4c6131', ANNULEE: '#b0352f',
};

/** Tableau de bord statistique (Chart.js) : flotte pour ADMIN / GESTIONNAIRE_FLOTTE, activité pour ADMIN. */
@Component({
  standalone: true,
  imports: [CurrencyPipe, DecimalPipe, FormsModule, SpinnerComponent],
  template: `
    <div class="toolbar">
      <div><span class="eyebrow">Tableau de bord</span><h1>La flotte <em>en chiffres</em></h1></div>
      <span class="spacer"></span>
      <label class="inline">Année
        <select [ngModel]="annee()" (ngModelChange)="annee.set(+$event); charger()">
          @for (a of annees; track a) { <option [ngValue]="a">{{ a }}</option> }
        </select>
      </label>
    </div>
    @if (loading()) { <app-spinner /> }
    @if (flotte(); as f) {
      <div class="kpis stagger">
        <div class="kpi"><span class="kpi-val">{{ f.nbVehicules }}</span><span class="kpi-lbl">véhicules</span></div>
        <div class="kpi"><span class="kpi-val">{{ f.tauxOccupation | number:'1.0-1' }} %</span><span class="kpi-lbl">taux d'occupation</span></div>
        <div class="kpi"><span class="kpi-val">{{ somme(f.coutMaintenanceParMois) | currency:'EUR':'symbol':'1.0-0' }}</span><span class="kpi-lbl">coût maintenance {{ annee() }}</span></div>
        @if (activite(); as a) {
          <div class="kpi"><span class="kpi-val">{{ a.chiffreAffairesAnnuel | currency:'EUR':'symbol':'1.0-0' }}</span><span class="kpi-lbl">chiffre d'affaires {{ a.annee }}</span></div>
          <div class="kpi"><span class="kpi-val">{{ a.nbClients }}</span><span class="kpi-lbl">clients</span></div>
        }
      </div>
    }
    <div class="charts" [class.hidden]="loading()">
      <section class="card chart"><h3>Flotte par statut</h3><canvas #c data-id="statut"></canvas></section>
      <section class="card chart"><h3>Véhicules par catégorie</h3><canvas #c data-id="categorie"></canvas></section>
      <section class="card chart"><h3>Véhicules par agence</h3><canvas #c data-id="agence"></canvas></section>
      <section class="card chart"><h3>Coût de maintenance par mois</h3><canvas #c data-id="maintenance"></canvas></section>
      @if (estAdmin) {
        <section class="card chart wide"><h3>Chiffre d'affaires par mois</h3><canvas #c data-id="ca"></canvas></section>
        <section class="card chart"><h3>Réservations par mois</h3><canvas #c data-id="resaMois"></canvas></section>
        <section class="card chart"><h3>Réservations par statut</h3><canvas #c data-id="resaStatut"></canvas></section>
        <section class="card chart"><h3>Catégories les plus louées</h3><canvas #c data-id="resaCat"></canvas></section>
        <section class="card chart"><h3>Réservations par agence</h3><canvas #c data-id="resaAgence"></canvas></section>
      }
    </div>
  `,
})
export class StatistiquesComponent implements AfterViewInit, OnDestroy {
  private api = inject(ApiService);
  private notif = inject(NotificationService);
  estAdmin = inject(AuthService).hasRole('ADMIN');

  canvases = viewChildren<ElementRef<HTMLCanvasElement>>('c');
  annees = [new Date().getFullYear() - 1, new Date().getFullYear(), new Date().getFullYear() + 1];
  annee = signal(new Date().getFullYear());
  loading = signal(true);
  flotte = signal<StatsFlotte | null>(null);
  activite = signal<StatsActivite | null>(null);
  private charts: Chart[] = [];

  ngAfterViewInit() { this.charger(); }
  ngOnDestroy() { this.charts.forEach(c => c.destroy()); }

  somme(items: StatItem[]) { return items.reduce((s, i) => s + i.valeur, 0); }

  charger() {
    this.loading.set(true);
    forkJoin({
      flotte: this.api.statsFlotte(this.annee()),
      activite: this.estAdmin ? this.api.statsActivite(this.annee()) : of(null),
    }).subscribe({
      next: ({ flotte, activite }) => {
        this.flotte.set(flotte);
        this.activite.set(activite);
        this.loading.set(false);
        setTimeout(() => this.dessiner(flotte, activite));
      },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }

  private canvas(id: string) {
    return this.canvases().find(c => c.nativeElement.dataset['id'] === id)?.nativeElement;
  }

  private dessiner(f: StatsFlotte, a: StatsActivite | null) {
    this.charts.forEach(c => c.destroy());
    this.charts = [];
    this.graph('statut', 'doughnut', f.parStatut, true);
    this.graph('categorie', 'bar', f.parCategorie);
    this.graph('agence', 'bar', f.parAgence);
    this.graph('maintenance', 'bar', f.coutMaintenanceParMois, false, '€');
    if (a) {
      this.graph('ca', 'line', a.chiffreAffairesParMois, false, '€');
      this.graph('resaMois', 'bar', a.reservationsParMois);
      this.graph('resaStatut', 'pie', a.reservationsParStatut, true);
      this.graph('resaCat', 'bar', a.reservationsParCategorie);
      this.graph('resaAgence', 'doughnut', a.reservationsParAgence);
    }
  }

  private graph(id: string, type: 'bar' | 'line' | 'doughnut' | 'pie', items: StatItem[], couleursStatut = false, unite = '') {
    const el = this.canvas(id);
    if (!el) return;
    const rond = type === 'doughnut' || type === 'pie';
    const couleurs = items.map((it, i) => (couleursStatut && COULEURS_STATUT[it.label]) || PALETTE[i % PALETTE.length]);
    const config: ChartConfiguration = {
      type,
      data: {
        labels: items.map(i => i.label.replace('_', ' ')),
        datasets: [{
          label: unite ? `Montant (${unite})` : 'Nombre',
          data: items.map(i => i.valeur),
          backgroundColor: rond ? couleurs : type === 'line' ? 'rgba(196,83,31,.14)' : PALETTE[0],
          borderColor: rond ? '#fffcf6' : PALETTE[0],
          borderWidth: rond ? 3 : 2,
          borderRadius: type === 'bar' ? 6 : 0,
          pointBackgroundColor: '#1e1b17',
          fill: type === 'line',
          tension: 0.3,
        }],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: rond, position: 'right' } },
        scales: rond ? {} : { y: { beginAtZero: true, ticks: { precision: 0 } } },
      },
    };
    this.charts.push(new Chart(el, config));
  }
}
