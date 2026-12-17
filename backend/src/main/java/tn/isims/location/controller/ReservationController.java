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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.isims.location.dto.request.*;
import tn.isims.location.dto.response.*;
import tn.isims.location.service.interfaces.ContratService;
import tn.isims.location.service.interfaces.ReservationService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "ADMIN : toutes ; GESTIONNAIRE_FLOTTE : lecture ; AGENT : son agence ; CLIENT : les siennes")
public class ReservationController {
    private final ReservationService reservationService;
    private final ContratService contratService;

    @GetMapping
    @Operation(summary = "Recherche multicritère paginée et triée",
            description = "Ex. : ?clientId=&statut=&du=&au=&agenceId=&page=0&size=10&sort=dateDebut,desc. "
                    + "Le périmètre est restreint automatiquement selon le rôle.")
    public Page<ReservationResponse> rechercher(@ParameterObject ReservationCriteria criteria,
                                                @ParameterObject @PageableDefault(size = 10, sort = "dateDebut",
                                                        direction = Sort.Direction.DESC) Pageable pageable) {
        return reservationService.rechercher(criteria, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@sec.peutLireReservation(#id, authentication)")
    public ReservationResponse trouver(@PathVariable Long id) {
        return reservationService.trouver(id);
    }

    @PostMapping("/simulation")
    @Operation(summary = "Calcul du prix sans enregistrer (R4)")
    public SimulationResponse simuler(@Valid @RequestBody SimulationRequest request) {
        return reservationService.simuler(request);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CLIENT')")
    @Operation(summary = "Créer une réservation (R1, R2, R3, R4) ; statut EN_ATTENTE + e-mail de confirmation")
    public ResponseEntity<ReservationResponse> creer(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse r = reservationService.creer(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(r.id()).toUri()).body(r);
    }

    @PostMapping("/{id}/acompte")
    @PreAuthorize("@sec.peutModifierReservation(#id, authentication)")
    @Operation(summary = "Payer l'acompte de 30 % : EN_ATTENTE -> CONFIRMEE (R5)")
    public ReservationResponse payerAcompte(@PathVariable Long id, @Valid @RequestBody AcompteRequest request) {
        return reservationService.payerAcompte(id, request.mode());
    }

    @GetMapping("/{id}/annulation")
    @PreAuthorize("@sec.peutModifierReservation(#id, authentication)")
    @Operation(summary = "Prévisualiser le remboursement en cas d'annulation (R6)")
    public AnnulationResponse previsualiserAnnulation(@PathVariable Long id) {
        return reservationService.previsualiserAnnulation(id);
    }

    @PatchMapping("/{id}/annulation")
    @PreAuthorize("@sec.peutModifierReservation(#id, authentication)")
    @Operation(summary = "Annuler la réservation (R6 : remboursement selon le délai)")
    public AnnulationResponse annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }

    @PostMapping("/{id}/contrat")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@sec.estAgentDeLaReservation(#id, authentication)")
    @Operation(summary = "Remise du véhicule : création du contrat, CONFIRMEE -> EN_COURS (AGENT de l'agence)")
    public ContratResponse remettreVehicule(@PathVariable Long id, @Valid @RequestBody RemiseVehiculeRequest request) {
        return contratService.remettreVehicule(id, request);
    }

    @GetMapping("/tableau-de-bord")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Départs et retours du jour (agence de l'agent)")
    public TableauBordAgentResponse tableauDeBord(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long agenceId) {
        return reservationService.tableauDeBord(date, agenceId);
    }
}
