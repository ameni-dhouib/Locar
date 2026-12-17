package tn.isims.location.entities;

import jakarta.persistence.*;
import lombok.*;
import tn.isims.location.entities.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_resa_vehicule_dates", columnList = "vehicule_id,dateDebut,dateFin"),
        @Index(name = "idx_resa_statut", columnList = "statut")})
@NamedEntityGraph(name = "Reservation.details", attributeNodes = {
        @NamedAttributeNode("client"),
        @NamedAttributeNode(value = "vehicule", subgraph = "vehicule"),
        @NamedAttributeNode("agenceDepart"),
        @NamedAttributeNode("agenceRetour"),
        @NamedAttributeNode("contrat")},
        subgraphs = @NamedSubgraph(name = "vehicule", attributeNodes = {
                @NamedAttributeNode("categorie"), @NamedAttributeNode("agence")}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_depart_id", nullable = false)
    private Agence agenceDepart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_retour_id", nullable = false)
    private Agence agenceRetour;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEstime;

    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    /** indicateurs d'envoi des rappels (@Scheduled) */
    @Builder.Default
    private boolean rappelDepartEnvoye = false;
    @Builder.Default
    private boolean rappelRetourEnvoye = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<LigneOption> lignesOptions = new ArrayList<>();

    /** Côté inverse du 1..1 : toujours chargé via l'EntityGraph / JOIN FETCH pour éviter le N+1. */
    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    private Contrat contrat;

    @OneToMany(mappedBy = "reservation", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Paiement> paiements = new ArrayList<>();

    public void addLigneOption(LigneOption ligne) {
        ligne.setReservation(this);
        lignesOptions.add(ligne);
    }
}
