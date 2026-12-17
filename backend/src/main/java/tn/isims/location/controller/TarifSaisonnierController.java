package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.TarifSaisonnierRequest;
import tn.isims.location.dto.response.TarifSaisonnierResponse;
import tn.isims.location.service.interfaces.TarifSaisonnierService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tarifs")
@RequiredArgsConstructor
@Tag(name = "Tarifs saisonniers")
@PreAuthorize("hasRole('ADMIN')")
public class TarifSaisonnierController {
    private final TarifSaisonnierService service;

    @GetMapping
    @Operation(summary = "Lister")
    public List<TarifSaisonnierResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public TarifSaisonnierResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer (ADMIN)")
    public TarifSaisonnierResponse creer(@Valid @RequestBody TarifSaisonnierRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier (ADMIN)")
    public TarifSaisonnierResponse modifier(@PathVariable Long id, @Valid @RequestBody TarifSaisonnierRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer (ADMIN)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
