package khobzetna.modele;

/** Cycle de vie d'un lot : DISPONIBLE -> RESERVE -> COLLECTE (ou EXPIRE). */
public enum StatutLot {
    DISPONIBLE("Disponible"),
    RESERVE("Réservé"),
    COLLECTE("Collecté"),
    EXPIRE("Expiré");

    private final String libelle;

    StatutLot(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    @Override
    public String toString() { return libelle; }
}
