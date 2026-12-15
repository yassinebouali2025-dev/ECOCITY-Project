package khobzetna.modele;

import java.util.ArrayList;
import java.util.List;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public abstract class Utilisateur implements Notifiable {
    private final String nom;
    private final Zone zone;
    private final List<String> notifications = new ArrayList<>();

    protected Utilisateur(String nom, Zone zone) {
        this.nom = nom;
        this.zone = zone;
    }

    public String getNom() { return nom; }
    public Zone getZone() { return zone; }
    public List<String> getNotifications() { return notifications; }
    public abstract String getRole();

    @Override
    public void recevoirNotification(String message) {
        notifications.add(message);
    }
}
