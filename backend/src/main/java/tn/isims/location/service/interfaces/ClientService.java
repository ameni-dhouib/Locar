package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.ClientRequest;
import tn.isims.location.dto.response.ClientResponse;
import tn.isims.location.dto.response.ReservationResponse;

import java.util.List;

public interface ClientService {
    Page<ClientResponse> rechercher(String q, Pageable pageable);

    ClientResponse trouver(Long id);

    ClientResponse creer(ClientRequest request);

    ClientResponse modifier(Long id, ClientRequest request);

    /** R10 : suppression logique si le client a un historique, physique sinon. */
    void supprimer(Long id);

    /** Historique complet de location du client. */
    List<ReservationResponse> historique(Long clientId);
}
