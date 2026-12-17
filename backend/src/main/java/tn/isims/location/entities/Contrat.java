package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "contrats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Contrat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateRemise;

    private LocalDateTime dateRetourEffective;

    @Column(nullable = false)
    private Integer kmDepart;

    private Integer kmRetour;

    /** niveau de carburant en pourcentage (0..100) */
    @Column(nullable = false)
    private Integer niveauCarburantDepart;

    private Integer niveauCarburantRetour;

    @Column(length = 1000)
    private String observations;

    /* ---- frais calculés au retour (R7, R9) ---- */
    @Column(precision = 12, scale = 2)
    private BigDecimal penaliteRetard;

    @Column(precision = 12, scale = 2)
    private BigDecimal fraisKmSupplementaires;

    @Column(precision = 12, scale = 2)
    private BigDecimal fraisTransfert;

    @Column(precision = 12, scale = 2)
    private BigDecimal montantFinal;

    /** Relation 1..1 avec Reservation */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;
}
