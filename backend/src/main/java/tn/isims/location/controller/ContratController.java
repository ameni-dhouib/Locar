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
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.ContratUpdateRequest;
import tn.isims.location.dto.request.RetourVehiculeRequest;
import tn.isims.location.dto.response.ContratResponse;
import tn.isims.location.service.interfaces.ContratService;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/v1/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "AGENT : création / modification ; ADMIN, GESTIONNAIRE_FLOTTE : lecture ; CLIENT : les siens")
public class ContratController {
    private final ContratService service;

    @GetMapping
    @Operation(summary = "Contrats paginés (périmètre restreint selon le rôle)")
    public Page<ContratResponse> rechercher(@ParameterObject @PageableDefault(size = 10, sort = "dateRemise",
            direction = Sort.Direction.DESC) Pageable pageable) {
        return service.rechercher(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@sec.peutLireContrat(#id, authentication)")
    public ContratResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping("/{id}/retour")
    @PreAuthorize("@sec.estAgentDuContrat(#id, authentication)")
    @Operation(summary = "Retour du véhicule : pénalités (R7), révision (R8), transfert (R9), EN_COURS -> TERMINEE")
    public ContratResponse retour(@PathVariable Long id, @Valid @RequestBody RetourVehiculeRequest request) {
        return service.retournerVehicule(id, request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@sec.estAgentDuContrat(#id, authentication)")
    @Operation(summary = "Modifier un contrat en cours (observations, carburant de départ)")
    public ContratResponse modifier(@PathVariable Long id, @Valid @RequestBody ContratUpdateRequest request) {
        return service.modifier(id, request);
    }

    @GetMapping("/{id}/document")
    @PreAuthorize("@sec.peutLireContrat(#id, authentication)")
    @Operation(summary = "Télécharger le contrat (document HTML imprimable)")
    public ResponseEntity<byte[]> document(@PathVariable Long id) {
        byte[] html = service.document(id).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("contrat-" + id + ".html").build().toString())
                .body(html);
    }
}
