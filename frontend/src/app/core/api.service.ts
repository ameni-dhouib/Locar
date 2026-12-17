import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { API_URL } from './config';
import {
  Agence, Annulation, Categorie, Contrat, ModePaiement, OptionLoc, Page, PlanningVehicule, Reservation, Simulation,
  StatsActivite, StatsFlotte, TableauBord, VehiculeDisponible,
} from './models';

const V1 = `${API_URL}/api/v1`;

function params(obj: Record<string, unknown>): HttpParams {
  let p = new HttpParams();
  Object.entries(obj).forEach(([k, v]) => {
    if (v !== null && v !== undefined && v !== '') p = p.set(k, String(v));
  });
  return p;
}

export interface OptionChoix { optionId: number; quantite: number; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  /* Référentiels (mis en cache) */
  readonly agences$ = this.http.get<Agence[]>(`${V1}/agences`).pipe(shareReplay(1));
  readonly categories$ = this.http.get<Categorie[]>(`${V1}/categories`).pipe(shareReplay(1));
  readonly options$ = this.http.get<OptionLoc[]>(`${V1}/options`).pipe(shareReplay(1));

  /* Véhicules */
  disponibles(f: { agenceId?: number | null; debut: string; fin: string; categorie?: string | null; carburant?: string | null; nbPlaces?: number | null }) {
    return this.http.get<VehiculeDisponible[]>(`${V1}/vehicules/disponibles`, { params: params(f) });
  }

  /* Réservations */
  simuler(body: { vehiculeId: number; dateDebut: string; dateFin: string; options: OptionChoix[] }) {
    return this.http.post<Simulation>(`${V1}/reservations/simulation`, body);
  }
  creerReservation(body: { clientId?: number | null; vehiculeId: number; agenceRetourId?: number | null; dateDebut: string; dateFin: string; options: OptionChoix[] }) {
    return this.http.post<Reservation>(`${V1}/reservations`, body);
  }
  reservation(id: number) { return this.http.get<Reservation>(`${V1}/reservations/${id}`); }
  reservations(f: Record<string, unknown>): Observable<Page<Reservation>> {
    return this.http.get<Page<Reservation>>(`${V1}/reservations`, { params: params(f) });
  }
  payerAcompte(id: number, mode: ModePaiement) { return this.http.post<Reservation>(`${V1}/reservations/${id}/acompte`, { mode }); }
  previsualiserAnnulation(id: number) { return this.http.get<Annulation>(`${V1}/reservations/${id}/annulation`); }
  annuler(id: number) { return this.http.patch<Annulation>(`${V1}/reservations/${id}/annulation`, {}); }
  tableauDeBord(date: string, agenceId?: number | null) {
    return this.http.get<TableauBord>(`${V1}/reservations/tableau-de-bord`, { params: params({ date, agenceId }) });
  }

  /* Contrats */
  remettre(reservationId: number, body: { niveauCarburantDepart: number; observations?: string }) {
    return this.http.post<Contrat>(`${V1}/reservations/${reservationId}/contrat`, body);
  }
  contrat(id: number) { return this.http.get<Contrat>(`${V1}/contrats/${id}`); }
  retour(contratId: number, body: { dateRetourEffective?: string; kmRetour: number; niveauCarburantRetour: number; agenceRetourId?: number | null; observations?: string }) {
    return this.http.post<Contrat>(`${V1}/contrats/${contratId}/retour`, body);
  }
  documentContrat(id: number) { return this.http.get(`${V1}/contrats/${id}/document`, { responseType: 'blob' }); }

  /* Paiements */
  enregistrerPaiement(body: { reservationId: number; montant: number; type: string; mode: ModePaiement }) {
    return this.http.post(`${V1}/paiements`, body);
  }

  /* Planning & statistiques */
  planning(du: string, au: string, agenceId?: number | null) {
    return this.http.get<PlanningVehicule[]>(`${V1}/planning`, { params: params({ du, au, agenceId }) });
  }
  statsFlotte(annee: number) { return this.http.get<StatsFlotte>(`${V1}/statistiques/flotte`, { params: params({ annee }) }); }
  statsActivite(annee: number) { return this.http.get<StatsActivite>(`${V1}/statistiques/activite`, { params: params({ annee }) }); }
}
