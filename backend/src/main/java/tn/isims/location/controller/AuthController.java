package tn.isims.location.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.isims.location.dto.request.LoginRequest;
import tn.isims.location.dto.request.RefreshTokenRequest;
import tn.isims.location.dto.request.RegisterRequest;
import tn.isims.location.dto.response.AuthResponse;
import tn.isims.location.service.interfaces.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription, connexion et rafraîchissement du jeton JWT")
@SecurityRequirements // endpoints publics
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inscription d'un client (mot de passe haché BCrypt)")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion : renvoie un jeton d'accès (15 min) et un jeton de rafraîchissement (7 j)")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Nouveau couple de jetons à partir d'un jeton de rafraîchissement valide")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }
}
