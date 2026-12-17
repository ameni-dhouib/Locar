package tn.isims.location.exception;

import org.springframework.http.HttpStatus;
import tn.isims.location.entities.enums.StatutReservation;

/** R5 : transition de statut invalide. */
public class InvalidTransitionException extends BusinessException {
    public InvalidTransitionException(StatutReservation de, StatutReservation vers) {
        super("TRANSITION_INVALIDE",
                "Transition de statut invalide : " + de + " -> " + vers, HttpStatus.CONFLICT);
    }
}
