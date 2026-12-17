package tn.isims.location.service.interfaces;

import tn.isims.location.dto.response.PlanningVehiculeResponse;

import java.time.LocalDate;
import java.util.List;

public interface PlanningService {
    /** Planning de la flotte (diagramme de Gantt) : réservations et maintenances par véhicule. */
    List<PlanningVehiculeResponse> planning(LocalDate du, LocalDate au, Long agenceId);
}
