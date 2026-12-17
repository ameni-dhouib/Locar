# TP6 — Conception : diagramme de classes, MCD et MLD

## 1. Diagramme de classes (Mermaid)

Le diagramme se visualise directement dans GitHub / VS Code (extension Mermaid) ou sur https://mermaid.live.

```mermaid
classDiagram
    direction LR

    class Utilisateur {
        +Long id
        +String username
        +String password  «haché BCrypt»
        +String email
        +boolean actif
    }
    class Role {
        +Long id
        +RoleName nom
    }
    class RoleName {
        <<enumeration>>
        ADMIN
        AGENT
        GESTIONNAIRE_FLOTTE
        CLIENT
    }
    class Agent {
        +Long id
        +String nom
        +String prenom
        +String telephone
    }
    class Client {
        +Long id
        +String nom
        +String prenom
        +String email
        +String telephone
        +LocalDate dateNaissance
        +String numeroPermis  «unique»
        +LocalDate datePermis
        +boolean supprime  «soft delete»
    }
    class Agence {
        +Long id
        +String nom
        +String ville
        +String adresse
        +String telephone
    }
    class Categorie {
        +Long id
        +String libelle
        +BigDecimal prixJournalier
        +BigDecimal caution
    }
    class TarifSaisonnier {
        +Long id
        +String libelle
        +LocalDate dateDebut
        +LocalDate dateFin
        +BigDecimal coefficient
    }
    class Vehicule {
        +Long id
        +String immatriculation  «unique»
        +String marque
        +String modele
        +Integer annee
        +Integer kilometrage
        +Carburant carburant
        +BoiteVitesse boiteVitesse
        +Integer nbPlaces
        +StatutVehicule statut
        +boolean supprime  «soft delete»
    }
    class StatutVehicule {
        <<enumeration>>
        DISPONIBLE
        LOUE
        MAINTENANCE
        HORS_SERVICE
    }
    class Option {
        +Long id
        +String libelle
        +BigDecimal prixParJour
    }
    class Reservation {
        +Long id
        +LocalDateTime dateDebut
        +LocalDateTime dateFin
        +StatutReservation statut
        +BigDecimal montantEstime
        +LocalDateTime dateCreation
    }
    class StatutReservation {
        <<enumeration>>
        EN_ATTENTE
        CONFIRMEE
        EN_COURS
        TERMINEE
        ANNULEE
    }
    class LigneOption {
        +Long id
        +Integer quantite
        +BigDecimal prixUnitaire
    }
    class Contrat {
        +Long id
        +LocalDateTime dateRemise
        +LocalDateTime dateRetourEffective
        +Integer kmDepart
        +Integer kmRetour
        +Integer niveauCarburantDepart
        +Integer niveauCarburantRetour
        +String observations
        +BigDecimal penaliteRetard
        +BigDecimal fraisKmSupplementaires
        +BigDecimal fraisTransfert
        +BigDecimal montantFinal
    }
    class Paiement {
        +Long id
        +BigDecimal montant
        +LocalDateTime datePaiement
        +TypePaiement type
        +ModePaiement mode
    }
    class TypePaiement {
        <<enumeration>>
        ACOMPTE
        SOLDE
        CAUTION
        PENALITE
        REMBOURSEMENT
    }
    class ModePaiement {
        <<enumeration>>
        CARTE
        ESPECES
        VIREMENT
    }
    class Maintenance {
        +Long id
        +TypeMaintenance type
        +LocalDate dateDebut
        +LocalDate dateFin
        +BigDecimal cout
        +String description
    }
    class TypeMaintenance {
        <<enumeration>>
        REVISION
        REPARATION
        CONTROLE
    }

    Utilisateur "0..*" -- "1..*" Role : possède
    Client "0..1" -- "1" Utilisateur : compte
    Agent "0..1" -- "1" Utilisateur : compte
    Agence "1" -- "0..*" Agent : emploie
    Agence "1" -- "0..*" Vehicule : héberge
    Categorie "1" -- "0..*" Vehicule : classe
    TarifSaisonnier "0..*" -- "1..*" Categorie : s'applique à
    Client "1" -- "0..*" Reservation : effectue
    Vehicule "1" -- "0..*" Reservation : concerne
    Agence "1" -- "0..*" Reservation : agence de départ
    Agence "1" -- "0..*" Reservation : agence de retour
    Reservation "1" *-- "0..*" LigneOption : contient
    Option "1" -- "0..*" LigneOption : choisie dans
    Reservation "1" -- "0..1" Contrat : donne lieu à
    Reservation "1" -- "0..*" Paiement : réglée par
    Vehicule "1" -- "0..*" Maintenance : subit

    Utilisateur ..> RoleName
    Vehicule ..> StatutVehicule
    Reservation ..> StatutReservation
    Paiement ..> TypePaiement
    Paiement ..> ModePaiement
    Maintenance ..> TypeMaintenance
```

