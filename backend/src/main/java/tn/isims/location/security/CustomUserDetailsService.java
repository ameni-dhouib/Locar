package tn.isims.location.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.AgentRepository;
import tn.isims.location.dao.ClientRepository;
import tn.isims.location.dao.UtilisateurRepository;
import tn.isims.location.entities.Client;
import tn.isims.location.entities.Utilisateur;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final AgentRepository agentRepository;

    @Override
    @Transactional(readOnly = true)
    public UserPrincipal loadUserByUsername(String username) {
        Utilisateur u = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + username));
        Long clientId = clientRepository.findByUtilisateurId(u.getId())
                .filter(c -> !c.isSupprime()).map(Client::getId).orElse(null);
        Long agenceId = agentRepository.findByUtilisateurId(u.getId()).map(a -> a.getAgence().getId()).orElse(null);
        return new UserPrincipal(u.getId(), u.getUsername(), u.getPassword(), u.isActif(),
                u.getRoles().stream().map(r -> r.getNom().name()).collect(Collectors.toSet()), clientId, agenceId);
    }
}
