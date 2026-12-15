package khobzetna.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests des règles de gestion (RG1 à RG10). */
class ModeleTest {
    private Zone monastir;
    private Zone sousse;
    private Menage menage;
    private Boulangerie boulangerie;
    private Association association;
    private Eleveur eleveur;
    private Eleveur eleveurSousse;
    private Composteur composteur;
    private GestionnaireLots gestion;

    @BeforeEach
    void init() {
        monastir = new Zone("Monastir", "Monastir");
        sousse = new Zone("Sousse", "Sousse");
        menage = new Menage("Famille Trabelsi", "m@t.tn", "1234", "20111222", monastir, 4);
        boulangerie = new Boulangerie("Baraka", "b@t.tn", "1234", "20111223", monastir, "123456A");
        association = new Association("Errahma", "a@t.tn", "1234", "20111224", monastir, "AG-01", 80);
        eleveur = new Eleveur("Ferme", "e@t.tn", "1234", "20111225", monastir, "Ovins", 200);
        eleveurSousse = new Eleveur("Ferme S", "es@t.tn", "1234", "20111226", sousse, "Bovins", 300);
        composteur = new Composteur("Compost", "c@t.tn", "1234", "20111227", monastir, 500);
        gestion = new GestionnaireLots();
        for (Receveur r : List.of(association, eleveur, eleveurSousse, composteur)) gestion.ajouterReceveur(r);
    }

