package tn.isims.location.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.isims.location.dto.request.MaintenanceRequest;
import tn.isims.location.dto.response.MaintenanceResponse;

public interface MaintenanceService {
    Page<MaintenanceResponse> lister(Pageable pageable);

    MaintenanceResponse trouver(Long id);

    MaintenanceResponse creer(MaintenanceRequest request);

    MaintenanceResponse modifier(Long id, MaintenanceRequest request);

    MaintenanceResponse terminer(Long id);

    void supprimer(Long id);
}
