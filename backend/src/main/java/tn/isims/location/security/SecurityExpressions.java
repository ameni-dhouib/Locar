package tn.isims.location.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.isims.location.dao.ContratRepository;
import tn.isims.location.dao.ReservationRepository;

import java.util.Objects;

/**
 * Expressions personnalisées utilisées dans @PreAuthorize, ex. :
 * {@code @PreAuthorize("@sec.peutLireReservation(#id, authentication)")}.
 * Un client n'accède jamais aux réservations d'un autre client, un agent n'agit que sur son agence.
 */
@Component("sec")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SecurityExpressions {
    private final ReservationRepository reservationRepository;
    private final ContratRepository contratRepository;

    private static UserPrincipal user(Authentication auth) {
        return auth != null && auth.getPrincipal() instanceof UserPrincipal p ? p : null;
    }

    /** Le client connecté est-il le client {clientId} ? */
    public boolean estLeClient(Long clientId, Authentication auth) {
        UserPrincipal u = user(auth);
        return u != null && u.hasRole("CLIENT") && clientId != null && clientId.equals(u.getClientId());
    }

    /** L'agent connecté appartient-il à l'agence de départ ou de retour de la réservation ? */
    public boolean estAgentDeLaReservation(Long reservationId, Authentication auth) {
        UserPrincipal u = user(auth);
        if (u == null || !u.hasRole("AGENT") || u.getAgenceId() == null) return false;
        Long dep = reservationRepository.findAgenceDepartId(reservationId).orElse(null);
        Long ret = reservationRepository.findAgenceRetourId(reservationId).orElse(null);
        return Objects.equals(dep, u.getAgenceId()) || Objects.equals(ret, u.getAgenceId());
    }

    public boolean estProprietaireReservation(Long reservationId, Authentication auth) {
        UserPrincipal u = user(auth);
        if (u == null || !u.hasRole("CLIENT") || u.getClientId() == null) return false;
        return reservationRepository.findClientId(reservationId).map(u.getClientId()::equals).orElse(false);
    }

    /** Lecture : ADMIN et GESTIONNAIRE_FLOTTE (toutes), AGENT (son agence), CLIENT (les siennes). */
    public boolean peutLireReservation(Long reservationId, Authentication auth) {
        UserPrincipal u = user(auth);
        if (u == null) return false;
        if (u.hasRole("ADMIN") || u.hasRole("GESTIONNAIRE_FLOTTE")) return true;
        return estAgentDeLaReservation(reservationId, auth) || estProprietaireReservation(reservationId, auth);
    }

    /** Modification (annulation, acompte) : ADMIN, AGENT (son agence), CLIENT (les siennes). */
    public boolean peutModifierReservation(Long reservationId, Authentication auth) {
        UserPrincipal u = user(auth);
        if (u == null) return false;
        if (u.hasRole("ADMIN")) return true;
        return estAgentDeLaReservation(reservationId, auth) || estProprietaireReservation(reservationId, auth);
    }

    /** Paiements : ADMIN, AGENT (son agence), CLIENT (lecture des siens). Le gestionnaire de flotte n'y a pas accès. */
    public boolean peutLirePaiements(Long reservationId, Authentication auth) {
        UserPrincipal u = user(auth);
        if (u == null) return false;
        if (u.hasRole("ADMIN")) return true;
        return estAgentDeLaReservation(reservationId, auth) || estProprietaireReservation(reservationId, auth);
    }

    public boolean peutLireContrat(Long contratId, Authentication auth) {
        return contratRepository.findReservationId(contratId)
                .map(rid -> peutLireReservation(rid, auth)).orElse(false);
    }

    public boolean estAgentDuContrat(Long contratId, Authentication auth) {
        return contratRepository.findReservationId(contratId)
                .map(rid -> estAgentDeLaReservation(rid, auth)).orElse(false);
    }
}
