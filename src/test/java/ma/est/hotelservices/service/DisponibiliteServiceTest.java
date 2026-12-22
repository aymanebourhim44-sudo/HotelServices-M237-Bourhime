package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {

    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    // ===== TESTS EXISTANTS =====

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(
                chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(
                chambre, demande, List.of(reservation)));
    }

    // ===== NOUVEAUX TESTS : CAPACITE =====

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {

        boolean resultat = service.disponible(
                chambre,
                demande(8, 12, nbPersonnes),
                List.of()
        );

        assertFalse(resultat);
    }

    // ===== NOUVEAUX TESTS : DATES INVALIDES =====

    @Test
    void arriveeEgaleDepartDoitEtreRefusee() {
        assertFalse(service.disponible(
                chambre, demande(10, 10, 2), List.of()));
    }

    @Test
    void arriveeApresDepartDoitEtreRefusee() {
        assertFalse(service.disponible(
                chambre, demande(12, 10, 2), List.of()));
    }

    @Test
    void arriveeNullDoitEtreRefusee() {
        Demande d = new Demande(
                null,
                LocalDate.of(2027, 6, 10),
                2
        );

        assertFalse(service.disponible(chambre, d, List.of()));
    }

    @Test
    void departNullDoitEtreRefuse() {
        Demande d = new Demande(
                LocalDate.of(2027, 6, 8),
                null,
                2
        );

        assertFalse(service.disponible(chambre, d, List.of()));
    }

    // ===== NOUVEAUX TESTS : LIMITES DE RESERVATION =====

    @ParameterizedTest
    @CsvSource({
            "2, 5, true",
            "10, 12, true",
            "8, 12, false",
            "4, 11, false"
    })
    void bornesReservationDoiventEtreRespectees(
            int arrivee,
            int depart,
            boolean resultatAttendu) {

        Reservation reservation = reservation(5, 10);

        boolean resultat = service.disponible(
                chambre,
                demande(arrivee, depart, 2),
                List.of(reservation)
        );

        assertEquals(resultatAttendu, resultat);
    }

    // ===== NOUVEAU TEST : RESERVATIONS NULL =====

    @Test
    void reservationsNullNeDoitPasProvoquerException() {

        boolean resultat = service.disponible(
                chambre,
                demande(8, 12, 2),
                null
        );

        assertTrue(resultat);
    }

    // ===== METHODES UTILITAIRES =====

    private Demande demande(int jourArrivee, int jourDepart,
                            int personnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                personnes
        );
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation(
                "R01",
                "C01",
                "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart)
        );
    }
}


