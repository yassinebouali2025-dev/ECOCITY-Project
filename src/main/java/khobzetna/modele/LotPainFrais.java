package khobzetna.modele;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Invendu du jour : destiné à une association caritative. */
public class LotPainFrais extends LotPain {
    public static final int ECO_POINTS_PAR_KG = 10;
    public static final double FACTEUR_CO2 = 1.0;   // kg CO2 évité par kg de pain (estimation indicative, RG9)
    public static final long DUREE_EXPIRATION_HEURES = 24;

    private LocalTime heureCuisson;

    public LotPainFrais(Donateur donateur, double poidsKg, LocalTime heureCuisson) {
        super(donateur, poidsKg);
        if (heureCuisson == null) throw new IllegalArgumentException("L'heure de cuisson est obligatoire");
        this.heureCuisson = heureCuisson;
    }

    public LocalTime getHeureCuisson() { return heureCuisson; }

    @Override
    public Filiere determinerDestination() { return Filiere.ASSOCIATION; }

    @Override
    public double calculerImpactCO2() { return getPoidsKg() * FACTEUR_CO2; }

    @Override
    public int calculerEcoPoints() { return (int) Math.round(getPoidsKg() * ECO_POINTS_PAR_KG); }

    @Override
    public String getEtat() { return "Frais"; }

    @Override
    public String getDetail() { return "Cuit à " + heureCuisson; }

    /** RG7 : un lot frais encore DISPONIBLE 24 h après sa déclaration expire. */
    @Override
    public boolean estPerime(LocalDateTime maintenant) {
        return getStatut() == StatutLot.DISPONIBLE
                && Duration.between(getDateDeclaration(), maintenant).toHours() >= DUREE_EXPIRATION_HEURES;
    }
}
