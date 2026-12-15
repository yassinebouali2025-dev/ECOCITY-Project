package khobzetna.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Utilisateur qui réserve et collecte des lots (Association, Éleveur ou Composteur). */
public abstract class Receveur extends Utilisateur {
    private final List<Collecte> collectes = new ArrayList<>();

    protected Receveur(String nom, String email, String motDePasse, String telephone, Zone zone) {
        super(nom, email, motDePasse, telephone, zone);
    }

    /** Filière servie par ce receveur : redéfinie dans chaque sous-classe. */
    public abstract Filiere getFiliere();

    /**
     * Réserve un lot (RG3, RG4) : le lot doit être DISPONIBLE, de la bonne filière
     * et de la même zone que le receveur. Retourne la collecte créée.
     */
    public Collecte reserverLot(LotPain lot) {
        if (lot == null) throw new IllegalArgumentException("Lot invalide");
        if (lot.determinerDestination() != getFiliere()) {
            throw new IllegalStateException("Ce lot n'est pas destiné à votre filière");
        }
        if (!getZone().estMemeZone(lot.getDonateur().getZone())) {
            throw new IllegalStateException("Ce lot n'appartient pas à votre zone");
        }
        if (lot.getStatut() != StatutLot.DISPONIBLE) {
            throw new IllegalStateException("Ce lot n'est plus disponible");
        }
        lot.setStatut(StatutLot.RESERVE);
        Collecte c = new Collecte(lot, this);
        collectes.add(c);
        return c;
    }

    public List<Collecte> getCollectes() { return Collections.unmodifiableList(collectes); }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nFilière : " + getFiliere();
    }
}
