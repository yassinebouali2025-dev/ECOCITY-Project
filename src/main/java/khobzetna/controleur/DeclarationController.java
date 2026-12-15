package khobzetna.controleur;

import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import khobzetna.modele.Donateur;
import khobzetna.modele.Filiere;
import khobzetna.modele.GestionnaireLots;
import khobzetna.modele.LotPain;
import khobzetna.modele.LotPainAbime;
import khobzetna.modele.LotPainFrais;
import khobzetna.modele.LotPainSec;

/**
 * Contrôleur (MVC) de l'écran "Déclarer un lot".
 * Il fait le lien entre la vue (DeclarationLot.fxml) et le modèle
 * (LotPain, Donateur, GestionnaireLots). Il ne contient aucune règle métier :
 * la règle "poids > 0" est dans LotPain.setPoidsKg().
 */
public class DeclarationController {

    private static final String FRAIS = "Frais";
    private static final String SEC = "Sec";
    private static final String ABIME = "Abîmé";

    // ---- éléments du FXML (injectés par JavaFX grâce à fx:id) ----
    @FXML private Label labelDonateur;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField champPoids;
    @FXML private VBox zoneFrais;
    @FXML private TextField champHeureCuisson;
    @FXML private VBox zoneSec;
    @FXML private TextField champJours;
    @FXML private VBox zoneAbime;
    @FXML private CheckBox checkMoisissure;
    @FXML private Label labelPhoto;
    @FXML private Label labelMessage;

    // ---- modèle ----
    private Donateur donateur;              // le donateur connecté
    private GestionnaireLots gestionnaire;
    private String cheminPhoto;             // facultatif

    /** Appelée par l'application après le chargement du FXML. */
    public void initDonnees(Donateur donateur, GestionnaireLots gestionnaire) {
        this.donateur = donateur;
        this.gestionnaire = gestionnaire;
        labelDonateur.setText("Donateur connecté : " + donateur.getNom());
    }

    /** Appelée automatiquement par JavaFX après l'injection des champs @FXML. */
    @FXML
    private void initialize() {
        comboType.getItems().addAll(FRAIS, SEC, ABIME);
    }

    /** Affiche uniquement les champs spécifiques au type choisi. */
    @FXML
    private void onTypeChange() {
        String type = comboType.getValue();
        afficher(zoneFrais, FRAIS.equals(type));
        afficher(zoneSec, SEC.equals(type));
        afficher(zoneAbime, ABIME.equals(type));
    }

    @FXML
    private void onChoisirPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        Window fenetre = labelPhoto.getScene().getWindow();
        File fichier = chooser.showOpenDialog(fenetre);
        if (fichier != null) {
            cheminPhoto = fichier.getAbsolutePath();
            labelPhoto.setText(fichier.getName());
        }
    }

    /** Clic sur "Déclarer" : les 8 étapes demandées. */
    @FXML
    private void onDeclarer() {
        try {
            if (donateur == null || gestionnaire == null) {
                throw new IllegalStateException("Aucun donateur connecté.");
            }
            String type = comboType.getValue();
            if (type == null) {
                throw new IllegalArgumentException("Choisis un type de pain.");
            }
            double poids = lirePoids();                          // 1. vérifier la saisie

            LotPain lot = creerLot(type, poids);                 // 2-3. poids > 0 vérifié par le constructeur
            lot.setPhoto(cheminPhoto);
            donateur.declarerLot(lot);                           // 4. associer au donateur
            int notifies = gestionnaire.ajouterLot(lot);         // 5. enregistrer (+ notifier)

            Filiere destination = lot.determinerDestination();   // 6. polymorphisme
            int points = lot.calculerEcoPoints();                // 7.

            StringBuilder msg = new StringBuilder("Lot n°" + lot.getIdLot() + " enregistré. "
                    + "Destination : " + libelle(destination)
                    + ". Éco-points prévus : " + points + ".");   // 8.
            if (notifies == 0) {
                msg.append(" Aucun receveur dans votre zone : le lot reste disponible en attente d'un receveur.");
            } else {
                msg.append(" ").append(notifies).append(" receveur(s) notifié(s).");
            }
            afficherMessage(msg.toString(), true);
            reinitialiser();
        } catch (IllegalArgumentException | IllegalStateException e) {
            afficherMessage(e.getMessage(), false);              // erreur claire, pas de plantage
        }
    }

    // ---------------- méthodes privées ----------------

    /** Fabrique le bon type de lot (équivalent de declarer("SEC", poids, jours) du diagramme). */
    private LotPain creerLot(String type, double poids) {
        switch (type) {
            case FRAIS:
                return new LotPainFrais(donateur, poids, lireHeure());
            case SEC:
                return new LotPainSec(donateur, poids, lireJours());
            case ABIME:
                return new LotPainAbime(donateur, poids, checkMoisissure.isSelected());
            default:
                throw new IllegalArgumentException("Type de pain inconnu.");
        }
    }

    private double lirePoids() {
        String texte = champPoids.getText() == null ? "" : champPoids.getText().trim();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("Saisis le poids en kilogrammes.");
        }
        try {
            return Double.parseDouble(texte.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Poids invalide : saisis un nombre (exemple : 2,5).");
        }
    }

    private LocalTime lireHeure() {
        try {
            return LocalTime.parse(champHeureCuisson.getText().trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Heure de cuisson invalide : utilise le format HH:mm (exemple : 06:30).");
        }
    }

    private int lireJours() {
        try {
            return Integer.parseInt(champJours.getText().trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Nombre de jours invalide : saisis un entier (exemple : 3).");
        }
    }

    private String libelle(Filiere f) {
        switch (f) {
            case ASSOCIATION: return "Association";
            case ELEVEUR: return "Éleveur";
            default: return "Composteur";
        }
    }

    private void afficher(VBox zone, boolean visible) {
        zone.setVisible(visible);
        zone.setManaged(visible);   // "managed=false" : la zone ne prend plus de place
    }

    private void afficherMessage(String texte, boolean succes) {
        labelMessage.setStyle("-fx-text-fill: " + (succes ? "#2e7d32" : "#c62828") + ";");
        labelMessage.setText(texte);
    }

    private void reinitialiser() {
        champPoids.clear();
        champHeureCuisson.clear();
        champJours.clear();
        checkMoisissure.setSelected(false);
        cheminPhoto = null;
        labelPhoto.setText("Aucune photo");
    }
}
