package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.*;
import tn.isims.location.dao.spec.ReservationSpecifications;
import tn.isims.location.dto.request.CreateReservationRequest;
import tn.isims.location.dto.request.ReservationCriteria;
import tn.isims.location.dto.request.SimulationRequest;
import tn.isims.location.dto.response.*;
import tn.isims.location.entities.*;
import tn.isims.location.entities.enums.ModePaiement;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.entities.enums.TypePaiement;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.ReservationMapper;
import tn.isims.location.security.SecurityUtils;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.NotificationService;
import tn.isims.location.service.interfaces.OptionQuantite;
import tn.isims.location.service.interfaces.ReservationService;
import tn.isims.location.service.interfaces.TarificationService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements ReservationService {
    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final AgenceRepository agenceRepository;
    private final PaiementRepository paiementRepository;
    private final TarificationService tarificationService;
    private final ReglesReservation regles;
    private final CycleVieReservation cycleVie;
    private final OptionResolver optionResolver;
    private final ReservationMapper mapper;
    private final NotificationService notificationService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public SimulationResponse simuler(SimulationRequest req) {
        Vehicule v = vehiculeActif(req.vehiculeId());
        regles.verifierPeriode(req.dateDebut(), req.dateFin());
        return tarificationService.calculer(v.getCategorie(), req.dateDebut(), req.dateFin(),
                optionResolver.resoudre(req.options()));
    }

    @Override
    public ReservationResponse creer(CreateReservationRequest req) {
        UserPrincipal user = SecurityUtils.currentUser().orElseThrow(() -> new AccessDeniedException("Non authentifié"));
        Vehicule vehicule = vehiculeActif(req.vehiculeId());

        // un CLIENT réserve toujours pour lui-même ; un AGENT uniquement pour un véhicule de son agence
        Long clientId = user.hasRole("CLIENT") && !user.hasRole("ADMIN") ? user.getClientId() : req.clientId();
        if (clientId == null) throw new BusinessException("CLIENT_REQUIS", "Le client de la réservation est obligatoire");
        if (user.hasRole("AGENT") && !user.hasRole("ADMIN")
                && !Objects.equals(vehicule.getAgence().getId(), user.getAgenceId())) {
            throw new AccessDeniedException("Un agent ne peut réserver que les véhicules de son agence");
        }
        Client client = clientRepository.findByIdAndSupprimeFalse(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));

        regles.verifierPeriode(req.dateDebut(), req.dateFin());                              // R3
        regles.verifierConducteur(client, vehicule.getCategorie(), req.dateDebut());          // R2
        regles.verifierDisponibilite(vehicule.getId(), req.dateDebut(), req.dateFin(), null); // R1

        Agence agenceRetour = req.agenceRetourId() == null ? vehicule.getAgence()
                : agenceRepository.findById(req.agenceRetourId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", req.agenceRetourId()));

        List<OptionQuantite> options = optionResolver.resoudre(req.options());
        SimulationResponse prix = tarificationService.calculer(vehicule.getCategorie(), req.dateDebut(),
                req.dateFin(), options);                                                       // R4

        Reservation r = Reservation.builder()
                .dateDebut(req.dateDebut()).dateFin(req.dateFin())
                .agenceDepart(vehicule.getAgence()).agenceRetour(agenceRetour)
                .client(client).vehicule(vehicule)
                .statut(StatutReservation.EN_ATTENTE)
                .montantEstime(prix.total())
                .dateCreation(LocalDateTime.now(clock))
                .build();
        options.forEach(o -> r.addLigneOption(LigneOption.builder()
                .option(o.option()).quantite(o.quantite()).prixUnitaire(o.option().getPrixParJour()).build()));
        reservationRepository.save(r);
        notificationService.confirmationReservation(r);
        log.info("Réservation {} créée pour le client {} ({} €)", r.getId(), client.getId(), r.getMontantEstime());
        return mapper.toResponse(r);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponse> rechercher(ReservationCriteria criteria, Pageable pageable) {
        ReservationCriteria c = criteria == null ? new ReservationCriteria(null, null, null, null, null, null) : criteria;
        UserPrincipal user = SecurityUtils.currentUser().orElseThrow();
        if (!user.hasRole("ADMIN") && !user.hasRole("GESTIONNAIRE_FLOTTE")) {
            if (user.hasRole("AGENT")) c = c.withAgenceId(user.getAgenceId());      // toutes celles de son agence
            else c = c.withClientId(user.getClientId() == null ? -1L : user.getClientId()); // les siennes
        }
        return reservationRepository.findAll(ReservationSpecifications.avecCriteres(c), pageable)
                .map(mapper::toResponse);
    }

    @Override
    public ReservationResponse payerAcompte(Long id, ModePaiement mode) {
        Reservation r = charger(id);
        if (r.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BusinessException("ACOMPTE_IMPOSSIBLE",
                    "L'acompte ne peut être payé que pour une réservation EN_ATTENTE (statut : " + r.getStatut() + ")");
        }
        BigDecimal reste = cycleVie.acompteRequis(r).subtract(cycleVie.acomptePaye(r));
        if (reste.signum() > 0) {
            Paiement p = paiementRepository.save(Paiement.builder().reservation(r).montant(reste)
                    .type(TypePaiement.ACOMPTE).mode(mode).datePaiement(LocalDateTime.now(clock)).build());
            r.getPaiements().add(p);
        }
        cycleVie.confirmerSiAcompteSuffisant(r); // R5 : EN_ATTENTE -> CONFIRMEE
        return mapper.toResponse(r);
    }

    @Override
    @Transactional(readOnly = true)
    public AnnulationResponse previsualiserAnnulation(Long id) {
        Reservation r = charger(id);
        if (!r.getStatut().peutPasserA(StatutReservation.ANNULEE)) {
            throw new BusinessException("ANNULATION_IMPOSSIBLE",
                    "Une réservation au statut " + r.getStatut() + " ne peut plus être annulée");
        }
        return calculerAnnulation(r);
    }

    /** R6 : > 72 h : remboursement total de l'acompte ; 24-72 h : 50 % retenu ; < 24 h : aucun remboursement. */
    @Override
    public AnnulationResponse annuler(Long id) {
        Reservation r = charger(id);
        cycleVie.transition(r, StatutReservation.ANNULEE); // lève une exception si EN_COURS / TERMINEE / ANNULEE
        AnnulationResponse res = calculerAnnulation(r);
        if (res.montantRembourse().signum() > 0) {
            ModePaiement mode = r.getPaiements().stream().filter(p -> p.getType() == TypePaiement.ACOMPTE)
                    .map(Paiement::getMode).findFirst().orElse(ModePaiement.CARTE);
            Paiement remb = paiementRepository.save(Paiement.builder().reservation(r).montant(res.montantRembourse())
                    .type(TypePaiement.REMBOURSEMENT).mode(mode).datePaiement(LocalDateTime.now(clock)).build());
            r.getPaiements().add(remb);
        }
        return res;
    }

    AnnulationResponse calculerAnnulation(Reservation r) {
        long heures = Duration.between(LocalDateTime.now(clock), r.getDateDebut()).toHours();
        BigDecimal acompte = cycleVie.acomptePaye(r);
        int pourcentage;
        String regle;
        if (heures > 72) {
            pourcentage = 100;
            regle = "Annulation plus de 72 h avant le début : remboursement total de l'acompte";
        } else if (heures >= 24) {
            pourcentage = 50;
            regle = "Annulation entre 72 h et 24 h avant le début : 50 % de l'acompte retenu";
        } else {
            pourcentage = 0;
            regle = "Annulation moins de 24 h avant le début : aucun remboursement";
        }
        BigDecimal rembourse = acompte.multiply(BigDecimal.valueOf(pourcentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return new AnnulationResponse(r.getId(), r.getStatut(), Math.max(heures, 0), acompte, pourcentage,
                rembourse, acompte.subtract(rembourse), regle);
    }

    @Override
    @Transactional(readOnly = true)
    public TableauBordAgentResponse tableauDeBord(LocalDate date, Long agenceId) {
        LocalDate jour = date == null ? LocalDate.now(clock) : date;
        UserPrincipal user = SecurityUtils.currentUser().orElseThrow();
        Long agence = user.hasRole("ADMIN") ? agenceId : user.getAgenceId();
        LocalDateTime debut = jour.atStartOfDay();
        LocalDateTime fin = jour.plusDays(1).atStartOfDay();
        List<Reservation> departs = reservationRepository.findDeparts(debut, fin,
                EnumSet.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS, StatutReservation.EN_ATTENTE), agence);
        List<Reservation> retours = reservationRepository.findRetours(fin, agence);
        return new TableauBordAgentResponse(jour, agence, mapper.toResponses(departs), mapper.toResponses(retours));
    }

    private Reservation charger(Long id) {
        return reservationRepository.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }

    private Vehicule vehiculeActif(Long id) {
        Vehicule v = vehiculeRepository.findDetailById(id)
                .filter(x -> !x.isSupprime())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", id));
        if (v.getStatut() == StatutVehicule.HORS_SERVICE) {
            throw new BusinessException("VEHICULE_HORS_SERVICE", "Le véhicule est hors service");
        }
        return v;
    }
}
