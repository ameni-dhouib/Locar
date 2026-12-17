package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "options")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Option {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** GPS, siège bébé, conducteur additionnel... */
    @Column(nullable = false, unique = true)
    private String libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixParJour;
}
