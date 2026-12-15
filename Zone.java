package modele;

import java.util.Objects;

/**
 * Représente une zone géographique de KHOBZETNA.
 */
public class Zone {

    private String nom;
    private String gouvernorat;

    // Constructeur
    public Zone(String nom, String gouvernorat) {
        setNom(nom);
        setGouvernorat(gouvernorat);
    }

    // Getter et setter du nom
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la zone est obligatoire.");
        }
        this.nom = nom.trim();
    }

    // Getter et setter du gouvernorat
    public String getGouvernorat() {
        return gouvernorat;
    }

    public void setGouvernorat(String gouvernorat) {
        if (gouvernorat == null || gouvernorat.trim().isEmpty()) {
            throw new IllegalArgumentException("Le gouvernorat est obligatoire.");
        }
        this.gouvernorat = gouvernorat.trim();
    }

    /**
     * Vérifie si deux zones correspondent au même nom et au même gouvernorat.
     */
    public boolean estMemeZone(Zone z) {
        if (z == null) {
            return false;
        }

        return this.nom.equalsIgnoreCase(z.nom)
                && this.gouvernorat.equalsIgnoreCase(z.gouvernorat);
    }

    @Override
    public String toString() {
        return nom + " - " + gouvernorat;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Zone)) return false;

        Zone autre = (Zone) obj;
        return estMemeZone(autre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                nom.toLowerCase(),
                gouvernorat.toLowerCase()
        );
    }
}
