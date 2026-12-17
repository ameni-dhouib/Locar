package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.VehiculeCriteria;
import tn.isims.location.dto.request.VehiculeRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.dto.response.VehiculeDisponibleResponse;
import tn.isims.location.dto.response.VehiculeResponse;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;
import tn.isims.location.service.interfaces.VehiculeService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Flotte : ADMIN / GESTIONNAIRE_FLOTTE (gestion), AGENT (lecture), CLIENT (disponibles)")
public class VehiculeController {
    private final VehiculeService service;

    @GetMapping("/disponibles")
    @Operation(summary = "Recherche des véhicules disponibles avec le prix calculé pour la période",
            description = "Ex. : /api/v1/vehicules/disponibles?agenceId=1&debut=2025-07-01&fin=2025-07-08&categorie=SUV")
    public List<VehiculeDisponibleResponse> disponibles(
            @RequestParam(required = false) Long agenceId,
            @Parameter(description = "yyyy-MM-dd ou yyyy-MM-ddTHH:mm") @RequestParam String debut,
            @Parameter(description = "yyyy-MM-dd ou yyyy-MM-ddTHH:mm") @RequestParam String fin,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Carburant carburant,
            @RequestParam(required = false) Integer nbPlaces) {
        return service.disponibles(agenceId, DateParams.parse(debut), DateParams.parse(fin), categorie, carburant, nbPlaces);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    @Operation(summary = "Liste paginée et filtrée de la flotte")
    public Page<VehiculeResponse> rechercher(@ParameterObject VehiculeCriteria criteria,
                                             @ParameterObject @PageableDefault(size = 10, sort = "immatriculation",
                                                     direction = Sort.Direction.ASC) Pageable pageable) {
        return service.rechercher(criteria, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    public VehiculeResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @GetMapping("/{id}/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    @Operation(summary = "Historique de maintenance du véhicule")
    public List<MaintenanceResponse> historiqueMaintenance(@PathVariable Long id) {
        return service.historiqueMaintenance(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public VehiculeResponse creer(@Valid @RequestBody VehiculeRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public VehiculeResponse modifier(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Changer le statut (DISPONIBLE, MAINTENANCE, HORS_SERVICE)")
    public VehiculeResponse changerStatut(@PathVariable Long id, @RequestParam StatutVehicule statut) {
        return service.changerStatut(id, statut);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Supprimer (logiquement si le véhicule a un historique - R10)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