Remarques de conception :

* **Reservation ⟷ Option (N..N)** est réifiée par la classe d'association **LigneOption** (quantité et prix
  unitaire figé au moment de la réservation).
* **Utilisateur ⟷ Client / Agent (1..1)** : la relation est portée par `Client.utilisateur` et
  `Agent.utilisateur` (unidirectionnelle) ; un Client peut exister sans compte (créé au comptoir par un agent).
* **Contrat ⟷ Reservation (1..1)** : un contrat n'existe qu'à partir de la remise du véhicule.
* Les champs `supprime` de **Client** et **Vehicule** implémentent la suppression logique (R10).
* Les champs `penaliteRetard`, `fraisKmSupplementaires`, `fraisTransfert`, `montantFinal` du **Contrat**
  mémorisent le calcul effectué au retour (R7, R9).

## 2. Modèle conceptuel de données (MCD — formalisme Merise)

```
 ROLE (idRole, nom)                                   UTILISATEUR (idUtilisateur, username, password, email, actif)
   └──────────── 0,n ─── POSSEDER ─── 1,n ──────────────┘
 UTILISATEUR 0,1 ─── AVOIR_COMPTE_CLIENT ─── 1,1 CLIENT (idClient, nom, prenom, email, telephone,
                                                             dateNaissance, numeroPermis, datePermis, supprime)
 UTILISATEUR 0,1 ─── AVOIR_COMPTE_AGENT ─── 1,1 AGENT (idAgent, nom, prenom, telephone)
 AGENT 1,1 ─── TRAVAILLER ─── 0,n AGENCE (idAgence, nom, ville, adresse, telephone)
 VEHICULE (idVehicule, immatriculation, marque, modele, annee, kilometrage, carburant, boiteVitesse,
           nbPlaces, statut, supprime)
 VEHICULE 1,1 ─── RATTACHER ─── 0,n AGENCE
 VEHICULE 1,1 ─── APPARTENIR ─── 0,n CATEGORIE (idCategorie, libelle, prixJournalier, caution)
 TARIF_SAISONNIER (idTarif, libelle, dateDebut, dateFin, coefficient) 1,n ─── CONCERNER ─── 0,n CATEGORIE
 RESERVATION (idReservation, dateDebut, dateFin, statut, montantEstime, dateCreation)
 RESERVATION 1,1 ─── EFFECTUER ─── 0,n CLIENT
 RESERVATION 1,1 ─── PORTER_SUR ─── 0,n VEHICULE
 RESERVATION 1,1 ─── PARTIR_DE ─── 0,n AGENCE
 RESERVATION 1,1 ─── RETOURNER_A ─── 0,n AGENCE
 RESERVATION 0,n ─── INCLURE (quantite, prixUnitaire) ─── 0,n OPTION (idOption, libelle, prixParJour)
 CONTRAT (idContrat, dateRemise, dateRetourEffective, kmDepart, kmRetour, niveauCarburantDepart,
          niveauCarburantRetour, observations, penaliteRetard, fraisKmSupplementaires, fraisTransfert,
          montantFinal) 1,1 ─── ETABLIR ─── 0,1 RESERVATION
 PAIEMENT (idPaiement, montant, datePaiement, type, mode) 1,1 ─── REGLER ─── 0,n RESERVATION
 MAINTENANCE (idMaintenance, type, dateDebut, dateFin, cout, description) 1,1 ─── SUBIR ─── 0,n VEHICULE
```

