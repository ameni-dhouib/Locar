package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** Majoration (coefficient > 1) ou réduction (coefficient < 1) appliquée aux catégories. */
@Entity
@Table(name = "tarifs_saisonniers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TarifSaisonnier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal coefficient;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "tarif_categories",
            joinColumns = @JoinColumn(name = "tarif_id"),
            inverseJoinColumns = @JoinColumn(name = "categorie_id"))
    @Builder.Default
    private Set<Categorie> categories = new HashSet<>();

    public boolean couvre(LocalDate jour) {
        return !jour.isBefore(dateDebut) && !jour.isAfter(dateFin);
    }
}
