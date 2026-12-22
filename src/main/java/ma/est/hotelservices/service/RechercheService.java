package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Recherche les chambres disponibles correspondant à une demande.
     *
     * @param chambres liste des chambres disponibles dans l'hôtel
     * @param demande demande de séjour à satisfaire
     * @param reservations liste des réservations existantes
     * @param disponibiliteService service vérifiant la disponibilité
     * @return liste des chambres compatibles avec la demande
     */
    public List<Chambre> rechercher(
            List<Chambre> chambres,
            Demande demande,
            List<Reservation> reservations,
            DisponibiliteService disponibiliteService) {

        List<Chambre> resultat = new ArrayList<>();

        if (chambres == null || disponibiliteService == null) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(
                    chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }

        return resultat;
    }

    /**
     * Convertit un texte en capacité entière.
     *
     * @param texte représentation textuelle de la capacité
     * @return la capacité convertie, ou 0 si le texte est invalide
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}