## 3. Modèle logique / physique de données (MLD — MySQL)

Clés primaires soulignées (`#` = clé étrangère). Toutes les clés primaires sont des `BIGINT AUTO_INCREMENT`.

| Table | Colonnes |
|---|---|
| **roles** | <u>id</u>, nom `VARCHAR(30) UNIQUE` |
| **utilisateurs** | <u>id</u>, username `UNIQUE`, password, email `UNIQUE`, actif |
| **utilisateur_roles** | <u>#utilisateur_id, #role_id</u> |
| **agences** | <u>id</u>, nom, ville, adresse, telephone |
| **agents** | <u>id</u>, nom, prenom, telephone, #utilisateur_id `UNIQUE NOT NULL`, #agence_id `NOT NULL` |
| **clients** | <u>id</u>, nom, prenom, email, telephone, date_naissance, numero_permis `UNIQUE`, date_permis, supprime, #utilisateur_id `UNIQUE NULL` |
| **categories** | <u>id</u>, libelle `UNIQUE`, prix_journalier `DECIMAL(10,2)`, caution `DECIMAL(10,2)` |
| **tarifs_saisonniers** | <u>id</u>, libelle, date_debut, date_fin, coefficient `DECIMAL(5,2)` |
| **tarif_categories** | <u>#tarif_id, #categorie_id</u> |
| **vehicules** | <u>id</u>, immatriculation `UNIQUE`, marque, modele, annee, kilometrage, carburant, boite_vitesse, nb_places, statut, supprime, #agence_id, #categorie_id |
| **options** | <u>id</u>, libelle `UNIQUE`, prix_par_jour |
| **reservations** | <u>id</u>, date_debut, date_fin, statut, montant_estime, date_creation, rappel_depart_envoye, rappel_retour_envoye, #client_id, #vehicule_id, #agence_depart_id, #agence_retour_id — index (vehicule_id, date_debut, date_fin), index (statut) |
| **lignes_options** | <u>id</u>, quantite, prix_unitaire, #reservation_id, #option_id — `UNIQUE (reservation_id, option_id)` |
| **contrats** | <u>id</u>, date_remise, date_retour_effective, km_depart, km_retour, niveau_carburant_depart, niveau_carburant_retour, observations, penalite_retard, frais_km_supplementaires, frais_transfert, montant_final, #reservation_id `UNIQUE` |
| **paiements** | <u>id</u>, montant, date_paiement, type, mode, #reservation_id |
| **maintenances** | <u>id</u>, type, date_debut, date_fin, cout, description, #vehicule_id |

Le schéma physique est généré par Hibernate (`spring.jpa.hibernate.ddl-auto=update`) à partir des entités du
package `tn.isims.location.entities`.

## 4. Stratégies de chargement et problème N+1

| Relation | Chargement | Justification |
|---|---|---|
| `Utilisateur.roles` | EAGER | quelques rôles, nécessaires à chaque authentification |
| toutes les `@ManyToOne` (véhicule → agence/catégorie, réservation → client/véhicule/agences, …) | LAZY | chargées à la demande par `@EntityGraph` |
| toutes les `@OneToMany` / `@ManyToMany` | LAZY | collections potentiellement volumineuses |
| `Reservation.contrat` (côté inverse du 1..1) | LAZY + toujours inclus dans l'EntityGraph / `JOIN FETCH` | un côté inverse `@OneToOne` n'est pas vraiment paresseux sans *bytecode enhancement* |

Le N+1 est évité par :
* `@NamedEntityGraph("Reservation.details")` (client, véhicule + catégorie + agence, agences, contrat) utilisé par la
  recherche multicritère paginée `findAll(Specification, Pageable)` ;
* `@NamedEntityGraph("Vehicule.details")` pour la liste paginée de la flotte ;
* `JOIN FETCH` dans `findDisponibles`, `findPourPlanning` (réservations, maintenances, véhicules) : le planning
  complet est construit en **3 requêtes** quel que soit le nombre de véhicules ;
* `hibernate.default_batch_fetch_size=20` pour les collections restantes (options, paiements d'une page).
