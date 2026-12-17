package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dao.*;
import tn.isims.location.dto.request.ContratUpdateRequest;
import tn.isims.location.dto.request.RemiseVehiculeRequest;
import tn.isims.location.dto.request.RetourVehiculeRequest;
import tn.isims.location.dto.response.ContratResponse;
import tn.isims.location.entities.*;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.entities.enums.TypeMaintenance;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.ContratMapper;
import tn.isims.location.security.SecurityUtils;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.ContratService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements ContratService {
    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;
    private final AgenceRepository agenceRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final CycleVieReservation cycleVie;
    private final ContratMapper mapper;
    private final MetierProperties metier;
    private final Clock clock;

    @Override
    public ContratResponse remettreVehicule(Long reservationId, RemiseVehiculeRequest req) {
        Reservation r = reservationRepository.findDetailById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", reservationId));
        if (contratRepository.existsByReservationId(reservationId)) {
            throw new BusinessException("CONTRAT_EXISTANT", "Un contrat existe déjà pour cette réservation");
        }
        Vehicule v = r.getVehicule();
        if (v.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new BusinessException("VEHICULE_NON_DISPONIBLE",
                    "Le véhicule n'est pas disponible pour la remise (statut : " + v.getStatut() + ")");
        }
        cycleVie.transition(r, StatutReservation.EN_COURS); // R5 : CONFIRMEE -> EN_COURS
        v.setStatut(StatutVehicule.LOUE);
        Contrat c = Contrat.builder()
                .reservation(r)
                .dateRemise(LocalDateTime.now(clock))
                .kmDepart(v.getKilometrage())
                .niveauCarburantDepart(req.niveauCarburantDepart())
                .observations(req.observations())
                .build();
        r.setContrat(c);
        return mapper.toResponse(contratRepository.save(c));
    }

    @Override
    public ContratResponse retournerVehicule(Long contratId, RetourVehiculeRequest req) {
        Contrat c = charger(contratId);
        Reservation r = c.getReservation();
        Vehicule v = r.getVehicule();
        LocalDateTime dateRetour = req.dateRetourEffective() == null ? LocalDateTime.now(clock) : req.dateRetourEffective();
        if (dateRetour.isBefore(c.getDateRemise())) {
            throw new BusinessException("R7_DATE_RETOUR", "La date de retour ne peut pas précéder la date de remise");
        }
        // R7 : le kilométrage de retour doit être supérieur ou égal à celui de départ
        if (req.kmRetour() < c.getKmDepart()) {
            throw new BusinessException("R7_KILOMETRAGE", "Le kilométrage de retour (" + req.kmRetour()
                    + ") doit être supérieur ou égal au kilométrage de départ (" + c.getKmDepart() + ")");
        }
        cycleVie.transition(r, StatutReservation.TERMINEE); // R5 : EN_COURS -> TERMINEE

        BigDecimal prixJournalier = v.getCategorie().getPrixJournalier();
        long nbJours = DureeUtils.nbJours(r.getDateDebut(), r.getDateFin());

        // R7 : pénalité de 1,5 × tarif journalier par jour de retard entamé
        long joursRetard = DureeUtils.joursEntames(r.getDateFin(), dateRetour);
        BigDecimal penalite = prixJournalier.multiply(metier.coefPenaliteRetard())
                .multiply(BigDecimal.valueOf(joursRetard)).setScale(2, RoundingMode.HALF_UP);

        // R7 : km au-delà de 200 km/jour inclus facturés 0,20 €/km
        long kmParcourus = req.kmRetour() - c.getKmDepart();
        long kmInclus = nbJours * metier.kmInclusParJour();
        long kmSupp = Math.max(0, kmParcourus - kmInclus);
        BigDecimal fraisKm = metier.prixKmSupplementaire().multiply(BigDecimal.valueOf(kmSupp))
                .setScale(2, RoundingMode.HALF_UP);

        // R9 : retour dans une autre agence -> transfert du véhicule + frais
        Agence agenceRetour = req.agenceRetourId() == null ? r.getAgenceRetour()
                : agenceRepository.findById(req.agenceRetourId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", req.agenceRetourId()));
        BigDecimal fraisTransfert = BigDecimal.ZERO;
        if (!Objects.equals(agenceRetour.getId(), r.getAgenceDepart().getId())) {
            fraisTransfert = metier.fraisTransfert();
            v.setAgence(agenceRetour);
        }
        r.setAgenceRetour(agenceRetour);

        c.setDateRetourEffective(dateRetour);
        c.setKmRetour(req.kmRetour());
        c.setNiveauCarburantRetour(req.niveauCarburantRetour());
        if (req.observations() != null && !req.observations().isBlank()) {
            c.setObservations((c.getObservations() == null ? "" : c.getObservations() + "\n") + req.observations());
        }
        c.setPenaliteRetard(penalite);
        c.setFraisKmSupplementaires(fraisKm);
        c.setFraisTransfert(fraisTransfert);
        c.setMontantFinal(r.getMontantEstime().add(penalite).add(fraisKm).add(fraisTransfert));

        // R8 : véhicule DISPONIBLE, kilométrage mis à jour, MAINTENANCE si seuil de révision atteint
        int kmAvant = v.getKilometrage();
        v.setKilometrage(req.kmRetour());
        v.setStatut(StatutVehicule.DISPONIBLE);
        if (seuilRevisionAtteint(kmAvant, req.kmRetour())) {
            v.setStatut(StatutVehicule.MAINTENANCE);
            maintenanceRepository.save(Maintenance.builder().vehicule(v).type(TypeMaintenance.REVISION)
                    .dateDebut(LocalDate.now(clock))
                    .description("Révision automatique : seuil de " + metier.seuilRevisionKm()
                            + " km atteint (" + req.kmRetour() + " km)").build());
            log.info("Véhicule {} passé en MAINTENANCE (révision à {} km)", v.getImmatriculation(), req.kmRetour());
        }
        return mapper.toResponse(c);
    }

    /** Vrai si le kilométrage franchit un multiple du seuil (15 000, 30 000, ...). */
    boolean seuilRevisionAtteint(int kmAvant, int kmApres) {
        int seuil = metier.seuilRevisionKm();
        return kmApres / seuil > kmAvant / seuil;
    }

    @Override
    public ContratResponse modifier(Long contratId, ContratUpdateRequest req) {
        Contrat c = charger(contratId);
        if (c.getDateRetourEffective() != null) {
            throw new BusinessException("CONTRAT_CLOTURE", "Un contrat clôturé ne peut plus être modifié");
        }
        if (req.niveauCarburantDepart() != null) c.setNiveauCarburantDepart(req.niveauCarburantDepart());
        if (req.observations() != null) c.setObservations(req.observations());
        return mapper.toResponse(c);
    }

    @Override
    @Transactional(readOnly = true)
    public ContratResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContratResponse> rechercher(Pageable pageable) {
        UserPrincipal u = SecurityUtils.currentUser().orElseThrow();
        Long agence = null;
        Long client = null;
        if (!u.hasRole("ADMIN") && !u.hasRole("GESTIONNAIRE_FLOTTE")) {
            if (u.hasRole("AGENT")) agence = u.getAgenceId();
            else client = u.getClientId() == null ? -1L : u.getClientId();
        }
        return contratRepository.rechercher(agence, client, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public String document(Long id) {
        Contrat c = charger(id);
        Reservation r = c.getReservation();
        Client cl = r.getClient();
        Vehicule v = r.getVehicule();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\"><title>Contrat n° ").append(c.getId())
                .append("</title><style>body{font-family:Arial,sans-serif;max-width:800px;margin:auto;padding:24px}")
                .append("table{width:100%;border-collapse:collapse}td,th{border:1px solid #999;padding:6px;text-align:left}")
                .append("h1{font-size:22px}</style></head><body>")
                .append("<h1>Contrat de location n° ").append(c.getId()).append("</h1>")
                .append("<p>Réservation n° ").append(r.getId()).append("</p>")
                .append("<h2>Locataire</h2><p>").append(esc(cl.getPrenom() + " " + cl.getNom()))
                .append("<br>Permis n° ").append(esc(cl.getNumeroPermis())).append(" délivré le ").append(cl.getDatePermis())
                .append("<br>").append(esc(cl.getEmail())).append("</p>")
                .append("<h2>Véhicule</h2><p>").append(esc(v.getMarque() + " " + v.getModele()))
                .append(" — ").append(esc(v.getImmatriculation())).append(" (").append(esc(v.getCategorie().getLibelle()))
                .append(")</p><h2>Location</h2><table>")
                .append(row("Période prévue", r.getDateDebut().format(f) + " → " + r.getDateFin().format(f)))
                .append(row("Agence de départ", r.getAgenceDepart().getNom()))
                .append(row("Agence de retour", r.getAgenceRetour().getNom()))
                .append(row("Remise", c.getDateRemise().format(f) + " — " + c.getKmDepart() + " km — carburant "
                        + c.getNiveauCarburantDepart() + " %"));
        if (c.getDateRetourEffective() != null) {
            sb.append(row("Retour", c.getDateRetourEffective().format(f) + " — " + c.getKmRetour() + " km — carburant "
                    + c.getNiveauCarburantRetour() + " %"));
        }
        sb.append(row("Montant de la location", r.getMontantEstime() + " €"))
                .append(row("Caution", v.getCategorie().getCaution() + " €"));
        if (c.getMontantFinal() != null) {
            sb.append(row("Pénalité de retard", c.getPenaliteRetard() + " €"))
                    .append(row("Kilomètres supplémentaires", c.getFraisKmSupplementaires() + " €"))
                    .append(row("Frais de transfert", c.getFraisTransfert() + " €"))
                    .append(row("Montant final", c.getMontantFinal() + " €"));
        }
        sb.append("</table>");
        if (c.getObservations() != null) sb.append("<h2>Observations</h2><p>").append(esc(c.getObservations())).append("</p>");
        sb.append("<p style=\"margin-top:48px\">Signature du locataire : ____________ &nbsp;&nbsp; ")
                .append("Signature de l'agent : ____________</p></body></html>");
        return sb.toString();
    }

    private static String row(String k, String v) {
        return "<tr><th>" + esc(k) + "</th><td>" + esc(v) + "</td></tr>";
    }

    private static String esc(String s) {
        return s == null ? "" : HtmlUtils.htmlEscape(s, "UTF-8");
    }

    private Contrat charger(Long id) {
        return contratRepository.findDetailById(id).orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
