package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.CategorieRepository;
import tn.isims.location.dao.TarifSaisonnierRepository;
import tn.isims.location.dto.request.TarifSaisonnierRequest;
import tn.isims.location.dto.response.TarifSaisonnierResponse;
import tn.isims.location.entities.Categorie;
import tn.isims.location.entities.TarifSaisonnier;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.mapper.TarifSaisonnierMapper;
import tn.isims.location.service.interfaces.TarifSaisonnierService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class TarifSaisonnierServiceImpl implements TarifSaisonnierService {
    private final TarifSaisonnierRepository repository;
    private final CategorieRepository categorieRepository;
    private final TarifSaisonnierMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<TarifSaisonnierResponse> lister() {
        return mapper.toResponses(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public TarifSaisonnierResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public TarifSaisonnierResponse creer(TarifSaisonnierRequest req) {
        TarifSaisonnier t = mapper.toEntity(req);
        t.setCategories(categories(req.categorieIds()));
        return mapper.toResponse(repository.save(t));
    }

    @Override
    public TarifSaisonnierResponse modifier(Long id, TarifSaisonnierRequest req) {
        TarifSaisonnier t = charger(id);
        mapper.update(t, req);
        t.setCategories(categories(req.categorieIds()));
        return mapper.toResponse(t);
    }

    @Override
    public void supprimer(Long id) {
        repository.delete(charger(id));
    }

    private Set<Categorie> categories(Set<Long> ids) {
        Set<Categorie> res = new HashSet<>();
        for (Long id : ids) {
            res.add(categorieRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id)));
        }
        return res;
    }

    private TarifSaisonnier charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tarif saisonnier", id));
    }
}
