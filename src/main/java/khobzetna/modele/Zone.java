package khobzetna.modele;

/** Zone géographique (ville + gouvernorat) servant à mettre en relation donateurs et receveurs. */
public class Zone {
    private final String nom;
    private final String gouvernorat;

    public Zone(String nom, String gouvernorat) {
        if (nom == null || nom.isBlank() || gouvernorat == null || gouvernorat.isBlank()) {
            throw new IllegalArgumentException("Le nom et le gouvernorat de la zone sont obligatoires");
        }
        this.nom = nom.trim();
        this.gouvernorat = gouvernorat.trim();
    }

    public String getNom() { return nom; }

    public String getGouvernorat() { return gouvernorat; }

    public boolean estMemeZone(Zone z) {
        return z != null
                && nom.equalsIgnoreCase(z.nom)
                && gouvernorat.equalsIgnoreCase(z.gouvernorat);
    }

    @Override
    public String toString() { return nom + " (" + gouvernorat + ")"; }
}
