package khobzetna.modele;

/** Pain moisi ou impropre : destiné au compostage. */
public class LotPainAbime extends LotPain {
    public static final int ECO_POINTS_PAR_KG = 3;
    public static final double FACTEUR_CO2 = 0.4;

    private boolean presenceMoisissure;

    public LotPainAbime(Donateur donateur, double poidsKg, boolean presenceMoisissure) {
        super(donateur, poidsKg);
        this.presenceMoisissure = presenceMoisissure;
    }

    public boolean isPresenceMoisissure() { return presenceMoisissure; }

    @Override
    public Filiere determinerDestination() { return Filiere.COMPOSTEUR; }

    @Override
    public double calculerImpactCO2() { return getPoidsKg() * FACTEUR_CO2; }

    @Override
    public int calculerEcoPoints() { return (int) Math.round(getPoidsKg() * ECO_POINTS_PAR_KG); }

    @Override
    public String getEtat() { return "Abîmé"; }

    @Override
    public String getDetail() { return presenceMoisissure ? "Moisissure présente" : "Impropre (sans moisissure)"; }
}
