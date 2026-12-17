package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "utilisateurs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String username;

    /** mot de passe haché (BCrypt) */
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Builder.Default
    private boolean actif = true;

    /** Relation N..N avec Role. EAGER : peu de rôles par utilisateur, nécessaires à chaque authentification. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "utilisateur_roles",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /*
     * La relation 1..1 avec Client / Agent est portée par Client.utilisateur et Agent.utilisateur
     * (unidirectionnelle) : un côté inverse @OneToOne ne peut pas être LAZY sans "bytecode enhancement"
     * et provoquerait deux requêtes supplémentaires à chaque authentification.
     */
}
