package tn.isims.location.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;
import tn.isims.location.config.MetierProperties;
import tn.isims.location.dto.response.LigneOptionResponse;
import tn.isims.location.dto.response.ReservationResponse;
import tn.isims.location.entities.LigneOption;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.TypePaiement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Mapper(componentModel = "spring")
public abstract class ReservationMapper {

    @Autowired
    protected MetierProperties metier;

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "clientNom", expression = "java(r.getClient().getPrenom() + \" \" + r.getClient().getNom())")
    @Mapping(target = "vehiculeId", source = "vehicule.id")
    @Mapping(target = "vehiculeLibelle", expression = "java(r.getVehicule().getMarque() + \" \" + r.getVehicule().getModele())")
    @Mapping(target = "immatriculation", source = "vehicule.immatriculation")
    @Mapping(target = "categorie", source = "vehicule.categorie.libelle")
    @Mapping(target = "agenceDepartId", source = "agenceDepart.id")
    @Mapping(target = "agenceDepartNom", source = "agenceDepart.nom")
    @Mapping(target = "agenceRetourId", source = "agenceRetour.id")
    @Mapping(target = "agenceRetourNom", source = "agenceRetour.nom")
    @Mapping(target = "contratId", source = "contrat.id")
    @Mapping(target = "acompteRequis", expression = "java(acompteRequis(r))")
    @Mapping(target = "acomptePaye", expression = "java(acomptePaye(r))")
    @Mapping(target = "options", source = "lignesOptions")
    public abstract ReservationResponse toResponse(Reservation r);

    public abstract List<ReservationResponse> toResponses(List<Reservation> reservations);

    @Mapping(target = "optionId", source = "option.id")
    @Mapping(target = "libelle", source = "option.libelle")
    @Mapping(target = "total", ignore = true)
    protected abstract LigneOptionResponse ligneSansTotal(LigneOption l);

    protected LigneOptionResponse toLigne(LigneOption l) {
        LigneOptionResponse base = ligneSansTotal(l);
        BigDecimal total = l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite()));
        return new LigneOptionResponse(base.optionId(), base.libelle(), base.quantite(), base.prixUnitaire(), total);
    }

    protected List<LigneOptionResponse> toLignes(List<LigneOption> lignes) {
        return lignes == null ? List.of() : lignes.stream().map(this::toLigne).toList();
    }

    protected BigDecimal acompteRequis(Reservation r) {
        return r.getMontantEstime().multiply(metier.tauxAcompte()).setScale(2, RoundingMode.HALF_UP);
    }

    protected BigDecimal acomptePaye(Reservation r) {
        return r.getPaiements().stream().filter(p -> p.getType() == TypePaiement.ACOMPTE)
                .map(p -> p.getMontant()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
