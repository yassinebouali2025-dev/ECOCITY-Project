package khobzetna.modele;

/** Contrat : tout objet pouvant recevoir une notification. */
public interface Notifiable {
    void recevoirNotification(String message);
}
