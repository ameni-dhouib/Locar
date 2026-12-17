package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.MaintenanceRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.dao.VehiculeRepository;
import tn.isims.location.dto.request.MaintenanceRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.entities.Maintenance;
import tn.isims.location.entities.Vehicule;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.MaintenanceMapper;
import tn.isims.location.service.interfaces.MaintenanceService;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements MaintenanceService {
    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ReservationRepository reservationRepository;
    private final MaintenanceMapper mapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Page<MaintenanceResponse> lister(Pageable pageable) {
        return maintenanceRepository.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public MaintenanceResponse creer(MaintenanceRequest req) {
        Vehicule v = vehiculeRepository.findById(req.vehiculeId()).filter(x -> !x.isSupprime())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", req.vehiculeId()));
        verifierPasDeReservation(v, req.dateDebut(), req.dateFin());
        Maintenance m = mapper.toEntity(req);
        m.setVehicule(v);
        maintenanceRepository.save(m);
        majStatutVehicule(v, m);
        return mapper.toResponse(m);
    }

    @Override
    public MaintenanceResponse modifier(Long id, MaintenanceRequest req) {
        Maintenance m = charger(id);
        verifierPasDeReservation(m.getVehicule(), req.dateDebut(), req.dateFin());
        mapper.update(m, req);
        majStatutVehicule(m.getVehicule(), m);
        return mapper.toResponse(m);
    }

    @Override
    public MaintenanceResponse terminer(Long id) {
        Maintenance m = charger(id);
        LocalDate today = LocalDate.now(clock);
        if (m.getDateFin() == null || m.getDateFin().isAfter(today)) m.setDateFin(today);
        if (m.getVehicule().getStatut() == StatutVehicule.MAINTENANCE) m.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
        return mapper.toResponse(m);
    }

    @Override
    public void supprimer(Long id) {
        Maintenance m = charger(id);
        if (m.getVehicule().getStatut() == StatutVehicule.MAINTENANCE) m.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
        maintenanceRepository.delete(m);
    }

    /** Une maintenance ne peut pas être planifiée sur une réservation active (cohérence avec R1). */
    private void verifierPasDeReservation(Vehicule v, LocalDate debut, LocalDate fin) {
        LocalDate f = fin == null ? debut.plusYears(10) : fin;
        long n = reservationRepository.countChevauchements(v.getId(), debut.atStartOfDay(),
                f.plusDays(1).atStartOfDay(), StatutReservation.ACTIFS, null);
        if (n > 0) {
            throw new BusinessException("MAINTENANCE_CONFLIT",
                    "Le véhicule a une réservation active sur cette période", HttpStatus.CONFLICT);
        }
    }

    private void majStatutVehicule(Vehicule v, Maintenance m) {
        LocalDate today = LocalDate.now(clock);
        boolean enCours = !m.getDateDebut().isAfter(today) && (m.getDateFin() == null || !m.getDateFin().isBefore(today));
        if (enCours && v.getStatut() == StatutVehicule.DISPONIBLE) v.setStatut(StatutVehicule.MAINTENANCE);
    }

    private Maintenance charger(Long id) {
        return maintenanceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
