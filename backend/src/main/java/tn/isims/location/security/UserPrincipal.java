package tn.isims.location.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/** Utilisateur authentifié : porte l'id client (rôle CLIENT) ou l'id d'agence (rôle AGENT) pour les contrôles de propriété. */
@Getter
public class UserPrincipal implements UserDetails {
    private final Long id;
    private final String username;
    private final String password;
    private final boolean actif;
    private final Set<String> roles;
    private final Long clientId;
    private final Long agenceId;

    public UserPrincipal(Long id, String username, String password, boolean actif, Set<String> roles,
                         Long clientId, Long agenceId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.actif = actif;
        this.roles = roles;
        this.clientId = clientId;
        this.agenceId = agenceId;
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).collect(Collectors.toSet());
    }

    @Override
    public boolean isEnabled() {
        return actif;
    }
}
