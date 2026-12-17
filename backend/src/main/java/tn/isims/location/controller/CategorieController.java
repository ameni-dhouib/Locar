package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.CategorieRequest;
import tn.isims.location.dto.response.CategorieResponse;
import tn.isims.location.service.interfaces.CategorieService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Catégories")
public class CategorieController {
    private final CategorieService service;

    @GetMapping
    @Operation(summary = "Lister")
    public List<CategorieResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public CategorieResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer (ADMIN)")
    public CategorieResponse creer(@Valid @RequestBody CategorieRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier (ADMIN)")
    public CategorieResponse modifier(@PathVariable Long id, @Valid @RequestBody CategorieRequest request) {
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
