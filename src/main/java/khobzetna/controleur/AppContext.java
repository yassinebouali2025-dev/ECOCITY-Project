package khobzetna.controleur;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import khobzetna.modele.Administrateur;
import khobzetna.modele.Association;
import khobzetna.modele.Boulangerie;
import khobzetna.modele.Collecte;
import khobzetna.modele.Composteur;
import khobzetna.modele.Eleveur;
import khobzetna.modele.GestionnaireLots;
import khobzetna.modele.GestionnaireUtilisateurs;
import khobzetna.modele.LotPain;
import khobzetna.modele.LotPainAbime;
import khobzetna.modele.LotPainFrais;
import khobzetna.modele.LotPainSec;
import khobzetna.modele.Menage;
import khobzetna.modele.Receveur;
import khobzetna.modele.Utilisateur;
import khobzetna.modele.Zone;

/** Contexte partagé de l'application : gestionnaires, utilisateur connecté, données de démonstration. */
public final class AppContext {
    private static final AppContext INSTANCE = new AppContext();

    private final GestionnaireUtilisateurs utilisateurs = new GestionnaireUtilisateurs();
    private final GestionnaireLots gestionLots = new GestionnaireLots();
    private final List<Zone> zones = List.of(
            new Zone("Monastir", "Monastir"),
            new Zone("Sousse", "Sousse"),
            new Zone("Tunis", "Tunis"),
            new Zone("Sfax", "Sfax"),
            new Zone("Ariana", "Ariana"));
    private Utilisateur courant;

    private AppContext() {
        chargerDonneesDemo();
    }

    public static AppContext get() { return INSTANCE; }

    public GestionnaireUtilisateurs getUtilisateurs() { return utilisateurs; }

    public GestionnaireLots getGestionLots() { return gestionLots; }

    public List<Zone> getZones() { return zones; }

    public Utilisateur getCourant() { return courant; }

    public void setCourant(Utilisateur courant) { this.courant = courant; }

    /** Inscrit un compte ; un receveur est aussi enregistré auprès du gestionnaire de lots. */
    public void inscrire(Utilisateur u) {
        utilisateurs.inscrire(u);
        if (u instanceof Receveur r) gestionLots.ajouterReceveur(r);
    }

    /** Comptes et lots de démonstration (mot de passe de tous les comptes de démo : 1234, sauf admin). */
    private void chargerDonneesDemo() {
        Zone monastir = zones.get(0);
        Zone sousse = zones.get(1);

        inscrire(new Administrateur("Administrateur", "admin@khobzetna.tn", "admin", "70000000", zones.get(2)));

        Boulangerie baraka = new Boulangerie("Boulangerie El Baraka", "baraka@demo.tn", "1234", "20100100", monastir, "1234567/A");
        Menage trabelsi = new Menage("Famille Trabelsi", "menage@demo.tn", "1234", "20100101", monastir, 4);
        Association errahma = new Association("Association Errahma", "assoc@demo.tn", "1234", "20100102", monastir, "AGR-2024-17", 120);
        Eleveur benSalah = new Eleveur("Ferme Ben Salah", "eleveur@demo.tn", "1234", "20100103", monastir, "Ovins", 300);
        Eleveur sousseFerme = new Eleveur("Ferme du Sahel (Sousse)", "eleveur2@demo.tn", "1234", "20100104", sousse, "Bovins", 500);
        Composteur compost = new Composteur("EcoCompost Monastir", "compost@demo.tn", "1234", "20100105", monastir, 800);
        for (Utilisateur u : List.of(baraka, trabelsi, errahma, benSalah, sousseFerme, compost)) inscrire(u);

        // Un lot déjà collecté (alimente le tableau de bord)
        LotPain collecte1 = new LotPainFrais(baraka, 12, LocalTime.of(18, 0));
        baraka.declarerLot(collecte1);
        gestionLots.ajouterLot(collecte1);
        Collecte c1 = errahma.reserverLot(collecte1);
        c1.planifier(LocalDateTime.now().plusMinutes(5));
        c1.confirmer();

        LotPain collecte2 = new LotPainSec(trabelsi, 5, 3);
        trabelsi.declarerLot(collecte2);
        gestionLots.ajouterLot(collecte2);
        Collecte c2 = benSalah.reserverLot(collecte2);
        c2.planifier(LocalDateTime.now().plusMinutes(5));
        c2.confirmer();

        // Lots disponibles
        LotPain l1 = new LotPainFrais(baraka, 8, LocalTime.of(19, 30));
        baraka.declarerLot(l1);
        gestionLots.ajouterLot(l1);
        LotPain l2 = new LotPainSec(trabelsi, 3.5, 2);
        trabelsi.declarerLot(l2);
        gestionLots.ajouterLot(l2);
        LotPain l3 = new LotPainAbime(trabelsi, 1.5, true);
        trabelsi.declarerLot(l3);
        gestionLots.ajouterLot(l3);
    }
}
