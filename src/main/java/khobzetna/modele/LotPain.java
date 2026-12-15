package khobzetna.modele;

import java.time.LocalDateTime;

/**
 * Classe abstraite : un lot de pain déclaré par un donateur.
 * On ne crée jamais un "LotPain" directement, mais un LotPainFrais,
 * LotPainSec ou LotPainAbime (héritage).
 */
public abstract class LotPain implements Valorisable {

    // Encapsulation : tous les attributs sont privés
    private int idLot;
    private double poidsKg;
    private final LocalDateTime dateDeclaration;
    private StatutLot statut;
    private String photo;               // chemin de la photo, facultatif (peut être null)
    private final Donateur donateur;

    /**
     * Le constructeur passe par setPoidsKg() : la règle RG1 est donc
     * appliquée dès la création (impossible d'avoir un lot de poids invalide).
     */
    protected LotPain(Donateur donateur, double poidsKg) {
        if (donateur == null) {
            throw new IllegalArgumentException("Le donateur est obligatoire.");
        }
        this.donateur = donateur;
        setPoidsKg(poidsKg);
        this.dateDeclaration = LocalDateTime.now();
        this.statut = StatutLot.DISPONIBLE;   // postcondition du cas "Déclarer un lot"
    }

    // ---------- méthodes abstraites : chaque sous-classe a SA version ----------

    /** Filière vers laquelle le lot est orienté (RG2). */
    public abstract Filiere determinerDestination();

    @Override
    public abstract int calculerEcoPoints();

    @Override
    public abstract double calculerImpactCO2();

    // ---------- règle de gestion RG7 (redéfinie uniquement par le pain frais) ----------

    /**
     * Ce lot doit-il passer à EXPIRE à l'instant "maintenant" ?
     * Par défaut non : seul le pain frais expire (voir LotPainFrais).
     */
    public boolean doitExpirer(LocalDateTime maintenant) {
        return false;
    }

    // ---------- getters / setters ----------

    public int getIdLot() {
        return idLot;
    }

    /** Package-private : seul GestionnaireLots attribue l'identifiant. */
    void setIdLot(int idLot) {
        this.idLot = idLot;
    }

    public double getPoidsKg() {
        return poidsKg;
    }

    /** RG1 : le poids doit être strictement positif. */
    public final void setPoidsKg(double poidsKg) {
        // "!(p > 0)" refuse aussi NaN ; on refuse aussi l'infini.
        if (!(poidsKg > 0) || Double.isInfinite(poidsKg)) {
            throw new IllegalArgumentException(
                    "Poids invalide : il doit être strictement positif.");
        }
        this.poidsKg = poidsKg;
    }

    public LocalDateTime getDateDeclaration() {
        return dateDeclaration;
    }

    public StatutLot getStatut() {
        return statut;
    }

    public void setStatut(StatutLot statut) {
        if (statut == null) {
            throw new IllegalArgumentException("Le statut ne peut pas être null.");
        }
        this.statut = statut;
    }

    /**
     * RG4 : un lot ne peut être réservé que s'il est DISPONIBLE,
     * donc par un seul receveur à la fois.
     */
    public void reserver() {
        if (statut != StatutLot.DISPONIBLE) {
            throw new IllegalStateException(
                    "Ce lot n'est plus disponible (statut : " + statut + ").");
        }
        statut = StatutLot.RESERVE;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Donateur getDonateur() {
        return donateur;
    }
}
