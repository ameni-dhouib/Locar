package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.*;
import tn.isims.location.dto.request.UtilisateurRequest;
import tn.isims.location.dto.response.UtilisateurResponse;
import tn.isims.location.entities.Agent;
import tn.isims.location.entities.Client;
import tn.isims.location.entities.Role;
import tn.isims.location.entities.Utilisateur;
import tn.isims.location.entities.enums.RoleName;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.service.interfaces.UtilisateurService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final AgentRepository agentRepository;
    private final AgenceRepository agenceRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UtilisateurResponse> lister() {
        return utilisateurRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UtilisateurResponse trouver(Long id) {
        return toResponse(charger(id));
    }

    @Override
    public UtilisateurResponse creer(UtilisateurRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new BusinessException("MOT_DE_PASSE_REQUIS", "Le mot de passe est obligatoire à la création");
        }
        if (utilisateurRepository.existsByUsername(req.username())) {
            throw new BusinessException("USERNAME_EXISTANT", "Ce nom d'utilisateur est déjà pris", HttpStatus.CONFLICT);
        }
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new BusinessException("EMAIL_EXISTANT", "Cet e-mail est déjà utilisé", HttpStatus.CONFLICT);
        }
        Utilisateur u = utilisateurRepository.save(Utilisateur.builder()
                .username(req.username())
                .password(passwordEncoder.encode(req.password()))
                .email(req.email())
                .actif(req.actif() == null || req.actif())
                .roles(roles(req.roles()))
                .build());
        majAgent(u, req);
        return toResponse(u);
    }

    @Override
    public UtilisateurResponse modifier(Long id, UtilisateurRequest req) {
        Utilisateur u = charger(id);
        if (!u.getUsername().equals(req.username()) && utilisateurRepository.existsByUsername(req.username())) {
            throw new BusinessException("USERNAME_EXISTANT", "Ce nom d'utilisateur est déjà pris", HttpStatus.CONFLICT);
        }
        u.setUsername(req.username());
        u.setEmail(req.email());
        if (req.actif() != null) u.setActif(req.actif());
        if (req.password() != null && !req.password().isBlank()) u.setPassword(passwordEncoder.encode(req.password()));
        u.setRoles(roles(req.roles()));
        majAgent(u, req);
        return toResponse(u);
    }

    @Override
    public void desactiver(Long id) {
        charger(id).setActif(false);
    }

    /** Un utilisateur de rôle AGENT est lié (1..1) à un Agent rattaché à une agence. */
    private void majAgent(Utilisateur u, UtilisateurRequest req) {
        if (!req.roles().contains(RoleName.AGENT)) return;
        if (req.agenceId() == null || req.nom() == null || req.prenom() == null) {
            throw new BusinessException("AGENT_INCOMPLET", "Un agent doit avoir une agence, un nom et un prénom");
        }
        Agent agent = agentRepository.findByUtilisateurId(u.getId())
                .orElseGet(() -> Agent.builder().utilisateur(u).build());
        agent.setNom(req.nom());
        agent.setPrenom(req.prenom());
        agent.setTelephone(req.telephone());
        agent.setAgence(agenceRepository.findById(req.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", req.agenceId())));
        agentRepository.save(agent);
    }

    private Set<Role> roles(Set<RoleName> noms) {
        return noms.stream().map(n -> roleRepository.findByNom(n)
                        .orElseGet(() -> roleRepository.save(Role.builder().nom(n).build())))
                .collect(Collectors.toSet());
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        Optional<Agent> agent = agentRepository.findByUtilisateurId(u.getId());
        Long clientId = clientRepository.findByUtilisateurId(u.getId()).map(Client::getId).orElse(null);
        return new UtilisateurResponse(u.getId(), u.getUsername(), u.getEmail(), u.isActif(),
                u.getRoles().stream().map(r -> r.getNom().name()).collect(Collectors.toSet()),
                agent.map(a -> a.getAgence().getId()).orElse(null),
                agent.map(a -> a.getAgence().getNom()).orElse(null), clientId);
    }

    private Utilisateur charger(Long id) {
        return utilisateurRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }
}
