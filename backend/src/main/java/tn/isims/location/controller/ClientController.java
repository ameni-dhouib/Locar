package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.ClientRequest;
import tn.isims.location.dto.response.ClientResponse;
import tn.isims.location.dto.response.ReservationResponse;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "ADMIN, AGENT : gestion ; CLIENT : son profil")
public class ClientController {
    private final ClientService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Page<ClientResponse> rechercher(@RequestParam(required = false) String q,
                                           @ParameterObject @PageableDefault(size = 10, sort = "nom") Pageable pageable) {
        return service.rechercher(q, pageable);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Profil du client connecté")
    public ClientResponse moi(@AuthenticationPrincipal UserPrincipal user) {
        if (user.getClientId() == null) throw new ResourceNotFoundException("Aucun profil client associé à ce compte");
        return service.trouver(user.getClientId());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT') or @sec.estLeClient(#id, authentication)")
    public ClientResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @GetMapping("/{id}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT') or @sec.estLeClient(#id, authentication)")
    @Operation(summary = "Historique complet de location du client")
    public List<ReservationResponse> historique(@PathVariable Long id) {
        return service.historique(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ClientResponse creer(@Valid @RequestBody ClientRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT') or @sec.estLeClient(#id, authentication)")
    public ClientResponse modifier(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Supprimer (logiquement si le client a un historique - R10)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
