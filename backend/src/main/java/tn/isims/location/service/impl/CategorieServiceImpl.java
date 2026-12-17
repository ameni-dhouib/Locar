package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.CategorieRepository;
import tn.isims.location.dto.request.CategorieRequest;
import tn.isims.location.dto.response.CategorieResponse;
import tn.isims.location.entities.Categorie;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.CategorieMapper;
import tn.isims.location.service.interfaces.CategorieService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategorieServiceImpl implements CategorieService {
    private final CategorieRepository repository;
    private final CategorieMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategorieResponse> lister() {
        return mapper.toResponses(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public CategorieResponse creer(CategorieRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    public CategorieResponse modifier(Long id, CategorieRequest request) {
        Categorie entity = charger(id);
        mapper.update(entity, request);
        return mapper.toResponse(entity);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // fait remonter immédiatement une violation d'intégrité (409)
    }

    private Categorie charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }
}
