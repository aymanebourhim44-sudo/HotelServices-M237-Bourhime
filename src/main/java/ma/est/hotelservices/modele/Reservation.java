package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /**
     * Crée une nouvelle réservation confirmée.
     *
     * @param id identifiant unique de la réservation
     * @param idClient identifiant du client
     * @param numeroChambre numéro de la chambre réservée
     * @param arrivee date d'arrivée
     * @param depart date de départ
     */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /**
     * Retourne l'identifiant de la réservation.
     *
     * @return l'identifiant
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne l'identifiant du client.
     *
     * @return l'identifiant du client
     */
    public String getIdClient() {
        return idClient;
    }

    /**
     * Retourne le numéro de la chambre réservée.
     *
     * @return le numéro de la chambre
     */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /**
     * Retourne la date d'arrivée.
     *
     * @return la date d'arrivée
     */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /**
     * Retourne la date de départ.
     *
     * @return la date de départ
     */
    public LocalDate getDepart() {
        return depart;
    }

    /**
     * Retourne le statut actuel de la réservation.
     *
     * @return le statut de la réservation
     */
    public StatutReservation getStatut() {
        return statut;
    }

    /** Annule la réservation. */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /**
     * Vérifie si la réservation appartient au client donné.
     *
     * @param idClient identifiant du client à vérifier
     * @return true si la réservation appartient à ce client, sinon false
     */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /**
     * Vérifie si les dates de la réservation chevauchent une demande.
     *
     * @param demande demande de séjour à comparer
     * @return true si les séjours se chevauchent, sinon false
     */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /**
     * Vérifie si la réservation entre en conflit avec une chambre et une demande.
     *
     * @param chambre chambre concernée
     * @param demande demande de séjour
     * @return true s'il y a conflit, sinon false
     */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}