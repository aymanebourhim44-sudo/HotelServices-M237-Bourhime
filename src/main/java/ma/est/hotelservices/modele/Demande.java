package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    /**
     * Crée une nouvelle demande de séjour.
     *
     * @param arrivee date d'arrivée souhaitée
     * @param depart date de départ souhaitée
     * @param nombrePersonnes nombre de personnes pour le séjour
     */
    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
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
     * Retourne le nombre de personnes demandé.
     *
     * @return le nombre de personnes
     */
    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /**
     * Vérifie que les dates de la demande sont renseignées et cohérentes.
     *
     * @return true si l'arrivée et le départ sont non nuls et arrivée avant départ
     */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}