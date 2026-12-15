package khobzetna.modele;

/** Pain rassis, sans moisissure : destiné à un éleveur (complément de fourrage). */
public class LotPainSec extends LotPain {
    public static final int ECO_POINTS_PAR_KG = 6;
    public static final double FACTEUR_CO2 = 0.8;

    private int joursDepuisCuisson;

    public LotPainSec(Donateur donateur, double poidsKg, int joursDepuisCuisson) {
        super(donateur, poidsKg);
        if (joursDepuisCuisson < 0) throw new IllegalArgumentException("Le nombre de jours ne peut pas être négatif");
        this.joursDepuisCuisson = joursDepuisCuisson;
    }

    public int getJoursDepuisCuisson() { return joursDepuisCuisson; }

    @Override
    public Filiere determinerDestination() { return Filiere.ELEVEUR; }

    @Override
    public double calculerImpactCO2() { return getPoidsKg() * FACTEUR_CO2; }

    @Override
    public int calculerEcoPoints() { return (int) Math.round(getPoidsKg() * ECO_POINTS_PAR_KG); }

    @Override
    public String getEtat() { return "Sec"; }

    @Override
    public String getDetail() { return joursDepuisCuisson + " jour(s) depuis la cuisson"; }
}
