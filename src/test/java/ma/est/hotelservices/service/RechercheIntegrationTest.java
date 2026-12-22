
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);

        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande reservationDemande = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        reservationService.reserver(
                ch101, reservationDemande, "C01"
        );

        Demande demande2 = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        Demande demande3 = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                3
        );

        // Act
        List<Chambre> resultat2 = recherche.rechercher(
                catalogue,
                demande2,
                reservationService.getReservations(),
                dispo
        );

        List<Chambre> resultat3 = recherche.rechercher(
                catalogue,
                demande3,
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertAll(
                () -> assertEquals(2, resultat2.size()),
                () -> assertTrue(resultat2.contains(ch102)),
                () -> assertTrue(resultat2.contains(ch103)),
                () -> assertFalse(resultat2.contains(ch101)),

                () -> assertEquals(1, resultat3.size()),
                () -> assertTrue(resultat3.contains(ch102))
        );
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);

        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande demande = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        Reservation r = reservationService.reserver(
                ch101, demande, "C01"
        );

        assertNotNull(r);

        // Act
        boolean annulee = reservationService.annuler(
                r.getId(), "C01", false
        );

        List<Chambre> resultat = recherche.rechercher(
                catalogue,
                new Demande(
                        LocalDate.of(2027, 8, 2),
                        LocalDate.of(2027, 8, 4),
                        2
                ),
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertAll(
                () -> assertTrue(annulee),
                () -> assertEquals(3, resultat.size()),
                () -> assertTrue(resultat.contains(ch101)),
                () -> assertTrue(resultat.contains(ch102)),
                () -> assertTrue(resultat.contains(ch103))
        );
    }
}
