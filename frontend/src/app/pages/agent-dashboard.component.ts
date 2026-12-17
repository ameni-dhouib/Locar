import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { TableauBord } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { SpinnerComponent, StatutBadgeComponent } from '../shared/ui';
import { aujourdhui } from '../shared/validators';

/** Back-office agent : départs et retours du jour de son agence. */
@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe, FormsModule, RouterLink, SpinnerComponent, StatutBadgeComponent],
  template: `
    <div class="toolbar">
      <div><span class="eyebrow">Comptoir</span><h1>Départs <em>&amp;</em> retours</h1></div>
      <span class="spacer"></span>
      <label class="inline">Jour <input type="date" [ngModel]="date()" (ngModelChange)="date.set($event); charger()"></label>
    </div>

    @if (loading()) { <app-spinner /> }
    @if (!loading() && tb(); as t) {
      <div class="kpis stagger">
        <div class="kpi"><span class="kpi-val">{{ t.departs.length }}</span><span class="kpi-lbl">départ(s)</span></div>
        <div class="kpi"><span class="kpi-val">{{ t.retours.length }}</span><span class="kpi-lbl">retour(s) attendu(s)</span></div>
        <div class="kpi"><span class="kpi-val">{{ enRetard(t) }}</span><span class="kpi-lbl">en retard</span></div>
      </div>
      <div class="grid2 top">
        <section class="card">
          <h2>Départs du {{ t.date | date:'d MMMM' }}</h2>
          @for (r of t.departs; track r.id) {
            <div class="ligne">
              <div>
                <b>{{ r.dateDebut | date:'HH:mm' }}</b> · {{ r.clientNom }}
                <div class="muted small">{{ r.vehiculeLibelle }} · {{ r.immatriculation }} · n° {{ r.id }}</div>
              </div>
              <app-statut [statut]="r.statut" />
              @if (r.statut === 'CONFIRMEE' || r.statut === 'EN_ATTENTE') {
                @if (auth.hasRole('AGENT')) { <a class="btn btn-sm" [routerLink]="['/agent/remise', r.id]">Remise</a> }
              }
            </div>
          } @empty { <p class="muted">Aucun départ prévu.</p> }
        </section>
        <section class="card">
          <h2>Retours attendus</h2>
          @for (r of t.retours; track r.id) {
            <div class="ligne">
              <div>
                <b [class.err]="estEnRetard(r.dateFin)">{{ r.dateFin | date:'dd/MM HH:mm' }}</b> · {{ r.clientNom }}
                <div class="muted small">{{ r.vehiculeLibelle }} · {{ r.immatriculation }} · départ {{ r.agenceDepartNom }}</div>
              </div>
              @if (estEnRetard(r.dateFin)) { <span class="badge st-ANNULEE">En retard</span> }
              @if (r.contratId && auth.hasRole('AGENT')) { <a class="btn btn-sm" [routerLink]="['/agent/retour', r.contratId]">Retour</a> }
            </div>
          } @empty { <p class="muted">Aucun retour attendu.</p> }
        </section>
      </div>
    }
  `,
})
export class AgentDashboardComponent implements OnInit {
  private api = inject(ApiService);
  private notif = inject(NotificationService);
  auth = inject(AuthService);

  date = signal(aujourdhui());
  loading = signal(true);
  tb = signal<TableauBord | null>(null);

  ngOnInit() { this.charger(); }

  charger() {
    this.loading.set(true);
    this.api.tableauDeBord(this.date()).subscribe({
      next: t => { this.tb.set(t); this.loading.set(false); },
      error: e => { this.notif.httpError(e); this.loading.set(false); },
    });
  }

  estEnRetard(fin: string) { return new Date(fin).getTime() < Date.now(); }
  enRetard(t: TableauBord) { return t.retours.filter(r => this.estEnRetard(r.dateFin)).length; }
}
