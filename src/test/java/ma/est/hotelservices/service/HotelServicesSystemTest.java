
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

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
    void parcoursCompletClientEtReception() {

        // Arrange
        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        // Act

        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        // 2. Réservation par C01
        Reservation r1 = reservationService.reserver(
                dispoAvant.get(0), sejour, "C01"
        );

        // 3. Tentative de réservation par C02
        Reservation r2 = reservationService.reserver(
                catalogue.get(0), sejour, "C02"
        );

        // 4. Annulation par la réception
        boolean annulee = reservationService.annuler(
                r1.getId(), "REC01", true
        );

        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        // Assert
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        List<Chambre> catalogue = List.of(ch101, ch102);

        Demande demandeInvalide = new Demande(
                LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10),
                4
        );

        Demande demandeValide = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14),
                4
        );

        // Act

        // 1. Recherche avec des dates invalides
        List<Chambre> resultatInvalide = recherche.rechercher(
                catalogue,
                demandeInvalide,
                reservationService.getReservations(),
                dispo
        );

        // 2. Recherche avec une demande corrigée
        List<Chambre> resultatValide = recherche.rechercher(
                catalogue,
                demandeValide,
                reservationService.getReservations(),
                dispo
        );

        // 3. Tentative sur une chambre trop petite
        Reservation refus = reservationService.reserver(
                ch101, demandeValide, "C03"
        );

        // 4. Réservation sur la chambre adaptée
        Reservation reussie = reservationService.reserver(
                ch102, demandeValide, "C03"
        );

        // Assert
        assertAll(
                () -> assertEquals(0, resultatInvalide.size()),
                () -> assertEquals(1, resultatValide.size()),
                () -> assertEquals("CH102",
                        resultatValide.get(0).getNumero()),
                () -> assertNull(refus),
                () -> assertNotNull(reussie),
                () -> assertEquals("CH102", reussie.getNumeroChambre()),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {

        // Arrange
        List<Chambre> catalogue = new ArrayList<>();

        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                    String.format("CH%03d", i), 2
            ));
        }

        Demande demande = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );

        // Créer 200 réservations actives sur les 200 premières chambres
        for (int i = 0; i < 200; i++) {
            Reservation r = reservationService.reserver(
                    catalogue.get(i), demande, "C" + (i + 1)
            );

            assertNotNull(r);
        }

        // Act
        List<Chambre> resultat = assertTimeout(
                Duration.ofMillis(100),
                () -> recherche.rechercher(
                        catalogue,
                        demande,
                        reservationService.getReservations(),
                        dispo
                )
        );

        // Assert
        assertEquals(300, resultat.size());
    }
}
