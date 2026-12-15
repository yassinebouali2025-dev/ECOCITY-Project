package khobzetna.controleur;

import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import khobzetna.modele.Donateur;
import khobzetna.modele.LotPain;
import khobzetna.modele.LotPainAbime;
import khobzetna.modele.LotPainFrais;
import khobzetna.modele.LotPainSec;

/** Écran 2 : déclarer un lot de pain, consulter l'historique et le solde d'éco-points (BF4, BF5, BF6). */
public class DeclarationController {
    @FXML private ComboBox<String> cbEtat;
    @FXML private TextField tfPoids;
    @FXML private VBox boxFrais;
    @FXML private VBox boxSec;
    @FXML private VBox boxAbime;
    @FXML private TextField tfHeure;
    @FXML private TextField tfJours;
    @FXML private CheckBox cbMoisi;
    @FXML private Label lblPhoto;
    @FXML private Label lblApercu;
    @FXML private Label lblMessage;
    @FXML private Label lblPoints;
    @FXML private TableView<LotPain> tvLots;
    @FXML private TableColumn<LotPain, String> colId;
    @FXML private TableColumn<LotPain, String> colEtat;
    @FXML private TableColumn<LotPain, String> colPoids;
    @FXML private TableColumn<LotPain, String> colDate;
    @FXML private TableColumn<LotPain, String> colDestination;
    @FXML private TableColumn<LotPain, String> colStatut;
    @FXML private ListView<String> lvNotifications;

    private Donateur donateur;
    private String cheminPhoto;

    @FXML
    private void initialize() {
        donateur = (Donateur) AppContext.get().getCourant();
        cbEtat.getItems().addAll("Frais", "Sec", "Abîmé");
        cbEtat.getSelectionModel().selectFirst();

        Utilitaires.colonne(colId, l -> "#" + l.getIdLot());
        Utilitaires.colonne(colEtat, LotPain::getEtat);
        Utilitaires.colonne(colPoids, l -> String.format("%.2f kg", l.getPoidsKg()));
        Utilitaires.colonne(colDate, l -> l.getDateDeclaration().format(Utilitaires.FORMAT_DATE_HEURE));
        Utilitaires.colonne(colDestination, l -> l.determinerDestination().getLibelle());
        Utilitaires.colonne(colStatut, l -> l.getStatut().getLibelle());
        Utilitaires.ajusterColonnes(tvLots);

        tfPoids.textProperty().addListener((obs, ancien, nouveau) -> majApercu());
        etatChange();
        rafraichir();
    }

    @FXML
    private void etatChange() {
        String etat = cbEtat.getValue();
        basculer(boxFrais, "Frais".equals(etat));
        basculer(boxSec, "Sec".equals(etat));
        basculer(boxAbime, "Abîmé".equals(etat));
        majApercu();
    }

    private void basculer(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    /** Aperçu de la destination et des éco-points estimés pendant la saisie. */
    private void majApercu() {
        String etat = cbEtat.getValue();
        String destination;
        int coef;
        switch (etat) {
            case "Frais" -> { destination = "Association caritative"; coef = LotPainFrais.ECO_POINTS_PAR_KG; }
            case "Sec" -> { destination = "Éleveur (fourrage)"; coef = LotPainSec.ECO_POINTS_PAR_KG; }
            default -> { destination = "Composteur"; coef = LotPainAbime.ECO_POINTS_PAR_KG; }
        }
        String texte = "Destination : " + destination + "  (" + coef + " éco-points / kg)";
        try {
            double poids = Double.parseDouble(tfPoids.getText().trim().replace(',', '.'));
            if (poids > 0) texte += "\nÉco-points estimés : " + Math.round(poids * coef);
        } catch (NumberFormatException ignore) {
            // pas encore de poids valide : on n'affiche que la destination
        }
        lblApercu.setText(texte);
    }

    @FXML
    private void choisirPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une photo du lot");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(tfPoids.getScene().getWindow());
        if (f != null) {
            cheminPhoto = f.getAbsolutePath();
            lblPhoto.setText(f.getName());
        }
    }

    @FXML
    private void declarer() {
        double poids;
        try {
            poids = Double.parseDouble(tfPoids.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            Utilitaires.afficherMessage(lblMessage, "Poids invalide : saisissez un nombre (ex. 2.5)", false);
            return;
        }
        try {
            LotPain lot = switch (cbEtat.getValue()) {
                case "Frais" -> new LotPainFrais(donateur, poids, LocalTime.parse(tfHeure.getText().trim()));
                case "Sec" -> new LotPainSec(donateur, poids, Integer.parseInt(tfJours.getText().trim()));
                default -> new LotPainAbime(donateur, poids, cbMoisi.isSelected());
            };
            lot.setPhoto(cheminPhoto);
            donateur.declarerLot(lot);
            int notifies = AppContext.get().getGestionLots().ajouterLot(lot);

            String message = "Lot #" + lot.getIdLot() + " déclaré. Destination : "
                    + lot.determinerDestination().getLibelle()
                    + ". Éco-points prévus : " + lot.calculerEcoPoints() + ".";
            message += notifies > 0
                    ? "\n" + notifies + " receveur(s) de votre zone ont été notifié(s)."
                    : "\nLot en attente d'un receveur dans votre zone (il reste disponible).";
            Utilitaires.afficherMessage(lblMessage, message, true);
            tfPoids.clear();
            cheminPhoto = null;
            lblPhoto.setText("Aucune photo");
            rafraichir();
        } catch (DateTimeParseException e) {
            Utilitaires.afficherMessage(lblMessage, "Heure invalide : utilisez le format HH:mm (ex. 18:30)", false);
        } catch (NumberFormatException e) {
            Utilitaires.afficherMessage(lblMessage, "Nombre de jours invalide : saisissez un entier", false);
        } catch (IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
    }

    @FXML
    private void rafraichir() {
        AppContext.get().getGestionLots().verifierExpirations();
        lblPoints.setText(donateur.getEcoPoints() + " éco-points");
        tvLots.setItems(FXCollections.observableArrayList(donateur.getLots()));
        lvNotifications.setItems(FXCollections.observableArrayList(donateur.getNotifications()));
    }
}
