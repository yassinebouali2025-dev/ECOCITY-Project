package khobzetna.modele;

/** Filière de valorisation d'un lot de pain (destination). */
public enum Filiere {
    ASSOCIATION("Association"),
    ELEVEUR("Éleveur"),
    COMPOSTEUR("Composteur");

    private final String libelle;

    Filiere(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    @Override
    public String toString() { return libelle; }
}
