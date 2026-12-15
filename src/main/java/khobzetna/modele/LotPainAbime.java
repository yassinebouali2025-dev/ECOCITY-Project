package khobzetna.modele;

/** Pain abîmé (moisi ou impropre) -> Composteur, 3 éco-points par kg. */
public class LotPainAbime extends LotPain {

    public static final int POINTS_PAR_KG = 3;
    /** kg de CO2 évités par kg de pain. VALEUR PROVISOIRE : à valider avec l'équipe (RG9). */
    public static final double FACTEUR_CO2 = 0.2;

    private boolean presenceMoisissure;

    public LotPainAbime(Donateur donateur, double poidsKg, boolean presenceMoisissure) {
        super(donateur, poidsKg);
        this.presenceMoisissure = presenceMoisissure;
    }

    @Override
    public Filiere determinerDestination() {
        return Filiere.COMPOSTEUR;
    }

    @Override
    public int calculerEcoPoints() {
        return (int) Math.round(getPoidsKg() * POINTS_PAR_KG);
    }

    @Override
    public double calculerImpactCO2() {
        return getPoidsKg() * FACTEUR_CO2;
    }

    public boolean isPresenceMoisissure() {
        return presenceMoisissure;
    }

    public void setPresenceMoisissure(boolean presenceMoisissure) {
        this.presenceMoisissure = presenceMoisissure;
    }
}
