package tn.isims.location.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.ClientRepository;
import tn.isims.location.dao.RoleRepository;
import tn.isims.location.dao.UtilisateurRepository;
import tn.isims.location.dto.request.LoginRequest;
import tn.isims.location.dto.request.RefreshTokenRequest;
import tn.isims.location.dto.request.RegisterRequest;
import tn.isims.location.dto.response.AuthResponse;
import tn.isims.location.entities.Client;
import tn.isims.location.entities.Role;
import tn.isims.location.entities.Utilisateur;
import tn.isims.location.entities.enums.RoleName;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.mapper.ClientMapper;
import tn.isims.location.security.CustomUserDetailsService;
import tn.isims.location.security.JwtService;
import tn.isims.location.security.UserPrincipal;
import tn.isims.location.service.interfaces.AuthService;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final PasswordEncoder passwordEncoder; // BCryptPasswordEncoder
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest req) {
        if (utilisateurRepository.existsByUsername(req.username())) {
            throw new BusinessException("USERNAME_EXISTANT", "Ce nom d'utilisateur est déjà pris", HttpStatus.CONFLICT);
        }
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new BusinessException("EMAIL_EXISTANT", "Cet e-mail est déjà utilisé", HttpStatus.CONFLICT);
        }
        if (clientRepository.existsByNumeroPermis(req.numeroPermis())) {
            throw new BusinessException("PERMIS_EXISTANT", "Ce numéro de permis est déjà enregistré", HttpStatus.CONFLICT);
        }
        Role roleClient = roleRepository.findByNom(RoleName.CLIENT)
                .orElseGet(() -> roleRepository.save(Role.builder().nom(RoleName.CLIENT).build()));
        Utilisateur u = utilisateurRepository.save(Utilisateur.builder()
                .username(req.username())
                .password(passwordEncoder.encode(req.password()))
                .email(req.email())
                .actif(true)
                .roles(Set.of(roleClient))
                .build());
        Client client = clientMapper.fromRegister(req);
        client.setUtilisateur(u);
        clientRepository.save(client);
        return tokens(userDetailsService.loadUserByUsername(u.getUsername()));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        return tokens((UserPrincipal) auth.getPrincipal());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest req) {
        try {
            Claims claims = jwtService.parse(req.refreshToken());
            if (!JwtService.TYPE_REFRESH.equals(claims.get("type"))) {
                throw new BusinessException("TOKEN_INVALIDE", "Ce jeton n'est pas un jeton de rafraîchissement",
                        HttpStatus.UNAUTHORIZED);
            }
            UserPrincipal user = userDetailsService.loadUserByUsername(claims.getSubject());
            if (!user.isEnabled()) {
                throw new BusinessException("COMPTE_DESACTIVE", "Compte désactivé", HttpStatus.UNAUTHORIZED);
            }
            return tokens(user);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException("TOKEN_INVALIDE", "Jeton de rafraîchissement invalide ou expiré",
                    HttpStatus.UNAUTHORIZED);
        }
    }

    private AuthResponse tokens(UserPrincipal u) {
        return new AuthResponse(jwtService.generateAccessToken(u), jwtService.generateRefreshToken(u), "Bearer",
                jwtService.getAccessExpirationMs() / 1000, u.getId(), u.getUsername(), u.getRoles(),
                u.getClientId(), u.getAgenceId());
    }
}
