
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        // Act
        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01"
        );

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        // Assert
        assertAll(
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertEquals(1,
                        reservationService.getReservations().size()),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01"
        );

        assertNotNull(r1);

        Reservation refus = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        assertNull(refus);

        reservationService.annuler(r1.getId(), "C01", false);

        // Act
        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        // Assert
        assertAll(
                () -> assertNotNull(r2),
                () -> assertEquals(3, notif.getNotifications().size()),
                () -> assertEquals("C02", r2.getIdClient())
        );
    }

    @Test
    void consultationClient_etReception_respectentLesDroits() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        Demande demande1 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demande2 = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        Demande demande3 = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 15),
                2
        );

        Reservation r1 = reservationService.reserver(
                ch101, demande1, "C01"
        );

        Reservation r2 = reservationService.reserver(
                ch102, demande2, "C01"
        );

        Reservation r3 = reservationService.reserver(
                ch101, demande3, "C02"
        );

        // Act
        Reservation c01r1 =
                reservationService.consulter(r1.getId(), "C01", false);

        Reservation c01r2 =
                reservationService.consulter(r2.getId(), "C01", false);

        Reservation c02r1 =
                reservationService.consulter(r1.getId(), "C02", false);

        Reservation reception =
                reservationService.consulter(r3.getId(), "REC01", true);

        // Assert
        assertAll(
                () -> assertNotNull(c01r1),
                () -> assertNotNull(c01r2),
                () -> assertNull(c02r1),
                () -> assertNotNull(reception),
                () -> assertEquals(3,
                        reservationService.getReservations().size()),
                () -> assertNotNull(r3)
        );
    }
}
