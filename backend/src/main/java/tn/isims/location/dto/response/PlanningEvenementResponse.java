package tn.isims.location.dto.response;

import java.time.LocalDateTime;

/** Barre du diagramme de Gantt : type = RESERVATION ou MAINTENANCE. */
public record PlanningEvenementResponse(String type, Long id, LocalDateTime debut, LocalDateTime fin,
                                        String statut, String libelle) {
}
