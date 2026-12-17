package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.*;
import tn.isims.location.dao.spec.VehiculeSpecifications;
import tn.isims.location.dto.request.VehiculeCriteria;
import tn.isims.location.dto.request.VehiculeRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.dto.response.VehiculeDisponibleResponse;
import tn.isims.location.dto.response.VehiculeResponse;
import tn.isims.location.entities.Vehicule;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.MaintenanceMapper;
import tn.isims.location.mapper.VehiculeMapper;
import tn.isims.location.service.interfaces.TarificationService;
import tn.isims.location.service.interfaces.VehiculeService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements VehiculeService {
    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final CategorieRepository categorieRepository;
    private final ReservationRepository reservationRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final TarificationService tarificationService;
    private final VehiculeMapper mapper;
    private final MaintenanceMapper maintenanceMapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeResponse> rechercher(VehiculeCriteria criteria, Pageable pageable) {
        return vehiculeRepository.findAll(VehiculeSpecifications.avecCriteres(criteria), pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public VehiculeResponse creer(VehiculeRequest req) {
        String immat = req.immatriculation().trim().toUpperCase();
        if (vehiculeRepository.existsByImmatriculation(immat)) {
            throw new BusinessException("IMMATRICULATION_EXISTANTE", "Immatriculation déjà utilisée : " + immat);
        }
        Vehicule v = mapper.toEntity(req);
        v.setStatut(req.statut() == null ? StatutVehicule.DISPONIBLE : req.statut());
        v.setAgence(agenceRepository.findById(req.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", req.agenceId())));
        v.setCategorie(categorieRepository.findById(req.categorieId())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", req.categorieId())));
        return mapper.toResponse(vehiculeRepository.save(v));
    }

    @Override
    public VehiculeResponse modifier(Long id, VehiculeRequest req) {
        Vehicule v = charger(id);
        String immat = req.immatriculation().trim().toUpperCase();
        if (vehiculeRepository.existsByImmatriculationAndIdNot(immat, id)) {
            throw new BusinessException("IMMATRICULATION_EXISTANTE", "Immatriculation déjà utilisée : " + immat);
        }
        if (req.kilometrage() < v.getKilometrage()) {
            throw new BusinessException("KILOMETRAGE_INVALIDE", "Le kilométrage ne peut pas diminuer");
        }
        mapper.update(v, req);
        if (req.statut() != null && req.statut() != v.getStatut()) changerStatut(v, req.statut());
        if (!v.getAgence().getId().equals(req.agenceId())) {
            v.setAgence(agenceRepository.findById(req.agenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", req.agenceId())));
        }
        if (!v.getCategorie().getId().equals(req.categorieId())) {
            v.setCategorie(categorieRepository.findById(req.categorieId())
                    .orElseThrow(() -> new ResourceNotFoundException("Catégorie", req.categorieId())));
        }
        return mapper.toResponse(v);
    }

    @Override
    public VehiculeResponse changerStatut(Long id, StatutVehicule statut) {
        Vehicule v = charger(id);
        changerStatut(v, statut);
        return mapper.toResponse(v);
    }

    private void changerStatut(Vehicule v, StatutVehicule statut) {
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("VEHICULE_LOUE", "Le véhicule est en location : utilisez le retour du contrat");
        }
        if (statut == StatutVehicule.LOUE) {
            throw new BusinessException("STATUT_INTERDIT", "Le statut LOUE est attribué uniquement à la remise du véhicule");
        }
        v.setStatut(statut);
    }

    /** R10 : les véhicules ayant un historique ne sont jamais supprimés physiquement. */
    @Override
    public void supprimer(Long id) {
        Vehicule v = charger(id);
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("VEHICULE_LOUE", "Impossible de supprimer un véhicule en cours de location");
        }
        boolean historique = reservationRepository.existsByVehiculeId(id)
                || !maintenanceRepository.findByVehiculeIdOrderByDateDebutDesc(id).isEmpty();
        if (historique) {
            v.setSupprime(true);
            v.setStatut(StatutVehicule.HORS_SERVICE);
        } else {
            vehiculeRepository.delete(v);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDisponibleResponse> disponibles(Long agenceId, LocalDateTime debut, LocalDateTime fin,
                                                        String categorie, Carburant carburant, Integer nbPlaces) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new BusinessException("PERIODE_INVALIDE", "La date de fin doit être postérieure à la date de début");
        }
        if (debut.toLocalDate().isBefore(LocalDate.now(clock))) {
            throw new BusinessException("R3_PASSE", "La période recherchée ne peut pas être dans le passé");
        }
        String cat = categorie == null || categorie.isBlank() ? null : categorie;
        return vehiculeRepository.findDisponibles(agenceId, cat, carburant, nbPlaces, debut, fin,
                        debut.toLocalDate(), fin.toLocalDate(), StatutReservation.ACTIFS).stream()
                .map(v -> new VehiculeDisponibleResponse(mapper.toResponse(v),
                        tarificationService.calculer(v.getCategorie(), debut, fin, List.of())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceResponse> historiqueMaintenance(Long vehiculeId) {
        vehiculeRepository.findById(vehiculeId).orElseThrow(() -> new ResourceNotFoundException("Véhicule", vehiculeId));
        return maintenanceMapper.toResponses(maintenanceRepository.findByVehiculeIdOrderByDateDebutDesc(vehiculeId));
    }

    private Vehicule charger(Long id) {
        return vehiculeRepository.findDetailById(id).filter(v -> !v.isSupprime())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", id));
    }
}
