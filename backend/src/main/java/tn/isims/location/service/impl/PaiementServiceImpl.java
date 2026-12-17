package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.PaiementRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.dto.request.PaiementRequest;
import tn.isims.location.dto.response.PaiementResponse;
import tn.isims.location.entities.Paiement;
import tn.isims.location.entities.Reservation;
import tn.isims.location.entities.enums.StatutReservation;
import tn.isims.location.entities.enums.TypePaiement;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.PaiementMapper;
import tn.isims.location.service.interfaces.PaiementService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaiementServiceImpl implements PaiementService {
    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final CycleVieReservation cycleVie;
    private final PaiementMapper mapper;
    private final Clock clock;

    @Override
    public PaiementResponse enregistrer(PaiementRequest req) {
        Reservation r = reservationRepository.findDetailById(req.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", req.reservationId()));
        if (r.getStatut() == StatutReservation.ANNULEE && req.type() != TypePaiement.REMBOURSEMENT) {
            throw new BusinessException("RESERVATION_ANNULEE", "Aucun encaissement possible sur une réservation annulée");
        }
        if (req.type() == TypePaiement.ACOMPTE && r.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BusinessException("ACOMPTE_IMPOSSIBLE", "L'acompte ne concerne que les réservations EN_ATTENTE");
        }
        Paiement p = paiementRepository.save(Paiement.builder().reservation(r).montant(req.montant())
                .type(req.type()).mode(req.mode()).datePaiement(LocalDateTime.now(clock)).build());
        r.getPaiements().add(p);
        if (req.type() == TypePaiement.ACOMPTE) {
            cycleVie.confirmerSiAcompteSuffisant(r); // R5 : EN_ATTENTE -> CONFIRMEE si 30 % atteints
        }
        return mapper.toResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementResponse> parReservation(Long reservationId) {
        return mapper.toResponses(paiementRepository.findByReservationIdOrderByDatePaiement(reservationId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementResponse> parClient(Long clientId) {
        return mapper.toResponses(paiementRepository.findByReservationClientIdOrderByDatePaiementDesc(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaiementResponse> lister(Pageable pageable) {
        return paiementRepository.findAll(pageable).map(mapper::toResponse);
    }
}
