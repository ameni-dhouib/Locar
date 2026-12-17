package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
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
import tn.isims.location.dto.request.MaintenanceRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.service.interfaces.MaintenanceService;

@RestController
@RequestMapping("/api/v1/maintenances")
@RequiredArgsConstructor
@Tag(name = "Maintenances", description = "ADMIN, GESTIONNAIRE_FLOTTE : gestion ; AGENT : lecture")
public class MaintenanceController {
    private final MaintenanceService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    public Page<MaintenanceResponse> lister(@ParameterObject @PageableDefault(size = 10, sort = "dateDebut",
            direction = Sort.Direction.DESC) Pageable pageable) {
        return service.lister(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    public MaintenanceResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public MaintenanceResponse creer(@Valid @RequestBody MaintenanceRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public MaintenanceResponse modifier(@PathVariable Long id, @Valid @RequestBody MaintenanceRequest request) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}/terminer")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Clôturer la maintenance : le véhicule redevient DISPONIBLE")
    public MaintenanceResponse terminer(@PathVariable Long id) {
        return service.terminer(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
