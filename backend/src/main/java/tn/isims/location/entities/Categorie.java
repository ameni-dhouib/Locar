package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Categorie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** CITADINE, BERLINE, SUV, UTILITAIRE... */
    @Column(nullable = false, unique = true, length = 40)
    private String libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixJournalier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal caution;

    @OneToMany(mappedBy = "categorie", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Vehicule> vehicules = new ArrayList<>();

    @ManyToMany(mappedBy = "categories", fetch = FetchType.LAZY)
    @Builder.Default
    private List<TarifSaisonnier> tarifs = new ArrayList<>();

    /** Les catégories SUV et UTILITAIRE exigent un permis de plus de 3 ans (R2). */
    public boolean exigePermisTroisAns() {
        return libelle != null && (libelle.equalsIgnoreCase("SUV") || libelle.equalsIgnoreCase("UTILITAIRE"));
    }
}
