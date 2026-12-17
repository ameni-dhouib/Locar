package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/** Classe d'association Reservation <-> Option portant des attributs. */
@Entity
@Table(name = "lignes_options",
        uniqueConstraints = @UniqueConstraint(columnNames = {"reservation_id", "option_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LigneOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantite;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_id", nullable = false)
    private Option option;
}
