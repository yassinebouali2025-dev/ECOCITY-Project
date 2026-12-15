package khobzetna.modele;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public class Zone {
    private final String nom;
    private final String gouvernorat;

    public Zone(String nom, String gouvernorat) {
        this.nom = nom;
        this.gouvernorat = gouvernorat;
    }

    public String getNom() { return nom; }
    public String getGouvernorat() { return gouvernorat; }

    public boolean estMemeZone(Zone z) {
        return z != null && nom.equalsIgnoreCase(z.nom)
                && gouvernorat.equalsIgnoreCase(z.gouvernorat);
    }
}
