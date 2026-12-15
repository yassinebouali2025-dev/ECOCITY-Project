package khobzetna.modele;

/** Contrat : un élément qui peut être valorisé (éco-points et impact CO2). */
public interface Valorisable {
    int calculerEcoPoints();

    double calculerImpactCO2();
}
