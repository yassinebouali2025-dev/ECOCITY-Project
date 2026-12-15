package khobzetna.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LotPainTest {

    private Donateur donateur;

    @BeforeEach
    void preparer() {
        donateur = new Menage("Famille Test", new Zone("Tunis", "Tunis"));
    }

    // ---- déclaration des 3 types ----

    @Test
    void lotFrais_destinationAssociation_10PointsParKg() {
        LotPain lot = new LotPainFrais(donateur, 2.5, LocalTime.of(6, 30));
        assertEquals(Filiere.ASSOCIATION, lot.determinerDestination());
        assertEquals(25, lot.calculerEcoPoints());
        assertEquals(StatutLot.DISPONIBLE, lot.getStatut());
        assertNotNull(lot.getDateDeclaration());
        assertSame(donateur, lot.getDonateur());
    }

    @Test
    void lotSec_destinationEleveur_6PointsParKg() {
        LotPain lot = new LotPainSec(donateur, 3, 4);
        assertEquals(Filiere.ELEVEUR, lot.determinerDestination());
        assertEquals(18, lot.calculerEcoPoints());
    }

    @Test
    void lotAbime_destinationComposteur_3PointsParKg() {
        LotPain lot = new LotPainAbime(donateur, 4, true);
        assertEquals(Filiere.COMPOSTEUR, lot.determinerDestination());
        assertEquals(12, lot.calculerEcoPoints());
    }

    @Test
    void ecoPoints_arrondisALEntier() {
        // 1,25 kg x 10 = 12,5 -> 13 (RG6)
        assertEquals(13, new LotPainFrais(donateur, 1.25, LocalTime.NOON).calculerEcoPoints());
        // 0,4 kg x 3 = 1,2 -> 1
        assertEquals(1, new LotPainAbime(donateur, 0.4, false).calculerEcoPoints());
    }

    @Test
    void impactCO2_estPoidsFoisFacteurDuType() {
        assertEquals(2 * LotPainFrais.FACTEUR_CO2,
                new LotPainFrais(donateur, 2, LocalTime.NOON).calculerImpactCO2(), 1e-9);
        assertEquals(2 * LotPainSec.FACTEUR_CO2,
                new LotPainSec(donateur, 2, 1).calculerImpactCO2(), 1e-9);
        assertEquals(2 * LotPainAbime.FACTEUR_CO2,
                new LotPainAbime(donateur, 2, false).calculerImpactCO2(), 1e-9);
    }

    // ---- RG1 : poids strictement positif ----

    @Test
    void poidsNegatif_leveIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(donateur, -1, 2));
    }

    @Test
    void poidsZero_leveIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new LotPainFrais(donateur, 0, LocalTime.NOON));
        assertThrows(IllegalArgumentException.class, () -> new LotPainAbime(donateur, 0, false));
    }

    @Test
    void poidsNaNOuInfini_refuses() {
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(donateur, Double.NaN, 2));
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(donateur, Double.POSITIVE_INFINITY, 2));
    }

    @Test
    void setPoidsKg_invalide_conserveLAncienPoids() {
        LotPain lot = new LotPainSec(donateur, 2, 1);
        assertThrows(IllegalArgumentException.class, () -> lot.setPoidsKg(-5));
        assertEquals(2, lot.getPoidsKg(), 1e-9);
        lot.setPoidsKg(7);
        assertEquals(7, lot.getPoidsKg(), 1e-9);
    }

    // ---- autres validations ----

    @Test
    void donateurNull_ouAttributSpecifiqueInvalide_refuses() {
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(null, 2, 1));
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(donateur, 2, -1));
        assertThrows(IllegalArgumentException.class, () -> new LotPainFrais(donateur, 2, null));
    }

    // ---- RG4 : un seul receveur ----

    @Test
    void reserver_uneSeuleFois() {
        LotPain lot = new LotPainSec(donateur, 2, 1);
        lot.reserver();
        assertEquals(StatutLot.RESERVE, lot.getStatut());
        assertThrows(IllegalStateException.class, lot::reserver);
    }

    // ---- polymorphisme + interface ----

    @Test
    void polymorphisme_memeCodePourTousLesTypes() {
        List<LotPain> lots = List.of(
                new LotPainFrais(donateur, 1, LocalTime.NOON),
                new LotPainSec(donateur, 1, 2),
                new LotPainAbime(donateur, 1, true));
        int total = 0;
        for (LotPain l : lots) {
            total += l.calculerEcoPoints();      // 10 + 6 + 3
        }
        assertEquals(19, total);
        Valorisable v = lots.get(1);             // un lot EST un Valorisable
        assertEquals(6, v.calculerEcoPoints());
    }
}
