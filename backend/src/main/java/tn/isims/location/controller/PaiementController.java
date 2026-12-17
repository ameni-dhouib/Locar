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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.PaiementRequest;
import tn.isims.location.dto.response.PaiementResponse;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.PaiementService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "ADMIN : tout ; AGENT : enregistrement ; CLIENT : lecture des siens")
public class PaiementController {
    private final PaiementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or (hasRole('AGENT') and @sec.estAgentDeLaReservation(#request.reservationId(), authentication))")
    @Operation(summary = "Enregistrer un paiement (un ACOMPTE suffisant confirme la réservation)")
    public PaiementResponse enregistrer(@Valid @RequestBody PaiementRequest request) {
        return service.enregistrer(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<PaiementResponse> lister(@ParameterObject @PageableDefault(size = 20, sort = "datePaiement",
            direction = Sort.Direction.DESC) Pageable pageable) {
        return service.lister(pageable);
    }

    @GetMapping("/reservation/{reservationId}")
    @PreAuthorize("@sec.peutLirePaiements(#reservationId, authentication)")
    public List<PaiementResponse> parReservation(@PathVariable Long reservationId) {
        return service.parReservation(reservationId);
    }

    @GetMapping("/mes-paiements")
    @PreAuthorize("hasRole('CLIENT')")
    public List<PaiementResponse> mesPaiements(@AuthenticationPrincipal UserPrincipal user) {
        return service.parClient(user.getClientId());
    }
}
