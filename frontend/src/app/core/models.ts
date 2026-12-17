export type Role = 'ADMIN' | 'AGENT' | 'GESTIONNAIRE_FLOTTE' | 'CLIENT';
export type StatutReservation = 'EN_ATTENTE' | 'CONFIRMEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';
export type StatutVehicule = 'DISPONIBLE' | 'LOUE' | 'MAINTENANCE' | 'HORS_SERVICE';
export type Carburant = 'ESSENCE' | 'DIESEL' | 'HYBRIDE' | 'ELECTRIQUE';
export type ModePaiement = 'CARTE' | 'ESPECES' | 'VIREMENT';

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  username: string;
  roles: Role[];
  clientId: number | null;
  agenceId: number | null;
}

export interface SessionUser {
  userId: number;
  username: string;
  roles: Role[];
  clientId: number | null;
  agenceId: number | null;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  nom: string;
  prenom: string;
  telephone: string;
  dateNaissance: string;
  numeroPermis: string;
  datePermis: string;
}

export interface Agence { id: number; nom: string; ville: string; adresse: string; telephone: string; }
export interface Categorie { id: number; libelle: string; prixJournalier: number; caution: number; }
export interface OptionLoc { id: number; libelle: string; prixParJour: number; }

export interface Vehicule {
  id: number; immatriculation: string; marque: string; modele: string; annee: number; kilometrage: number;
  carburant: Carburant; boiteVitesse: 'MANUELLE' | 'AUTOMATIQUE'; nbPlaces: number; statut: StatutVehicule;
  agenceId: number; agenceNom: string; agenceVille: string; categorieId: number; categorieLibelle: string;
  prixJournalier: number; photoUrl?: string | null; photoCredit?: string | null;
}

export interface LigneOption { optionId: number; libelle: string; quantite: number; prixUnitaire: number; total: number; }
export interface DetailJour { jour: string; coefficient: number; prix: number; }

export interface Simulation {
  nbJours: number; prixJournalier: number; prixLocation: number; coutOptions: number; sousTotal: number;
  tauxRemise: number; remise: number; total: number; acompte: number; caution: number;
  options: LigneOption[]; detailJours: DetailJour[];
}

export interface VehiculeDisponible { vehicule: Vehicule; prix: Simulation; }

export interface Reservation {
  id: number; dateDebut: string; dateFin: string; statut: StatutReservation; montantEstime: number;
  acompteRequis: number; acomptePaye: number; dateCreation: string;
  clientId: number; clientNom: string; vehiculeId: number; vehiculeLibelle: string; immatriculation: string;
  categorie: string; agenceDepartId: number; agenceDepartNom: string; agenceRetourId: number;
  agenceRetourNom: string; contratId: number | null; options: LigneOption[];
}

export interface Annulation {
  reservationId: number; statut: StatutReservation; heuresAvantDebut: number; acomptePaye: number;
  pourcentageRembourse: number; montantRembourse: number; montantRetenu: number; regle: string;
}

export interface Contrat {
  id: number; reservationId: number; dateRemise: string; dateRetourEffective: string | null;
  kmDepart: number; kmRetour: number | null; niveauCarburantDepart: number; niveauCarburantRetour: number | null;
  observations: string | null; montantLocation: number; penaliteRetard: number | null;
  fraisKmSupplementaires: number | null; fraisTransfert: number | null; montantFinal: number | null;
  clientNom: string; vehiculeLibelle: string; immatriculation: string; agenceDepartNom: string; agenceRetourNom: string;
}

export interface Page<T> {
  content: T[]; totalElements: number; totalPages: number; number: number; size: number;
}

export interface TableauBord { date: string; agenceId: number | null; departs: Reservation[]; retours: Reservation[]; }

export interface PlanningEvenement { type: 'RESERVATION' | 'MAINTENANCE'; id: number; debut: string; fin: string; statut: string; libelle: string; }
export interface PlanningVehicule {
  vehiculeId: number; immatriculation: string; libelle: string; categorie: string; agence: string; statut: string;
  evenements: PlanningEvenement[];
}

export interface StatItem { label: string; valeur: number; }
export interface StatsFlotte {
  nbVehicules: number; tauxOccupation: number; parStatut: StatItem[]; parCategorie: StatItem[];
  parAgence: StatItem[]; maintenancesParType: StatItem[]; coutMaintenanceParMois: StatItem[];
}
export interface StatsActivite {
  annee: number; chiffreAffairesAnnuel: number; nbClients: number; chiffreAffairesParMois: StatItem[];
  reservationsParMois: StatItem[]; reservationsParStatut: StatItem[]; reservationsParCategorie: StatItem[];
  reservationsParAgence: StatItem[];
}

export interface ApiError {
  status: number; code: string; message: string; fieldErrors?: Record<string, string>;
}

export const STATUT_LIBELLES: Record<StatutReservation, string> = {
  EN_ATTENTE: 'En attente', CONFIRMEE: 'Confirmée', EN_COURS: 'En cours', TERMINEE: 'Terminée', ANNULEE: 'Annulée',
};
