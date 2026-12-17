package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.isims.location.dao.OptionRepository;
import tn.isims.location.dto.request.OptionChoixRequest;
import tn.isims.location.exception.BusinessException;
import tn.isims.location.exception.ResourceNotFoundException;
import tn.isims.location.service.interfaces.OptionQuantite;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class OptionResolver {
    private final OptionRepository optionRepository;

    public List<OptionQuantite> resoudre(List<OptionChoixRequest> choix) {
        if (choix == null || choix.isEmpty()) return List.of();
        Set<Long> vus = new HashSet<>();
        return choix.stream().map(c -> {
            if (!vus.add(c.optionId())) {
                throw new BusinessException("OPTION_DOUBLON", "L'option " + c.optionId() + " est sélectionnée deux fois");
            }
            return new OptionQuantite(optionRepository.findById(c.optionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Option", c.optionId())), c.quantite());
        }).toList();
    }
}
