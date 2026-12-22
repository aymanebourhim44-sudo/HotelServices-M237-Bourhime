package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une nouvelle notification.
     *
     * @param destinataire identifiant du destinataire
     * @param message contenu du message de notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /**
     * Retourne le destinataire de la notification.
     *
     * @return l'identifiant du destinataire
     */
    public String getDestinataire() {
        return destinataire;
    }

    /**
     * Retourne le message de la notification.
     *
     * @return le message
     */
    public String getMessage() {
        return message;
    }
}