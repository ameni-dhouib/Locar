package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.PaiementRequest;
import tn.isims.location.dto.response.PaiementResponse;

import java.util.List;

public interface PaiementService {
    PaiementResponse enregistrer(PaiementRequest request);

    List<PaiementResponse> parReservation(Long reservationId);

    List<PaiementResponse> parClient(Long clientId);

    Page<PaiementResponse> lister(Pageable pageable);
}
