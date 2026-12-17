package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.MaintenanceRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.dao.VehiculeRepository;
import tn.isims.location.dto.response.PlanningEvenementResponse;
import tn.isims.location.dto.response.PlanningVehiculeResponse;
import tn.isims.location.entities.Maintenance;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.Vehicule;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.security.SecurityUtils;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.PlanningService;

import java.time.LocalDate;
import java.util.*;

/** Planning (Gantt) : 3 requêtes au total (véhicules, réservations, maintenances), aucune requête N+1. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanningServiceImpl implements PlanningService {
    private final VehiculeRepository vehiculeRepository;
    private final ReservationRepository reservationRepository;
    private final MaintenanceRepository maintenanceRepository;

    @Override
    public List<PlanningVehiculeResponse> planning(LocalDate du, LocalDate au, Long agenceId) {
        if (du == null || au == null || au.isBefore(du)) {
            throw new BusinessException("PERIODE_INVALIDE", "Période de planning invalide");
        }
        if (du.plusDays(92).isBefore(au)) {
            throw new BusinessException("PERIODE_TROP_LONGUE", "Le planning est limité à 3 mois");
        }
        UserPrincipal u = SecurityUtils.currentUser().orElseThrow();
        Long agence = u.hasRole("AGENT") && !u.hasRole("ADMIN") ? u.getAgenceId() : agenceId;

        Map<Long, List<PlanningEvenementResponse>> evts = new HashMap<>();
        for (Reservation r : reservationRepository.findPourPlanning(du.atStartOfDay(), au.plusDays(1).atStartOfDay(), agence)) {
            evts.computeIfAbsent(r.getVehicule().getId(), k -> new ArrayList<>()).add(new PlanningEvenementResponse(
                    "RESERVATION", r.getId(), r.getDateDebut(), r.getDateFin(), r.getStatut().name(),
                    r.getClient().getPrenom() + " " + r.getClient().getNom()));
        }
        for (Maintenance m : maintenanceRepository.findPourPlanning(du, au, agence)) {
            LocalDate fin = m.getDateFin() == null ? au : m.getDateFin();
            evts.computeIfAbsent(m.getVehicule().getId(), k -> new ArrayList<>()).add(new PlanningEvenementResponse(
                    "MAINTENANCE", m.getId(), m.getDateDebut().atStartOfDay(), fin.plusDays(1).atStartOfDay(),
                    m.getDateFin() == null ? "EN_COURS" : "PLANIFIEE", m.getType().name()));
        }
        List<PlanningVehiculeResponse> res = new ArrayList<>();
        for (Vehicule v : vehiculeRepository.findPourPlanning(agence)) {
            List<PlanningEvenementResponse> liste = evts.getOrDefault(v.getId(), new ArrayList<>());
            liste.sort(Comparator.comparing(PlanningEvenementResponse::debut));
            res.add(new PlanningVehiculeResponse(v.getId(), v.getImmatriculation(), v.getMarque() + " " + v.getModele(),
                    v.getCategorie().getLibelle(), v.getAgence().getNom(), v.getStatut().name(), liste));
        }
        return res;
    }
}
