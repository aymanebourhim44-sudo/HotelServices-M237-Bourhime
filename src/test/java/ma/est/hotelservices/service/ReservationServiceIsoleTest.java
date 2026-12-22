
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceIsoleTest {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
    }

    @Test
    void reservationReussie_declencheUneNotification() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(true);

        // Act
        Reservation r = reservationService.reserver(ch101, demande, "C01");

        // Assert
        assertNotNull(r);
        assertEquals(1, reservationService.getReservations().size());

        verify(mockNotif, times(1))
                .simuler(eq("C01"), anyString());
    }

    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(false);

        // Act
        Reservation r = reservationService.reserver(ch101, demande, "C01");

        // Assert
        assertNull(r);
        assertTrue(reservationService.getReservations().isEmpty());

        verify(mockNotif, never())
                .simuler(anyString(), anyString());
    }

    @Test
    void annulationReussie_declencheNotificationAnnulation() {

        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12),
                2
        );

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(true);

        Reservation r = reservationService.reserver(ch101, demande, "C01");

        assertNotNull(r);

        // Act
        boolean resultat = reservationService.annuler(
                r.getId(), "C01", false
        );

        // Assert
        assertTrue(resultat);

        verify(mockNotif, times(2))
                .simuler(eq("C01"), anyString());

        verify(mockNotif)
                .simuler(eq("C01"), contains("annulée"));
    }
}
