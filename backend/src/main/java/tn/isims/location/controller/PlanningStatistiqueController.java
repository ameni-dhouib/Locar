package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.response.PlanningVehiculeResponse;
import tn.isims.location.dto.response.StatistiquesActiviteResponse;
import tn.isims.location.dto.response.StatistiquesFlotteResponse;
import tn.isims.location.service.interfaces.PlanningService;
import tn.isims.location.service.interfaces.StatistiqueService;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Planning et statistiques")
public class PlanningStatistiqueController {
    private final PlanningService planningService;
    private final StatistiqueService statistiqueService;

    @GetMapping("/planning")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    @Operation(summary = "Planning de la flotte (Gantt) : réservations et maintenances par véhicule")
    public List<PlanningVehiculeResponse> planning(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) Long agenceId) {
        return planningService.planning(du, au, agenceId);
    }

    @GetMapping("/statistiques/flotte")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Statistiques de la flotte (ADMIN, GESTIONNAIRE_FLOTTE)")
    public StatistiquesFlotteResponse flotte(@RequestParam(required = false) Integer annee) {
        return statistiqueService.flotte(annee == null ? Year.now().getValue() : annee);
    }

    @GetMapping("/statistiques/activite")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Statistiques d'activité : chiffre d'affaires, réservations (ADMIN)")
    public StatistiquesActiviteResponse activite(@RequestParam(required = false) Integer annee) {
        return statistiqueService.activite(annee == null ? Year.now().getValue() : annee);
    }
}
