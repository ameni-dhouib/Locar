package tn.isims.location.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tn.isims.location.entities.Reservation;
import tn.isims.location.service.interfaces.NotificationService;

import java.time.format.DateTimeFormatter;

/**
 * Envoi des e-mails (Spring Boot Mail). Si app.mail.enabled=false, le message est seulement journalisé.
 * Une erreur d'envoi ne fait jamais échouer l'opération métier.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private final ObjectProvider<JavaMailSender> mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.mail.from:noreply@location.tn}")
    private String from;

    @Override
    public void confirmationReservation(Reservation r) {
        envoyer(r.getClient().getEmail(), "Confirmation de votre réservation n° " + r.getId(),
                "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                        + "Votre réservation n° " + r.getId() + " a bien été enregistrée :\n"
                        + "- Véhicule : " + r.getVehicule().getMarque() + " " + r.getVehicule().getModele() + "\n"
                        + "- Du " + r.getDateDebut().format(F) + " au " + r.getDateFin().format(F) + "\n"
                        + "- Agence de départ : " + r.getAgenceDepart().getNom() + "\n"
                        + "- Montant estimé : " + r.getMontantEstime() + " €\n\n"
                        + "Elle sera confirmée après le paiement de l'acompte de 30 %.\n\nÀ bientôt !");
    }

    @Override
    public void rappelDepart(Reservation r) {
        envoyer(r.getClient().getEmail(), "Rappel : votre location commence demain",
                "Bonjour " + r.getClient().getPrenom() + ",\n\nVotre location (réservation n° " + r.getId()
                        + ") commence demain, le " + r.getDateDebut().format(F) + ", à l'agence "
                        + r.getAgenceDepart().getNom() + ".\nPensez à votre permis de conduire.\n");
    }

    @Override
    public void rappelRetour(Reservation r) {
        envoyer(r.getClient().getEmail(), "Rappel : retour de votre véhicule demain",
                "Bonjour " + r.getClient().getPrenom() + ",\n\nLe retour du véhicule (réservation n° " + r.getId()
                        + ") est prévu demain, le " + r.getDateFin().format(F) + ", à l'agence "
                        + r.getAgenceRetour().getNom() + ".\nTout jour de retard entamé est facturé 1,5 × le tarif journalier.\n");
    }

    private void envoyer(String to, String sujet, String texte) {
        if (!enabled) {
            log.info("[MAIL désactivé] À: {} | Sujet: {}\n{}", to, sujet, texte);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(sujet);
            msg.setText(texte);
            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender != null) sender.send(msg);
        } catch (Exception e) {
            log.warn("Échec d'envoi de l'e-mail à {} : {}", to, e.getMessage());
        }
    }
}
