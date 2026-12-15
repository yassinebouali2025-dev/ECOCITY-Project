package khobzetna.modele;

import java.util.ArrayList;
import java.util.List;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public abstract class Donateur extends Utilisateur {
    private int ecoPoints;
    private final List<LotPain> lotsDeclares = new ArrayList<>();

    protected Donateur(String nom, Zone zone) { super(nom, zone); }

    public void declarerLot(LotPain lot) { lotsDeclares.add(lot); }

    public void ajouterPoints(int points) {
        if (points < 0) throw new IllegalArgumentException("Points négatifs interdits.");
        ecoPoints += points;
    }

    public int getEcoPoints() { return ecoPoints; }
    public List<LotPain> getLotsDeclares() { return lotsDeclares; }
}
