package tn.isims.location.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.*;
import tn.isims.location.entities.*;
import tn.isims.location.entities.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Jeu de données de démonstration, inséré uniquement si la base est vide.
 * Comptes : admin / Admin@123, gestionnaire / Gestion@123, agent.sfax / Agent@123,
 * agent.tunis / Agent@123, client / Client@123.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AgenceRepository agenceRepository;
    private final AgentRepository agentRepository;
    private final CategorieRepository categorieRepository;
    private final OptionRepository optionRepository;
    private final TarifSaisonnierRepository tarifRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(String... args) {
        Map<RoleName, Role> roles = new EnumMap<>(RoleName.class);
        for (RoleName n : RoleName.values()) {
            roles.put(n, roleRepository.findByNom(n).orElseGet(() -> roleRepository.save(Role.builder().nom(n).build())));
        }
        if (utilisateurRepository.count() > 0) return;
        log.info("Initialisation du jeu de données de démonstration...");

        Agence sfax = agenceRepository.save(Agence.builder().nom("Sfax Centre").ville("Sfax")
                .adresse("Avenue Habib Bourguiba").telephone("+216 74 000 001").build());
        Agence tunis = agenceRepository.save(Agence.builder().nom("Tunis Aéroport").ville("Tunis")
                .adresse("Aéroport Tunis-Carthage").telephone("+216 71 000 002").build());
        Agence sousse = agenceRepository.save(Agence.builder().nom("Sousse Port").ville("Sousse")
                .adresse("Boulevard du 14 Janvier").telephone("+216 73 000 003").build());

        Categorie citadine = cat("CITADINE", "35", "500");
        Categorie berline = cat("BERLINE", "55", "800");
        Categorie suv = cat("SUV", "80", "1200");
        Categorie utilitaire = cat("UTILITAIRE", "70", "1000");

        optionRepository.saveAll(List.of(
                Option.builder().libelle("GPS").prixParJour(new BigDecimal("5")).build(),
                Option.builder().libelle("Siège bébé").prixParJour(new BigDecimal("4")).build(),
                Option.builder().libelle("Conducteur additionnel").prixParJour(new BigDecimal("8")).build(),
                Option.builder().libelle("Wi-Fi embarqué").prixParJour(new BigDecimal("3")).build()));

        int annee = LocalDate.now().getYear();
        for (int a = annee; a <= annee + 1; a++) {
            tarifRepository.save(TarifSaisonnier.builder().libelle("Haute saison " + a)
                    .dateDebut(LocalDate.of(a, 7, 1)).dateFin(LocalDate.of(a, 8, 31))
                    .coefficient(new BigDecimal("1.30")).categories(Set.of(citadine, berline, suv, utilitaire)).build());
            tarifRepository.save(TarifSaisonnier.builder().libelle("Basse saison " + a)
                    .dateDebut(LocalDate.of(a, 1, 7)).dateFin(LocalDate.of(a, 2, 28))
                    .coefficient(new BigDecimal("0.85")).categories(Set.of(citadine, berline)).build());
            tarifRepository.save(TarifSaisonnier.builder().libelle("Fêtes de fin d'année " + a)
                    .dateDebut(LocalDate.of(a, 12, 20)).dateFin(LocalDate.of(a, 12, 31))
                    .coefficient(new BigDecimal("1.20")).categories(Set.of(suv, berline)).build());
        }

        List<Vehicule> vs = vehiculeRepository.saveAll(List.of(
                veh("120 TU 4521", "Renault", "Clio 5", 2023, 18500, Carburant.ESSENCE, BoiteVitesse.MANUELLE, 5, sfax, citadine),
                veh("121 TU 1187", "Peugeot", "208", 2022, 29800, Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, sfax, citadine),
                veh("130 TU 7745", "Volkswagen", "Passat", 2023, 41000, Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, sfax, berline),
                veh("135 TU 9012", "Hyundai", "Tucson", 2024, 14700, Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, sfax, suv),
                veh("140 TU 3300", "Renault", "Master", 2021, 88000, Carburant.DIESEL, BoiteVitesse.MANUELLE, 3, sfax, utilitaire),
                veh("122 TU 5566", "Kia", "Picanto", 2024, 6200, Carburant.ESSENCE, BoiteVitesse.AUTOMATIQUE, 4, tunis, citadine),
                veh("131 TU 8080", "Toyota", "Corolla", 2023, 33000, Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, tunis, berline),
                veh("136 TU 4242", "Kia", "Sportage", 2023, 27500, Carburant.DIESEL, BoiteVitesse.AUTOMATIQUE, 5, tunis, suv),
                veh("137 TU 6161", "Dacia", "Duster", 2022, 52000, Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, tunis, suv),
                veh("123 TU 7777", "Fiat", "500", 2022, 21000, Carburant.ESSENCE, BoiteVitesse.MANUELLE, 4, sousse, citadine),
                veh("132 TU 2020", "Skoda", "Octavia", 2024, 9000, Carburant.ESSENCE, BoiteVitesse.AUTOMATIQUE, 5, sousse, berline),
                veh("141 TU 5050", "Peugeot", "Partner", 2023, 36000, Carburant.DIESEL, BoiteVitesse.MANUELLE, 3, sousse, utilitaire)));

        user("admin", "Admin@123", "admin@location.tn", roles.get(RoleName.ADMIN));
        user("gestionnaire", "Gestion@123", "flotte@location.tn", roles.get(RoleName.GESTIONNAIRE_FLOTTE));
        Utilisateur ag1 = user("agent.sfax", "Agent@123", "agent.sfax@location.tn", roles.get(RoleName.AGENT));
        agentRepository.save(Agent.builder().nom("Trabelsi").prenom("Sami").telephone("+216 98 000 001").utilisateur(ag1).agence(sfax).build());
        Utilisateur ag2 = user("agent.tunis", "Agent@123", "agent.tunis@location.tn", roles.get(RoleName.AGENT));
        agentRepository.save(Agent.builder().nom("Ben Salah").prenom("Leila").telephone("+216 98 000 002").utilisateur(ag2).agence(tunis).build());

        Utilisateur uc = user("client", "Client@123", "client@exemple.tn", roles.get(RoleName.CLIENT));
        Client client = clientRepository.save(Client.builder().nom("Ben Ali").prenom("Yasmine").email("client@exemple.tn")
                .telephone("+216 22 000 000").dateNaissance(LocalDate.of(1995, 4, 12)).numeroPermis("TN-2015-004512")
                .datePermis(LocalDate.of(2015, 6, 1)).utilisateur(uc).build());
        Client client2 = clientRepository.save(Client.builder().nom("Gharbi").prenom("Omar").email("omar.gharbi@exemple.tn")
                .telephone("+216 23 111 111").dateNaissance(LocalDate.of(1988, 9, 3)).numeroPermis("TN-2008-118800")
                .datePermis(LocalDate.of(2008, 2, 15)).build());

        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        LocalDate today = LocalDate.now();

        // 1) location terminée le mois dernier (historique)
        Reservation r1 = resa(client, vs.get(0), sfax, sfax, today.minusDays(30).atTime(9, 0), today.minusDays(26).atTime(9, 0),
                StatutReservation.TERMINEE, "140.00");
        pay(r1, "42.00", TypePaiement.ACOMPTE, ModePaiement.CARTE, r1.getDateCreation());
        pay(r1, "98.00", TypePaiement.SOLDE, ModePaiement.CARTE, r1.getDateFin());
        contratRepository.save(Contrat.builder().reservation(r1).dateRemise(r1.getDateDebut()).dateRetourEffective(r1.getDateFin())
                .kmDepart(17900).kmRetour(18500).niveauCarburantDepart(100).niveauCarburantRetour(90)
                .penaliteRetard(BigDecimal.ZERO).fraisKmSupplementaires(BigDecimal.ZERO).fraisTransfert(BigDecimal.ZERO)
                .montantFinal(new BigDecimal("140.00")).build());

        // 2) location en cours, retour prévu aujourd'hui à Sfax (tableau de bord agent)
        Reservation r2 = resa(client2, vs.get(3), sfax, sfax, today.minusDays(3).atTime(10, 0), today.atTime(18, 0),
                StatutReservation.EN_COURS, "296.00");
        pay(r2, "88.80", TypePaiement.ACOMPTE, ModePaiement.ESPECES, r2.getDateCreation());
        contratRepository.save(Contrat.builder().reservation(r2).dateRemise(r2.getDateDebut()).kmDepart(14100)
                .niveauCarburantDepart(100).build());
        vs.get(3).setStatut(StatutVehicule.LOUE);

        // 3) réservation confirmée, départ aujourd'hui à Sfax
        Reservation r3 = resa(client, vs.get(2), sfax, tunis, today.atTime(LocalTime.of(17, 0)), today.plusDays(5).atTime(17, 0),
                StatutReservation.CONFIRMEE, "275.00");
        pay(r3, "82.50", TypePaiement.ACOMPTE, ModePaiement.CARTE, now.minusDays(2));

        // 4) réservation confirmée dans 10 jours (client) — annulable avec remboursement total
        Reservation r4 = resa(client, vs.get(7), tunis, tunis, today.plusDays(10).atTime(9, 0), today.plusDays(17).atTime(9, 0),
                StatutReservation.CONFIRMEE, "504.00");
        pay(r4, "151.20", TypePaiement.ACOMPTE, ModePaiement.CARTE, now.minusDays(1));

        // 5) réservation en attente d'acompte
        resa(client2, vs.get(6), tunis, tunis, today.plusDays(4).atTime(10, 0), today.plusDays(6).atTime(10, 0),
                StatutReservation.EN_ATTENTE, "110.00");

        // maintenance passée + maintenance en cours
        maintenanceRepository.save(Maintenance.builder().vehicule(vs.get(1)).type(TypeMaintenance.REVISION)
                .dateDebut(today.minusDays(20)).dateFin(today.minusDays(19)).cout(new BigDecimal("180.00"))
                .description("Révision des 30 000 km").build());
        maintenanceRepository.save(Maintenance.builder().vehicule(vs.get(8)).type(TypeMaintenance.REPARATION)
                .dateDebut(today.minusDays(1)).dateFin(today.plusDays(2)).cout(new BigDecimal("420.00"))
                .description("Remplacement des plaquettes et disques").build());
        vs.get(8).setStatut(StatutVehicule.MAINTENANCE);
        log.info("Jeu de données inséré : 3 agences, 12 véhicules, 6 utilisateurs, 5 réservations.");
    }

    private Categorie cat(String libelle, String prix, String caution) {
        return categorieRepository.save(Categorie.builder().libelle(libelle)
                .prixJournalier(new BigDecimal(prix)).caution(new BigDecimal(caution)).build());
    }

    private Vehicule veh(String immat, String marque, String modele, int annee, int km, Carburant c, BoiteVitesse b,
                         int places, Agence agence, Categorie cat) {
        Vehicule v = Vehicule.builder().immatriculation(immat).marque(marque).modele(modele).annee(annee).kilometrage(km)
                .carburant(c).boiteVitesse(b).nbPlaces(places).agence(agence).categorie(cat)
                .statut(StatutVehicule.DISPONIBLE).build();
        PhotosDemo.pour(marque, modele).ifPresent(p -> {
            v.setPhotoUrl(p.url());
            v.setPhotoCredit(p.credit());
        });
        return v;
    }

    private Utilisateur user(String username, String password, String email, Role role) {
        return utilisateurRepository.save(Utilisateur.builder().username(username).password(encoder.encode(password))
                .email(email).actif(true).roles(Set.of(role)).build());
    }

    private Reservation resa(Client c, Vehicule v, Agence dep, Agence ret, LocalDateTime debut, LocalDateTime fin,
                             StatutReservation statut, String montant) {
        return reservationRepository.save(Reservation.builder().client(c).vehicule(v).agenceDepart(dep).agenceRetour(ret)
                .dateDebut(debut).dateFin(fin).statut(statut).montantEstime(new BigDecimal(montant))
                .dateCreation(debut.minusDays(7)).build());
    }

    private void pay(Reservation r, String montant, TypePaiement type, ModePaiement mode, LocalDateTime date) {
        paiementRepository.save(Paiement.builder().reservation(r).montant(new BigDecimal(montant)).type(type).mode(mode)
                .datePaiement(date).build());
    }
}
