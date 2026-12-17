package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;
import tn.isims.location.entities.enums.TypeMaintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenances")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Maintenance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeMaintenance type;

    @Column(nullable = false)
    private LocalDate dateDebut;

    /** null = maintenance en cours (durée indéterminée) */
    private LocalDate dateFin;

    @Column(precision = 12, scale = 2)
    private BigDecimal cout;

    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;
}
