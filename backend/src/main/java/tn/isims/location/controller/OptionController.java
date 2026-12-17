package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.OptionRequest;
import tn.isims.location.dto.response.OptionResponse;
import tn.isims.location.service.interfaces.OptionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/options")
@RequiredArgsConstructor
@Tag(name = "Options")
public class OptionController {
    private final OptionService service;

    @GetMapping
    @Operation(summary = "Lister")
    public List<OptionResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public OptionResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer (ADMIN)")
    public OptionResponse creer(@Valid @RequestBody OptionRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier (ADMIN)")
    public OptionResponse modifier(@PathVariable Long id, @Valid @RequestBody OptionRequest request) {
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
