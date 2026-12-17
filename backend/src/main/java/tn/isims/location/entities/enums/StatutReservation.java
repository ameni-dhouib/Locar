package tn.isims.location.entities.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * R5 : cycle de vie EN_ATTENTE -> CONFIRMEE -> EN_COURS -> TERMINEE
 * (annulation possible depuis EN_ATTENTE ou CONFIRMEE).
 */
public enum StatutReservation {
    EN_ATTENTE, CONFIRMEE, EN_COURS, TERMINEE, ANNULEE;

    public Set<StatutReservation> transitionsAutorisees() {
        return switch (this) {
            case EN_ATTENTE -> EnumSet.of(CONFIRMEE, ANNULEE);
            case CONFIRMEE -> EnumSet.of(EN_COURS, ANNULEE);
            case EN_COURS -> EnumSet.of(TERMINEE);
            case TERMINEE, ANNULEE -> EnumSet.noneOf(StatutReservation.class);
        };
    }

    public boolean peutPasserA(StatutReservation cible) {
        return transitionsAutorisees().contains(cible);
    }

    /** Statuts bloquant la disponibilité d'un véhicule (R1). */
    public static final Set<StatutReservation> ACTIFS = EnumSet.of(CONFIRMEE, EN_COURS);
}
