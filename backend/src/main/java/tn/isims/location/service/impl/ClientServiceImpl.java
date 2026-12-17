package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.ClientRepository;
import tn.isims.location.dao.ReservationRepository;
import tn.isims.location.dto.request.ClientRequest;
import tn.isims.location.dto.response.ClientResponse;
import tn.isims.location.dto.response.ReservationResponse;
import tn.isims.location.entities.Client;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.ClientMapper;
import tn.isims.location.mapper.ReservationMapper;
import tn.isims.location.service.interfaces.ClientService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final ClientMapper mapper;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponse> rechercher(String q, Pageable pageable) {
        return clientRepository.rechercher(q == null || q.isBlank() ? null : q, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public ClientResponse creer(ClientRequest req) {
        if (clientRepository.existsByNumeroPermis(req.numeroPermis())) {
            throw new BusinessException("PERMIS_EXISTANT", "Ce numéro de permis est déjà enregistré");
        }
        return mapper.toResponse(clientRepository.save(mapper.toEntity(req)));
    }

    @Override
    public ClientResponse modifier(Long id, ClientRequest req) {
        Client c = charger(id);
        if (clientRepository.existsByNumeroPermisAndIdNot(req.numeroPermis(), id)) {
            throw new BusinessException("PERMIS_EXISTANT", "Ce numéro de permis est déjà enregistré");
        }
        mapper.update(c, req);
        return mapper.toResponse(c);
    }

    /** R10 : un client ayant un historique est supprimé logiquement (et son compte désactivé). */
    @Override
    public void supprimer(Long id) {
        Client c = charger(id);
        if (c.getUtilisateur() != null) c.getUtilisateur().setActif(false);
        if (reservationRepository.existsByClientId(id)) {
            c.setSupprime(true);
        } else {
            clientRepository.delete(c);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> historique(Long clientId) {
        clientRepository.findById(clientId).orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
        return reservationMapper.toResponses(reservationRepository.findByClientIdOrderByDateDebutDesc(clientId));
    }

    private Client charger(Long id) {
        return clientRepository.findByIdAndSupprimeFalse(id).orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
