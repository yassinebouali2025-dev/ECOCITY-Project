package khobzetna.modele;

/**
 * Contrat de tout objet qui peut être "valorisé" :
 * il rapporte des éco-points et permet d'estimer le CO2 évité.
 * Implémentée par LotPain (donc par ses trois sous-classes).
 */
public interface Valorisable {

    /** Éco-points gagnés par le donateur pour ce lot (entier). */
    int calculerEcoPoints();

    /** Estimation du CO2 évité, en kg (valeur indicative, RG9). */
    double calculerImpactCO2();
}
