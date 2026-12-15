package khobzetna.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Utilisateur qui déclare des lots de pain (Boulangerie ou Ménage). */
public abstract class Donateur extends Utilisateur {
    private int ecoPoints;
    private final List<LotPain> lots = new ArrayList<>();

    protected Donateur(String nom, String email, String motDePasse, String telephone, Zone zone) {
        super(nom, email, motDePasse, telephone, zone);
    }

    /** Rattache un lot au donateur (le lot doit lui appartenir). */
    public void declarerLot(LotPain lot) {
        if (lot == null) throw new IllegalArgumentException("Lot invalide");
        if (lot.getDonateur() != this) throw new IllegalArgumentException("Ce lot appartient à un autre donateur");
        if (!lots.contains(lot)) lots.add(lot);
    }

    public void ajouterPoints(int points) {
        if (points < 0) throw new IllegalArgumentException("Les points ajoutés ne peuvent pas être négatifs");
        ecoPoints += points;
    }

    public int getEcoPoints() { return ecoPoints; }

    public List<LotPain> getLots() { return Collections.unmodifiableList(lots); }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nÉco-points : " + ecoPoints + "\nLots déclarés : " + lots.size();
    }
}
