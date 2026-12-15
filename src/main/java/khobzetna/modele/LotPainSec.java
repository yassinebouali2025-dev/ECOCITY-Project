package khobzetna.modele;

/** Pain sec (rassis, sans moisissure) -> Éleveur, 6 éco-points par kg. */
public class LotPainSec extends LotPain {

    public static final int POINTS_PAR_KG = 6;
    /** kg de CO2 évités par kg de pain. VALEUR PROVISOIRE : à valider avec l'équipe (RG9). */
    public static final double FACTEUR_CO2 = 0.6;

    private int joursDepuisCuisson;

    public LotPainSec(Donateur donateur, double poidsKg, int joursDepuisCuisson) {
        super(donateur, poidsKg);
        setJoursDepuisCuisson(joursDepuisCuisson);
    }

    @Override
    public Filiere determinerDestination() {
        return Filiere.ELEVEUR;
    }

    @Override
    public int calculerEcoPoints() {
        return (int) Math.round(getPoidsKg() * POINTS_PAR_KG);
    }

    @Override
    public double calculerImpactCO2() {
        return getPoidsKg() * FACTEUR_CO2;
    }

    public int getJoursDepuisCuisson() {
        return joursDepuisCuisson;
    }

    public final void setJoursDepuisCuisson(int joursDepuisCuisson) {
        if (joursDepuisCuisson < 0) {
            throw new IllegalArgumentException(
                    "Le nombre de jours depuis la cuisson ne peut pas être négatif.");
        }
        this.joursDepuisCuisson = joursDepuisCuisson;
    }
}
