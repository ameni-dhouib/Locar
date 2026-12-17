package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;
import tn.isims.location.entities.enums.BoiteVitesse;
import tn.isims.location.entities.enums.Carburant;
import tn.isims.location.entities.enums.StatutVehicule;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicules")
@NamedEntityGraph(name = "Vehicule.details", attributeNodes = {
        @NamedAttributeNode("agence"), @NamedAttributeNode("categorie")})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(nullable = false)
    private String marque;

    @Column(nullable = false)
    private String modele;

    private Integer annee;

    @Column(nullable = false)
    private Integer kilometrage;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Carburant carburant;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BoiteVitesse boiteVitesse;

    private Integer nbPlaces;

    /** Photo du modèle (URL absolue) et crédit à afficher (auteur, licence). */
    @Column(length = 500)
    private String photoUrl;

    @Column(length = 255)
    private String photoCredit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    /** R10 : suppression logique */
    @Builder.Default
    private boolean supprime = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_id", nullable = false)
    private Agence agence;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    @OneToMany(mappedBy = "vehicule", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Maintenance> maintenances = new ArrayList<>();
}
