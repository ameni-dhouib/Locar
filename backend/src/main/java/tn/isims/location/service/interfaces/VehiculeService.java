package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.VehiculeCriteria;
import tn.isims.location.dto.request.VehiculeRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.dto.response.VehiculeDisponibleResponse;
import tn.isims.location.dto.response.VehiculeResponse;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;

import java.time.LocalDateTime;
import java.util.List;

public interface VehiculeService {
    Page<VehiculeResponse> rechercher(VehiculeCriteria criteria, Pageable pageable);

    VehiculeResponse trouver(Long id);

    VehiculeResponse creer(VehiculeRequest request);

    VehiculeResponse modifier(Long id, VehiculeRequest request);

    VehiculeResponse changerStatut(Long id, StatutVehicule statut);

    /** R10 : suppression logique si le véhicule a un historique, physique sinon. */
    void supprimer(Long id);

    /** Véhicules disponibles sur la période, avec le prix calculé pour chacun. */
    List<VehiculeDisponibleResponse> disponibles(Long agenceId, LocalDateTime debut, LocalDateTime fin,
                                                 String categorie, Carburant carburant, Integer nbPlaces);

    List<MaintenanceResponse> historiqueMaintenance(Long vehiculeId);
}
