package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.OptionRepository;
import tn.isims.location.dto.request.OptionRequest;
import tn.isims.location.dto.response.OptionResponse;
import tn.isims.location.entities.Option;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.OptionMapper;
import tn.isims.location.service.interfaces.OptionService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OptionServiceImpl implements OptionService {
    private final OptionRepository repository;
    private final OptionMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<OptionResponse> lister() {
        return mapper.toResponses(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public OptionResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public OptionResponse creer(OptionRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    public OptionResponse modifier(Long id, OptionRequest request) {
        Option entity = charger(id);
        mapper.update(entity, request);
        return mapper.toResponse(entity);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // fait remonter immédiatement une violation d'intégrité (409)
    }

    private Option charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Option", id));
    }
}
