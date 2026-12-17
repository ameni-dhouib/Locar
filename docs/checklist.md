# TP6 — Checklist des fonctionnalités demandées

Légende : ✅ fait · ⚠️ fait avec une réserve (voir la note) · ➖ hors énoncé

Chemins backend relatifs à `backend/src/main/java/tn/isims/location/`, frontend à `frontend/src/app/`.

## Objectifs généraux

- [x] ✅ Architecture en couches rigoureuse
- [x] ✅ Règles métier avancées (disponibilité, tarification dynamique, pénalités) — R1 à R10
- [x] ✅ API REST sécurisée par JWT avec gestion des rôles
- [x] ✅ DTO, validation, gestion centralisée des erreurs
- [x] ✅ Pagination, filtrage multicritère, statistiques
- [x] ✅ Tests automatisés — 36 tests (`mvnw test`), tous verts
- [x] ✅ Frontend Angular avec authentification et gardes de routes

## 1. Diagramme de classes, MCD / MLD — `docs/conception.md`

- [x] ✅ Diagramme de classes complet (Mermaid) avec cardinalités
- [x] ✅ MCD (formalisme Merise)
- [x] ✅ MLD / modèle physique (tables, clés, contraintes d'unicité, index)
- [x] ✅ Les 13 classes avec leurs attributs : Utilisateur, Role, Agence, Categorie, Vehicule, Client, Option,
      Reservation, LigneOption, Contrat, Paiement, Maintenance, TarifSaisonnier (+ Agent)
- [x] ✅ Utilisateur ↔ Client / Agent 1..1 · Utilisateur ↔ Role N..N · Agence 1..N Vehicule / Agent ·
      Categorie 1..N Vehicule · Reservation N..1 Client / Vehicule · Reservation ↔ Option N..N via LigneOption ·
      Contrat 1..1 Reservation · Paiement N..1 Reservation · Maintenance N..1 Vehicule · TarifSaisonnier ↔ Categorie
- [x] ✅ Immatriculation unique, numéro de permis unique, mot de passe haché

## Partie A — Mise en place du projet — `backend/pom.xml`

- [x] ✅ Maven, Spring Boot 3 (3.5.6), Java 17
- [x] ✅ Dépendances : Web, Data JPA, Security, Validation, Lombok, MySQL Driver, MapStruct, SpringDoc OpenAPI,
      Mail, Test
- [x] ✅ Packages : `entities`, `dao`, `dto` (`request` / `response` séparés), `mapper`, `service.interfaces`,
      `service.impl`, `controller`, `security`, `exception`, `config`

## Partie B — Couche métier

### Entités et chargement
- [x] ✅ Relations `@OneToOne`, `@OneToMany`, `@ManyToMany`, `@ManyToOne`
- [x] ✅ Stratégies LAZY / EAGER justifiées (tableau dans `docs/conception.md` §4)
- [x] ✅ Anti N+1 : `@NamedEntityGraph` (`Reservation.details`, `Vehicule.details`) + `JOIN FETCH`
      (`findDisponibles`, `findPourPlanning`) + `default_batch_fetch_size`

### Règles de gestion
- [x] ✅ **R1** chevauchement réservation active (CONFIRMEE / EN_COURS) **et** maintenance — `ReglesReservation`
      (revérifié sous verrou pessimiste à la confirmation)
- [x] ✅ **R2** âge ≥ 21 ans, permis > 2 ans, > 3 ans pour SUV / UTILITAIRE — `ReglesReservation`
- [x] ✅ **R3** durée 1 à 30 jours, pas de réservation dans le passé — `ReglesReservation`
- [x] ✅ **R4** tarif journalier × jours × coefficient saisonnier **jour par jour** + options ; remise 10 % ≥ 7 j,
      15 % ≥ 15 j — `TarificationServiceImpl`
- [x] ✅ **R5** EN_ATTENTE → CONFIRMEE (acompte 30 %) → EN_COURS (remise + contrat) → TERMINEE (retour) ;
      transition invalide → exception métier 409 — `StatutReservation`, `CycleVieReservation`
- [x] ✅ **R6** annulation : > 72 h remboursement total, 72–24 h 50 % retenu, < 24 h rien —
      `ReservationServiceImpl.annuler`
- [x] ✅ **R7** pénalité 1,5 × tarif / jour de retard entamé ; 200 km/jour inclus puis 0,20 €/km ;
      km retour ≥ km départ — `ContratServiceImpl`
- [x] ✅ **R8** véhicule → DISPONIBLE, kilométrage mis à jour, MAINTENANCE automatique tous les 15 000 km
- [x] ✅ **R9** retour dans une autre agence → transfert du véhicule + frais de transfert
- [x] ✅ **R10** suppression logique des clients et véhicules ayant un historique (suppression physique
      seulement s'il n'y en a pas) — `VehiculeServiceImpl`, `ClientServiceImpl`

### Services en plus du CRUD
- [x] ✅ Véhicules disponibles (agence, période, catégorie, carburant, places) avec prix calculé —
      `GET /api/v1/vehicules/disponibles`
- [x] ✅ Recherche multicritère des réservations (client, véhicule, statut, intervalle de dates, agence),
      paginée et triée — `Specification` + `Pageable`, `GET /api/v1/reservations`
- [x] ✅ Historique de location d'un client — `GET /api/v1/clients/{id}/reservations`
- [x] ✅ Historique de maintenance d'un véhicule — `GET /api/v1/vehicules/{id}/maintenances`
- [x] ⚠️ E-mail de confirmation + rappels `@Scheduled` la veille du départ et la veille du retour —
      `NotificationServiceImpl`, `RappelScheduler`
      *Note : l'envoi réel est désactivé par défaut (mail journalisé) ; `MAIL_ENABLED=true` + un serveur SMTP.*

## Partie C — API REST, DTO, erreurs

- [x] ✅ Aucune entité exposée : DTO requête (`CreateReservationRequest`…) / réponse (`ReservationResponse`…),
      conversion MapStruct (`mapper/`)
- [x] ✅ Bean Validation : `@NotBlank`, `@Email`, `@Future`, `@Past`, `@Pattern`, `@Min/@Max`…
- [x] ✅ Contraintes personnalisées : `@PeriodeValide` (fin après début) **et** `@Immatriculation`
- [x] ✅ Gestion centralisée des erreurs (`GlobalExceptionHandler`, format `ApiError`, codes 400/401/403/404/409/422)
- [x] ✅ Conventions REST, URI en `/api/v1/...` :
  - [x] `GET /api/v1/vehicules/disponibles?agenceId=&debut=&fin=&categorie=`
  - [x] `POST /api/v1/reservations/simulation`
  - [x] `POST /api/v1/reservations`
  - [x] `PATCH /api/v1/reservations/{id}/annulation`
  - [x] `POST /api/v1/reservations/{id}/contrat`
  - [x] `POST /api/v1/contrats/{id}/retour`
  - [x] `GET /api/v1/reservations?clientId=&statut=&du=&au=&page=0&size=10&sort=dateDebut,desc`
- [x] ✅ Swagger UI (SpringDoc) — `/swagger-ui.html`, 46 endpoints annotés `@Operation`, schéma Bearer

## Partie D — Sécurité

- [x] ✅ `POST /api/auth/register`, `POST /api/auth/login`, mots de passe en `BCryptPasswordEncoder`
- [x] ✅ JWT d'accès court (15 min) + jeton de rafraîchissement (7 j) — `POST /api/auth/refresh`
- [x] ✅ Filtre `OncePerRequestFilter` — `JwtAuthenticationFilter`
- [x] ✅ Matrice des droits :

| Ressource | ADMIN | GESTIONNAIRE_FLOTTE | AGENT | CLIENT |
|---|---|---|---|---|
| Utilisateurs, agences, catégories, tarifs | ✅ oui | ✅ non | ✅ non | ✅ non |
| Véhicules et maintenance | ✅ oui | ✅ oui | ✅ lecture | ✅ disponibles |
| Clients | ✅ oui | ✅ non | ✅ oui | ✅ son profil |
| Réservations | ✅ toutes | ✅ lecture | ✅ son agence | ✅ les siennes |
| Contrats (remise / retour) | ✅ lecture | ✅ lecture | ✅ création / modif. | ✅ lecture des siens |
| Paiements | ✅ oui | ✅ non | ✅ enregistrement | ✅ lecture des siens |
| Statistiques | ✅ oui | ✅ flotte seulement | ✅ non | ✅ non |

- [x] ✅ `@PreAuthorize` avec expressions personnalisées de propriété (bean `@sec` : `peutLireReservation`,
      `estAgentDeLaReservation`, `estLeClient`, `peutLireContrat`…) — un client ne voit jamais les réservations
      d'un autre, un agent n'agit que sur son agence (couvert par les tests d'intégration)
- [x] ✅ CORS configuré pour Angular, sessions désactivées (`STATELESS`)

## Parties E et F

- ➖ Absentes de l'énoncé fourni (il passe de la partie D à la partie G).

## Partie G — Frontend Angular 18 (standalone)

- [x] ⚠️ **1. Authentification** : pages connexion + inscription, `HttpInterceptor` (en-tête `Authorization`,
      rafraîchissement sur 401 puis rejeu de la requête) — `core/auth.interceptor.ts`
      *Note : jeton d'accès en mémoire, jeton de rafraîchissement en `sessionStorage` (pas de cookie HttpOnly,
      qui demanderait de modifier l'API).*
- [x] ✅ **2. Gardes** `CanActivate` (`authGuard`, `roleGuard`, `guestGuard`) + menus selon le rôle
- [x] ✅ **3. Recherche de véhicules** : formulaire (agence, dates, catégorie), filtres (carburant, places, boîte,
      budget), tri, prix total de la période
- [x] ✅ **4. Tunnel de réservation** : véhicule → options → récapitulatif recalculé en temps réel
      (`/simulation`) → paiement de l'acompte → confirmation
- [x] ⚠️ **5. Espace client** : réservations avec statut, annulation avec remboursement prévu, téléchargement
      du contrat
      *Note : le contrat est un document HTML imprimable (« Enregistrer en PDF » du navigateur), pas un PDF généré.*
- [x] ✅ **6. Back-office agent** : départs / retours du jour, écran de remise, écran de retour (km, carburant,
      calcul des frais)
- [x] ✅ **7. Planning Gantt** : réservations et maintenances par véhicule
- [x] ✅ **8. Statistiques** admin + gestionnaire, graphiques Chart.js
- [x] ✅ **9. Formulaires réactifs** avec validation (dont validation croisée des dates `periodeValide`), états de
      chargement, notifications d'erreur / succès

## En plus de l'énoncé

- Profil `h2` de démonstration (sans MySQL) et jeu de données réaliste (`DataInitializer`)
- Vraies photos des modèles (Wikimedia Commons, crédits affichés) avec silhouette de secours
- Design personnalisé, transitions de pages, recherche paginée des réservations côté back-office

## Vérification de bout en bout (17/12/2026)

Contrôle refait sur l'application lancée (profil H2, jeu de démo neuf), en plus des 36 tests (tous verts) :

- **API : 99 vérifications sur 99 réussies.**
  - 11 sur l'authentification et les jetons : login, refresh, jeton falsifié, CORS, API sans état.
  - 28 sur la matrice des droits, rôle par rôle : accès accordés **et** refusés.
  - 35 sur les règles R1 à R10, avec un cas limite par règle.
  - 7 sur les services en plus du CRUD : filtres, pagination, tri, historiques.
  - 18 sur la partie C : contraintes de validation, erreurs JSON, les 7 routes demandées, Swagger.
- **Écrans Angular contrôlés dans le navigateur.**
  - Connexion et menus des rôles client, agent et admin.
  - Recherche avec photos et prix, tunnel en 4 étapes avec prix recalculé.
  - Validation croisée des dates : le bouton reste bloqué et l'erreur s'affiche.
  - Espace client : boutons Annuler et Contrat.
  - Départs et retours de l'agent, planning.
  - Accès refusé à un agent sur les statistiques.
  - 9 graphiques de statistiques pour l'admin.
  - Recherche paginée des réservations.
  - Session conservée après un rechargement de page (rafraîchissement du jeton).

## Points à vérifier de votre côté

- [ ] Lancement sur **MySQL** : non testé ici (mot de passe MySQL inconnu) ; seul le profil H2 a été exécuté.
- [ ] **Port 8080** : sur ce poste, il est occupé par l'écouteur Oracle (`TNSLSNR`). Lancer le backend sur un autre
      port (`SERVER_PORT`) et le frontend avec `BACKEND_URL` (voir le README), ou arrêter le service Oracle.
- [ ] Écrans d'administration (CRUD agences, catégories, véhicules, utilisateurs) : disponibles via l'API et
      Swagger, **sans écran Angular** dédié — l'énoncé ne les liste pas dans la partie G.
