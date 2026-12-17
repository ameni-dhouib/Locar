package tn.isims.location.service.interfaces;

import tn.isims.location.entities.Reservation;

public interface NotificationService {
    void confirmationReservation(Reservation reservation);

    void rappelDepart(Reservation reservation);

    void rappelRetour(Reservation reservation);
}
