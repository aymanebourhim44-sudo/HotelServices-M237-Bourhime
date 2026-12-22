package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Vérifie si une chambre est disponible pour une demande donnée.
     *
     * @param chambre chambre à vérifier
     * @param demande demande de séjour
     * @param reservations liste des réservations existantes
     * @return true si la chambre est disponible, sinon false
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeEtChambreValides(chambre, demande)) {
            return false;
        }
        return !aUnConflit(chambre, demande, reservations);
    }

    private boolean demandeEtChambreValides(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null) {
            return false;
        }
        if (!demande.datesValides()) {
            return false;
        }
        return capaciteSuffisante(chambre, demande);
    }

    private boolean capaciteSuffisante(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean aUnConflit(Chambre chambre, Demande demande,
                               List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }
        return false;
    }
}