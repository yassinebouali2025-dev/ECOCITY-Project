package khobzetna.modele;

import java.time.LocalDateTime;

/** Lot de pain déclaré par un donateur (classe abstraite, spécialisée selon l'état du pain). */
public abstract class LotPain implements Valorisable {
    private static int compteur = 0;

    private final int idLot;
    private double poidsKg;
    private LocalDateTime dateDeclaration;
    private String photo;
    private StatutLot statut = StatutLot.DISPONIBLE;
    private final Donateur donateur;

    protected LotPain(Donateur donateur, double poidsKg) {
        if (donateur == null) throw new IllegalArgumentException("Le donateur est obligatoire");
        this.donateur = donateur;
        setPoidsKg(poidsKg);               // RG1 : lève IllegalArgumentException si <= 0
        this.dateDeclaration = LocalDateTime.now();
        this.idLot = ++compteur;
    }

    // ---------- Méthodes polymorphes ----------

    /** Filière de destination (RG2). */
    public abstract Filiere determinerDestination();

    /** Libellé de l'état du pain (Frais, Sec, Abîmé). */
    public abstract String getEtat();

    /** Information propre à chaque type de lot (heure de cuisson, jours, moisissure). */
    public abstract String getDetail();

    /** Un lot est-il périmé à l'instant donné ? Seul le pain frais expire (RG7). */
    public boolean estPerime(LocalDateTime maintenant) { return false; }

    // calculerEcoPoints() et calculerImpactCO2() sont héritées de Valorisable et redéfinies dans les sous-classes.

    // ---------- Encapsulation ----------

    public int getIdLot() { return idLot; }

    public double getPoidsKg() { return poidsKg; }

    public void setPoidsKg(double p) {
        if (Double.isNaN(p) || p <= 0) {
            throw new IllegalArgumentException("Poids invalide : il doit être strictement positif");
        }
        this.poidsKg = p;
    }

    public LocalDateTime getDateDeclaration() { return dateDeclaration; }

    /** Visibilité package : utilisée uniquement pour les tests (simuler le temps qui passe). */
    void setDateDeclaration(LocalDateTime date) { this.dateDeclaration = date; }

    public String getPhoto() { return photo; }

    public void setPhoto(String photo) { this.photo = photo; }

    public StatutLot getStatut() { return statut; }

    /** Visibilité package : seules Receveur, Collecte et GestionnaireLots font évoluer le statut. */
    void setStatut(StatutLot statut) { this.statut = statut; }

    public Donateur getDonateur() { return donateur; }

    @Override
    public String toString() {
        return "Lot #" + idLot + " (" + getEtat() + ", " + poidsKg + " kg)";
    }
}
