package tn.isims.location.service.interfaces;

import tn.isims.location.dto.response.SimulationResponse;
import tn.isims.location.entities.Categorie;

import java.time.LocalDateTime;
import java.util.List;

/** R4 : calcul du prix d'une location. */
public interface TarificationService {
    SimulationResponse calculer(Categorie categorie, LocalDateTime debut, LocalDateTime fin, List<OptionQuantite> options);
}
