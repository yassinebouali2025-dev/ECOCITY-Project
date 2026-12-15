package khobzetna.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GestionnaireLotsTest {

    private Zone tunis;
    private Zone sfax;
    private Menage menage;
    private Association assoTunis;
    private Eleveur eleveurTunis;
    private Eleveur eleveurSfax;
    private GestionnaireLots gestion;

    @BeforeEach
    void preparer() {
        tunis = new Zone("Tunis", "Tunis");
        sfax = new Zone("Sfax", "Sfax");
        menage = new Menage("Famille Test", tunis);
        assoTunis = new Association("Asso Tunis", tunis);
        eleveurTunis = new Eleveur("Eleveur Tunis", tunis);
        eleveurSfax = new Eleveur("Eleveur Sfax", sfax);
        gestion = new GestionnaireLots();
        gestion.ajouterReceveur(assoTunis);
        gestion.ajouterReceveur(eleveurTunis);
        gestion.ajouterReceveur(eleveurSfax);
    }

    // ---- enregistrement + notification (RG8) ----

    @Test
    void ajouterLot_attribueIdEtEnregistre() {
        LotPain a = new LotPainSec(menage, 2, 3);
        LotPain b = new LotPainSec(menage, 1, 1);
        gestion.ajouterLot(a);
        gestion.ajouterLot(b);
        assertEquals(1, a.getIdLot());
        assertEquals(2, b.getIdLot());
        assertEquals(2, gestion.getLots().size());
        assertEquals(StatutLot.DISPONIBLE, a.getStatut());
    }

    @Test
    void ajouterLot_notifieSeulementFiliereEtZoneDuDonateur() {
        int notifies = gestion.ajouterLot(new LotPainSec(menage, 2, 3));
        assertEquals(1, notifies);                                  // seul eleveurTunis
        assertEquals(1, eleveurTunis.getNotifications().size());
        assertTrue(eleveurSfax.getNotifications().isEmpty());       // autre zone
        assertTrue(assoTunis.getNotifications().isEmpty());         // autre filière
    }

    @Test
    void ajouterLot_aucunReceveurDansLaZone_retourneZero() {
        Menage menageSfaxSansComposteur = new Menage("Autre", sfax);
        int notifies = gestion.ajouterLot(new LotPainAbime(menageSfaxSansComposteur, 1, true));
        assertEquals(0, notifies);
        assertEquals(1, gestion.getLots().size());   // le lot reste enregistré
    }

    @Test
    void ajouterLot_nullOuDoublon_refuses() {
        LotPain lot = new LotPainSec(menage, 2, 3);
        gestion.ajouterLot(lot);
        assertThrows(IllegalArgumentException.class, () -> gestion.ajouterLot(lot));
        assertThrows(IllegalArgumentException.class, () -> gestion.ajouterLot(null));
    }

    // ---- RG3 : lots visibles par un receveur ----

    @Test
    void lotsDisponiblesPour_filtreFiliereZoneEtStatut() {
        LotPain sec = new LotPainSec(menage, 2, 3);
        LotPain frais = new LotPainFrais(menage, 2, LocalTime.NOON);
        LotPain secReserve = new LotPainSec(menage, 5, 1);
        gestion.ajouterLot(sec);
        gestion.ajouterLot(frais);
        gestion.ajouterLot(secReserve);
        secReserve.reserver();

        assertEquals(List.of(sec), gestion.lotsDisponiblesPour(eleveurTunis));
        assertEquals(List.of(frais), gestion.lotsDisponiblesPour(assoTunis));
        assertTrue(gestion.lotsDisponiblesPour(eleveurSfax).isEmpty());   // autre zone
    }

    // ---- RG7 : expiration ----

    @Test
    void verifierExpirations_fraisNonReserveApres24h_devientExpire() {
        LotPain frais = new LotPainFrais(menage, 2, LocalTime.NOON);
        gestion.ajouterLot(frais);
        gestion.verifierExpirations(frais.getDateDeclaration().plusHours(25));
        assertEquals(StatutLot.EXPIRE, frais.getStatut());
        assertTrue(gestion.lotsDisponiblesPour(assoTunis).isEmpty());
    }

    @Test
    void verifierExpirations_avant24h_resteDisponible() {
        LotPain frais = new LotPainFrais(menage, 2, LocalTime.NOON);
        gestion.ajouterLot(frais);
        gestion.verifierExpirations(frais.getDateDeclaration().plusHours(23));
        assertEquals(StatutLot.DISPONIBLE, frais.getStatut());
    }

    @Test
    void verifierExpirations_fraisReserve_neExpirePas() {
        LotPain frais = new LotPainFrais(menage, 2, LocalTime.NOON);
        gestion.ajouterLot(frais);
        frais.reserver();
        gestion.verifierExpirations(frais.getDateDeclaration().plusHours(48));
        assertEquals(StatutLot.RESERVE, frais.getStatut());
    }

    @Test
    void verifierExpirations_secEtAbime_neExpirentJamais() {
        LotPain sec = new LotPainSec(menage, 2, 3);
        LotPain abime = new LotPainAbime(menage, 2, true);
        gestion.ajouterLot(sec);
        gestion.ajouterLot(abime);
        gestion.verifierExpirations(LocalDateTime.now().plusDays(30));
        assertEquals(StatutLot.DISPONIBLE, sec.getStatut());
        assertEquals(StatutLot.DISPONIBLE, abime.getStatut());
    }

    // ---- impact et classement ----

    @Test
    void calculerImpactTotal_compteSeulementLesLotsCollectes() {
        LotPain sec = new LotPainSec(menage, 10, 3);
        LotPain frais = new LotPainFrais(menage, 5, LocalTime.NOON);
        gestion.ajouterLot(sec);
        gestion.ajouterLot(frais);
        assertEquals(0, gestion.calculerImpactTotal(), 1e-9);
        sec.setStatut(StatutLot.COLLECTE);
        assertEquals(10 * LotPainSec.FACTEUR_CO2, gestion.calculerImpactTotal(), 1e-9);
    }

    @Test
    void classementDonateurs_triParEcoPointsDecroissants() {
        Menage petit = new Menage("Petit", tunis);
        Menage grand = new Menage("Grand", tunis);
        petit.ajouterPoints(5);
        grand.ajouterPoints(50);
        gestion.ajouterLot(new LotPainSec(petit, 1, 1));
        gestion.ajouterLot(new LotPainSec(grand, 1, 1));
        gestion.ajouterLot(new LotPainSec(grand, 2, 1));     // même donateur : une seule ligne
        assertEquals(List.of(grand, petit), gestion.classementDonateurs());
    }

    // ---- scénario complet : "Déclarer un lot de pain sec" (diagramme de séquence) ----

    @Test
    void scenarioDeclarationPainSec() {
        LotPain lot = new LotPainSec(menage, 2.5, 3);
        menage.declarerLot(lot);
        int notifies = gestion.ajouterLot(lot);
        assertEquals(1, notifies);
        assertEquals(Filiere.ELEVEUR, lot.determinerDestination());
        assertEquals(15, lot.calculerEcoPoints());
        assertTrue(menage.getLotsDeclares().contains(lot));
    }
}
