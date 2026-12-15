package khobzetna.modele;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Pain frais (invendu du jour) -> Association, 10 éco-points par kg. */
public class LotPainFrais extends LotPain {

    public static final int POINTS_PAR_KG = 10;
    /** Heures avant expiration d'un lot non réservé (RG7). */
    public static final long HEURES_AVANT_EXPIRATION = 24;
    /** kg de CO2 évités par kg de pain. VALEUR PROVISOIRE : à valider avec l'équipe (RG9). */
    public static final double FACTEUR_CO2 = 1.0;

    private LocalTime heureCuisson;

    public LotPainFrais(Donateur donateur, double poidsKg, LocalTime heureCuisson) {
        super(donateur, poidsKg);
        setHeureCuisson(heureCuisson);
    }

    @Override
    public Filiere determinerDestination() {
        return Filiere.ASSOCIATION;
    }

    @Override
    public int calculerEcoPoints() {
        return (int) Math.round(getPoidsKg() * POINTS_PAR_KG);   // RG6 : arrondi à l'entier
    }

    @Override
    public double calculerImpactCO2() {
        return getPoidsKg() * FACTEUR_CO2;                       // RG9
    }

    /** RG7 : frais + toujours DISPONIBLE + plus de 24 h depuis la déclaration. */
    @Override
    public boolean doitExpirer(LocalDateTime maintenant) {
        return getStatut() == StatutLot.DISPONIBLE
                && Duration.between(getDateDeclaration(), maintenant)
                           .compareTo(Duration.ofHours(HEURES_AVANT_EXPIRATION)) > 0;
    }

    public LocalTime getHeureCuisson() {
        return heureCuisson;
    }

    public final void setHeureCuisson(LocalTime heureCuisson) {
        if (heureCuisson == null) {
            throw new IllegalArgumentException("L'heure de cuisson est obligatoire.");
        }
        this.heureCuisson = heureCuisson;
    }
}
