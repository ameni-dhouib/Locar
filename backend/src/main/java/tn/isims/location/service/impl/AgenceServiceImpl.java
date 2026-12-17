package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.AgenceRepository;
import tn.isims.location.dto.request.AgenceRequest;
import tn.isims.location.dto.response.AgenceResponse;
import tn.isims.location.entities.Agence;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.AgenceMapper;
import tn.isims.location.service.interfaces.AgenceService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements AgenceService {
    private final AgenceRepository repository;
    private final AgenceMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponse> lister() {
        return mapper.toResponses(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public AgenceResponse creer(AgenceRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    public AgenceResponse modifier(Long id, AgenceRequest request) {
        Agence entity = charger(id);
        mapper.update(entity, request);
        return mapper.toResponse(entity);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // fait remonter immédiatement une violation d'intégrité (409)
    }

    private Agence charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
