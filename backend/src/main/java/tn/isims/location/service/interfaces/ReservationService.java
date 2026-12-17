package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.CreateReservationRequest;
import tn.isims.location.dto.request.ReservationCriteria;
import tn.isims.location.dto.request.SimulationRequest;
import tn.isims.location.dto.response.AnnulationResponse;
import tn.isims.location.dto.response.ReservationResponse;
import tn.isims.location.dto.response.SimulationResponse;
import tn.isims.location.dto.response.TableauBordAgentResponse;
import tn.isims.location.entities.enums.ModePaiement;

import java.time.LocalDate;

public interface ReservationService {
    SimulationResponse simuler(SimulationRequest request);

    ReservationResponse creer(CreateReservationRequest request);

    ReservationResponse trouver(Long id);

    Page<ReservationResponse> rechercher(ReservationCriteria criteria, Pageable pageable);

    /** R5 : paiement de l'acompte (30 %) puis passage EN_ATTENTE -> CONFIRMEE. */
    ReservationResponse payerAcompte(Long id, ModePaiement mode);

    /** R6 : montant qui serait remboursé si la réservation était annulée maintenant. */
    AnnulationResponse previsualiserAnnulation(Long id);

    AnnulationResponse annuler(Long id);

    TableauBordAgentResponse tableauDeBord(LocalDate date, Long agenceId);
}
