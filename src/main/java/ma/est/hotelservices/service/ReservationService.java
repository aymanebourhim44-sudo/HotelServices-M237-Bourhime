package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {

    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Initialise le service de réservation avec ses dépendances.
     *
     * @param disponibiliteService service de vérification de disponibilité
     * @param notificationService service de simulation des notifications
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Crée et enregistre une nouvelle réservation si la chambre est disponible.
     *
     * @param chambre chambre demandée
     * @param demande informations de la demande de séjour
     * @param idClient identifiant du client
     * @return la réservation créée, ou null si la chambre est indisponible
     * @throws IllegalArgumentException si l'identifiant du client est vide ou nul
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }

        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;

        Reservation reservation = new Reservation(
                id,
                idClient,
                chambre.getNumero(),
                demande.getArrivee(),
                demande.getDepart()
        );

        reservations.add(reservation);

        notificationService.simuler(
                idClient,
                "Réservation confirmée : " + id
        );

        return reservation;
    }

    /**
     * Consulte une réservation selon l'identifiant et les droits de l'acteur.
     *
     * @param idReservation identifiant de la réservation recherchée
     * @param idActeur identifiant de l'utilisateur demandant la consultation
     * @param reception true si l'acteur est la réception, sinon false
     * @return la réservation trouvée, ou null si introuvable ou non autorisée
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);

        if (reservation == null) {
            return null;
        }

        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }

        return reservation;
    }

    /**
     * Annule une réservation existante si l'acteur y est autorisé.
     *
     * @param idReservation identifiant de la réservation à annuler
     * @param idActeur identifiant de l'utilisateur demandant l'annulation
     * @param reception true si l'acteur est la réception, sinon false
     * @return true si l'annulation a réussi, sinon false
     */
    public boolean annuler(String idReservation, String idActeur,
                           boolean reception) {
        Reservation reservation = trouver(idReservation);

        if (reservation == null) {
            return false;
        }

        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();

        notificationService.simuler(
                idActeur,
                "Réservation annulée : " + idReservation
        );

        return true;
    }

    /**
     * Retourne la liste non modifiable des réservations enregistrées.
     *
     * @return liste des réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        if (idReservation == null || reservations.isEmpty()) {
            return null;
        }

        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }

        return null;
    }
}