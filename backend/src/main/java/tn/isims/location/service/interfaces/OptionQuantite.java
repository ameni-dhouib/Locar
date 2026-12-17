package tn.isims.location.service.interfaces;

import tn.isims.location.entities.Option;

/** Option choisie et sa quantité (entrée du calcul de prix). */
public record OptionQuantite(Option option, int quantite) {
}