    // RG1
    @Test
    void poidsNulOuNegatifRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(menage, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> new LotPainSec(menage, -3, 2));
        LotPainSec lot = new LotPainSec(menage, 2, 2);
        assertThrows(IllegalArgumentException.class, () -> lot.setPoidsKg(0));
        assertEquals(2, lot.getPoidsKg());
    }

    // RG2
    @Test
    void destinationSelonLeType() {
        assertEquals(Filiere.ASSOCIATION, new LotPainFrais(boulangerie, 5, LocalTime.NOON).determinerDestination());
        assertEquals(Filiere.ELEVEUR, new LotPainSec(menage, 5, 3).determinerDestination());
        assertEquals(Filiere.COMPOSTEUR, new LotPainAbime(menage, 5, true).determinerDestination());
    }

    @Test
    void ecoPointsEtCO2() {
        assertEquals(50, new LotPainFrais(boulangerie, 5, LocalTime.NOON).calculerEcoPoints());
        assertEquals(30, new LotPainSec(menage, 5, 3).calculerEcoPoints());
        assertEquals(15, new LotPainAbime(menage, 5, true).calculerEcoPoints());
        assertEquals(15, new LotPainSec(menage, 2.5, 1).calculerEcoPoints(), "2.5 kg x 6 = 15");
    }

    // RG3 + RG8
    @Test
    void notificationEtVisibiliteParFiliereEtZone() {
        LotPainSec lot = new LotPainSec(menage, 4, 2);
        menage.declarerLot(lot);
        assertEquals(1, gestion.ajouterLot(lot));               // seul l'éleveur de Monastir
        assertEquals(1, eleveur.getNotifications().size());
        assertTrue(eleveurSousse.getNotifications().isEmpty());
        assertTrue(association.getNotifications().isEmpty());
        assertEquals(List.of(lot), gestion.lotsDisponiblesPour(eleveur));
        assertTrue(gestion.lotsDisponiblesPour(eleveurSousse).isEmpty());
        assertTrue(gestion.lotsDisponiblesPour(association).isEmpty());
    }

    // RG4
    @Test
    void unSeulReceveurPeutReserver() {
        Eleveur autre = new Eleveur("Ferme 2", "e2@t.tn", "1234", "20111228", monastir, "Caprins", 50);
        LotPainSec lot = new LotPainSec(menage, 4, 2);
        gestion.ajouterLot(lot);
        eleveur.reserverLot(lot);
        assertEquals(StatutLot.RESERVE, lot.getStatut());
        assertThrows(IllegalStateException.class, () -> autre.reserverLot(lot));
    }

    @Test
    void reservationRefuseeSiMauvaiseFiliereOuZone() {
        LotPainSec lot = new LotPainSec(menage, 4, 2);
        gestion.ajouterLot(lot);
        assertThrows(IllegalStateException.class, () -> association.reserverLot(lot));
        assertThrows(IllegalStateException.class, () -> eleveurSousse.reserverLot(lot));
    }

    // RG5
    @Test
    void annulationRemetLeLotDisponible() {
        LotPainSec lot = new LotPainSec(menage, 4, 2);
        gestion.ajouterLot(lot);
        Collecte c = eleveur.reserverLot(lot);
        c.planifier(LocalDateTime.now().plusHours(2));
        c.annuler();
        assertEquals(StatutLot.DISPONIBLE, lot.getStatut());
        assertTrue(c.isAnnulee());
        assertDoesNotThrow(() -> association.getCollectes());
        assertNotNull(eleveur.reserverLot(lot));                // re-réservable
    }

    // RG6
    @Test
    void confirmationAttribueLesEcoPoints() {
        LotPainFrais lot = new LotPainFrais(boulangerie, 7.5, LocalTime.of(18, 0));
        boulangerie.declarerLot(lot);
        gestion.ajouterLot(lot);
        Collecte c = association.reserverLot(lot);
        assertThrows(IllegalStateException.class, c::confirmer);          // pas encore planifiée
        c.planifier(LocalDateTime.now().plusHours(1));
        int points = c.confirmer();
        assertEquals(75, points);                                          // 7.5 x 10
        assertEquals(75, boulangerie.getEcoPoints());
        assertEquals(StatutLot.COLLECTE, lot.getStatut());
        assertThrows(IllegalStateException.class, c::confirmer);          // pas de double attribution
        assertThrows(IllegalStateException.class, c::annuler);
    }

    @Test
    void planificationDansLePasseRefusee() {
        LotPainSec lot = new LotPainSec(menage, 4, 2);
        gestion.ajouterLot(lot);
        Collecte c = eleveur.reserverLot(lot);
        assertThrows(IllegalArgumentException.class, () -> c.planifier(LocalDateTime.now().minusDays(1)));
    }

    // RG7
    @Test
    void seulLePainFraisNonReserveExpireApres24h() {
        LotPainFrais frais = new LotPainFrais(boulangerie, 5, LocalTime.of(17, 0));
        LotPainFrais fraisReserve = new LotPainFrais(boulangerie, 5, LocalTime.of(17, 0));
        LotPainSec sec = new LotPainSec(menage, 5, 3);
        for (LotPain l : List.of(frais, fraisReserve, sec)) gestion.ajouterLot(l);
        association.reserverLot(fraisReserve);
        LocalDateTime dans25h = LocalDateTime.now().plusHours(25);
        assertEquals(0, gestion.verifierExpirations(LocalDateTime.now().plusHours(23)));
        assertEquals(1, gestion.verifierExpirations(dans25h));
        assertEquals(StatutLot.EXPIRE, frais.getStatut());
        assertEquals(StatutLot.RESERVE, fraisReserve.getStatut());
        assertEquals(StatutLot.DISPONIBLE, sec.getStatut());
    }

    // RG9
    @Test
    void impactCO2ComptePoidsParFacteur() {
        LotPainFrais frais = new LotPainFrais(boulangerie, 10, LocalTime.NOON);
        gestion.ajouterLot(frais);
        assertEquals(0, gestion.calculerImpactTotal());                   // pas encore collecté
        Collecte c = association.reserverLot(frais);
        c.planifier(LocalDateTime.now().plusHours(1));
        c.confirmer();
        assertEquals(10 * LotPainFrais.FACTEUR_CO2, gestion.calculerImpactTotal(), 1e-9);
        assertEquals(10, gestion.kgSauvesParFiliere().get(Filiere.ASSOCIATION), 1e-9);
        assertEquals(List.of(boulangerie), gestion.classementDonateurs());
    }

    // RG10
    @Test
    void compteDesactiveNeSeConnectePlus() {
        GestionnaireUtilisateurs gu = new GestionnaireUtilisateurs();
        Administrateur admin = new Administrateur("Admin", "admin@t.tn", "admin", "20000000", monastir);
        gu.inscrire(admin);
        gu.inscrire(menage);
        assertSame(menage, gu.authentifier("M@T.tn", "1234"));
        admin.desactiverCompte(menage);
        assertFalse(menage.seConnecter("m@t.tn", "1234"));
        assertThrows(IllegalArgumentException.class, () -> gu.authentifier("m@t.tn", "1234"));
        assertThrows(IllegalArgumentException.class, () -> admin.desactiverCompte(admin));
    }

    @Test
    void inscriptionEtAuthentificationValidees() {
        GestionnaireUtilisateurs gu = new GestionnaireUtilisateurs();
        gu.inscrire(menage);
        assertThrows(IllegalArgumentException.class, () -> gu.inscrire(
                new Menage("Autre", "m@t.tn", "1234", "20111222", monastir, 2)));     // email déjà pris
        assertThrows(IllegalArgumentException.class, () -> gu.authentifier("m@t.tn", "faux"));
        assertThrows(IllegalArgumentException.class, () -> new Menage("X", "pas-un-email", "1234", "20111222", monastir, 2));
        assertThrows(IllegalArgumentException.class, () -> new Menage("X", "x@t.tn", "12", "20111222", monastir, 2));
    }

    @Test
    void polymorphismeSurLesRoles() {
        List<Utilisateur> tous = List.of(menage, boulangerie, association, eleveur, composteur);
        List<String> roles = tous.stream().map(Utilisateur::getRole).toList();
        assertEquals(List.of("Ménage", "Boulangerie", "Association", "Éleveur", "Composteur"), roles);
        assertTrue(menage.afficherProfil().contains("Nombre de personnes : 4"));
    }
}
