# TP6 — Location de voitures multi-agences (Spring Boot 3 + Angular 18)

```
TP6-LocationVoitures/
├── backend/    Spring Boot 3.5 · Java 17 · Spring Data JPA · Spring Security JWT · MapStruct · SpringDoc
├── frontend/   Angular 18 (standalone, signals) · Chart.js
└── docs/       conception.md : diagramme de classes (Mermaid), MCD, MLD, stratégies de chargement
```

## Lancer le projet

### Backend avec MySQL (configuration demandée par le TP)
MySQL doit tourner sur `localhost:3306`. La base `location_voitures` est créée automatiquement.

```powershell
cd backend; $env:DB_USERNAME="root"; $env:DB_PASSWORD="votre_mot_de_passe"; .\mvnw.cmd spring-boot:run
```

### Backend sans MySQL (profil de démonstration H2 en mémoire)
```powershell
cd backend; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Au premier démarrage, `DataInitializer` insère un jeu de démonstration (3 agences, 4 catégories, 12 véhicules,
options, tarifs saisonniers, 5 réservations à différents statuts, maintenances).

* API : http://localhost:8080 (port modifiable : `$env:SERVER_PORT="8090"` avant le lancement)
* Swagger UI : http://localhost:8080/swagger-ui.html (bouton **Authorize** → coller l'`accessToken`)
* Console H2 (profil h2) : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:location`)

### Tests
```powershell
cd backend; .\mvnw.cmd test
```
36 tests : tarification (R4), règles R1–R3, retour/frais (R7–R9), validation, intégration MockMvc (sécurité + parcours).

### Frontend
```powershell
cd frontend; npm install; npm start
```
Application sur http://localhost:4200. Le serveur Angular relaie les appels `/api` vers le backend
(`proxy.conf.js`, cible `http://localhost:8080` par défaut).

> **Port 8080 déjà pris ?** Sur un poste où Oracle est installé, son écouteur (`TNSLSNR`) occupe souvent le
> port 8080 et le backend ne démarre pas. Lancez alors le backend sur un autre port et indiquez-le au frontend :
>
> ```powershell
> cd backend; $env:SERVER_PORT="8090"; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
> ```
> ```powershell
> cd frontend; $env:BACKEND_URL="http://localhost:8090"; npm start
> ```

## Comptes de démonstration

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| admin | Admin@123 | ADMIN |
| gestionnaire | Gestion@123 | GESTIONNAIRE_FLOTTE |
| agent.sfax | Agent@123 | AGENT (Sfax Centre) |
| agent.tunis | Agent@123 | AGENT (Tunis Aéroport) |
| client | Client@123 | CLIENT |

## Correspondance avec l'énoncé

| Partie | Où |
|---|---|
| §1 Diagramme de classes, MCD, MLD | `docs/conception.md` |
| A — Structure (entities, dao, dto/request+response, mapper, service.interfaces/impl, controller, security, exception, config) | `backend/src/main/java/tn/isims/location` |
| B — Relations LAZY/EAGER, anti N+1 | `@NamedEntityGraph` sur `Vehicule`/`Reservation`, `JOIN FETCH` dans les repositories |
| B — R1 chevauchement, R2 âge/permis, R3 durée | `service/impl/ReglesReservation` |
| B — R4 tarification saisonnière + options + remises | `service/impl/TarificationServiceImpl` |
| B — R5 cycle de vie + acompte 30 % | `entities/enums/StatutReservation`, `service/impl/CycleVieReservation` |
| B — R6 annulation 72 h / 24 h | `ReservationServiceImpl.previsualiserAnnulation/annuler` |
| B — R7 retard, km supplémentaires ; R8 retour véhicule et révision 15 000 km ; R9 transfert | `service/impl/ContratServiceImpl` |
| B — R10 suppression logique | `VehiculeServiceImpl`, `ClientServiceImpl` |
| B — Recherche disponibilités, recherche multicritère paginée, historiques | `VehiculeRepository.findDisponibles`, `dao/spec/*Specifications`, `ClientController`, `MaintenanceController` |
| B — Email de confirmation + rappels `@Scheduled` | `NotificationServiceImpl`, `RappelScheduler` (mail désactivé par défaut → journalisé ; `MAIL_ENABLED=true` pour envoyer) |
| C — DTO + MapStruct, Bean Validation + contraintes personnalisées | `dto/*`, `mapper/*`, `validation/@PeriodeValide`, `validation/@Immatriculation` |
| C — REST + gestion d'erreurs + Swagger | `controller/*`, `exception/GlobalExceptionHandler`, `config/OpenApiConfig` |
| D — JWT access/refresh, filtre, matrice des rôles, `@PreAuthorize` avec expressions métier, CORS stateless | `security/*` (bean `@sec`) |
| G — Angular | `frontend/src/app` (voir ci-dessous) |

### Écrans Angular
* **Authentification** : connexion, inscription client ; access token en mémoire, refresh token en
  `sessionStorage` ; intercepteur qui rafraîchit le token sur 401 puis rejoue la requête.
* **Guards** `authGuard` / `roleGuard` / `guestGuard` et menu dépendant du rôle.
* **Recherche de véhicules** : filtres (dates, agence, catégorie, boîte, carburant, places), tri, prix total.
* **Tunnel de réservation** : options, simulation tarifaire en direct (détail jour par jour), paiement de
  l'acompte, confirmation.
* **Espace client** : mes réservations, annulation avec aperçu du remboursement, téléchargement du contrat.
* **Back-office agent** : départs/retours du jour, écran de remise (km, carburant), écran de retour avec
  estimation des frais.
* **Planning Gantt** de la flotte, **tableau de bord statistique** (Chart.js), recherche paginée des réservations.

## Photos des véhicules
Les véhicules du jeu de démonstration ont de vraies photos des modèles (champ `photoUrl` / `photoCredit` de
`Vehicule`, renseignable aussi via `POST/PUT /api/vehicules`). Elles proviennent de **Wikimedia Commons** sous
licences Creative Commons (CC BY / CC BY-SA) : l'auteur et la licence de chaque photo sont dans
`config/PhotosDemo.java` et s'affichent au survol de la carte. Sans photo (ou hors ligne), l'interface affiche une
silhouette dessinée de la catégorie.

> Base MySQL déjà initialisée avant cet ajout : les colonnes sont créées par Hibernate (`ddl-auto=update`) mais
> le jeu de démo n'est pas rejoué ; videz la base (ou utilisez le profil `h2`) pour obtenir les photos.

## Choix et hypothèses
* Montants en euros, arrondis à 2 décimales (`RoundingMode.HALF_UP`).
* La remise de durée (10 % dès 7 jours, 15 % dès 15 jours) s'applique au total location + options.
* Le client confirme sa réservation en payant l'acompte (`POST /api/reservations/{id}/acompte`) ;
  la confirmation revérifie la disponibilité sous verrou pessimiste.
* L'email est simulé (journal) tant que `app.mail.enabled=false` ; un serveur SMTP de test type MailHog
  (`localhost:1025`) peut être utilisé.
* Les parties E et F ne figurent pas dans l'énoncé fourni (il passe de D à G).
