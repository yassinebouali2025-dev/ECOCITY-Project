package khobzetna.controleur;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import khobzetna.modele.Association;
import khobzetna.modele.Boulangerie;
import khobzetna.modele.Composteur;
import khobzetna.modele.Eleveur;
import khobzetna.modele.Menage;
import khobzetna.modele.Utilisateur;
import khobzetna.modele.Zone;

/** Écran 1 : connexion et inscription (BF1, BF2). */
public class LoginController {
    @FXML private TextField tfEmail;
    @FXML private PasswordField pfMdp;
    @FXML private Label lblErreurConnexion;

    @FXML private ComboBox<String> cbProfil;
    @FXML private TextField tfNom;
    @FXML private TextField tfEmailIns;
    @FXML private PasswordField pfMdpIns;
    @FXML private TextField tfTelephone;
    @FXML private ComboBox<Zone> cbZone;
    @FXML private TextField tfExtra1;
    @FXML private TextField tfExtra2;
    @FXML private Label lblErreurInscription;

    @FXML
    private void initialize() {
        cbProfil.getItems().addAll("Boulangerie", "Ménage", "Association", "Éleveur", "Composteur");
        cbProfil.getSelectionModel().selectFirst();
        cbZone.getItems().addAll(AppContext.get().getZones());
        cbZone.getSelectionModel().selectFirst();
        profilChange();
    }

    @FXML
    private void seConnecter() {
        try {
            Utilisateur u = AppContext.get().getUtilisateurs().authentifier(tfEmail.getText(), pfMdp.getText());
            AppContext.get().setCourant(u);
            Navigation.afficherPrincipal();
        } catch (IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblErreurConnexion, e.getMessage(), false);
        }
    }

    /** Adapte les champs spécifiques au profil choisi. */
    @FXML
    private void profilChange() {
        String profil = cbProfil.getValue();
        tfExtra1.clear();
        tfExtra2.clear();
        boolean deuxChamps = false;
        switch (profil) {
            case "Boulangerie" -> tfExtra1.setPromptText("Matricule fiscal");
            case "Ménage" -> tfExtra1.setPromptText("Nombre de personnes");
            case "Association" -> {
                tfExtra1.setPromptText("Numéro d'agrément");
                tfExtra2.setPromptText("Nombre de bénéficiaires");
                deuxChamps = true;
            }
            case "Éleveur" -> {
                tfExtra1.setPromptText("Type de bétail (ovins, bovins...)");
                tfExtra2.setPromptText("Capacité (kg)");
                deuxChamps = true;
            }
            default -> tfExtra1.setPromptText("Capacité de compostage (kg)");
        }
        tfExtra2.setVisible(deuxChamps);
        tfExtra2.setManaged(deuxChamps);
    }

    @FXML
    private void sinscrire() {
        try {
            String nom = tfNom.getText();
            String email = tfEmailIns.getText();
            String mdp = pfMdpIns.getText();
            String tel = tfTelephone.getText();
            Zone zone = cbZone.getValue();
            String e1 = tfExtra1.getText();
            String e2 = tfExtra2.getText();

            Utilisateur u = switch (cbProfil.getValue()) {
                case "Boulangerie" -> new Boulangerie(nom, email, mdp, tel, zone, e1);
                case "Ménage" -> new Menage(nom, email, mdp, tel, zone, entier(e1, "Nombre de personnes"));
                case "Association" -> new Association(nom, email, mdp, tel, zone, e1, entier(e2, "Nombre de bénéficiaires"));
                case "Éleveur" -> new Eleveur(nom, email, mdp, tel, zone, e1, decimal(e2, "Capacité"));
                default -> new Composteur(nom, email, mdp, tel, zone, decimal(e1, "Capacité"));
            };
            AppContext.get().inscrire(u);
            AppContext.get().setCourant(u);
            Navigation.afficherPrincipal();
        } catch (IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblErreurInscription, e.getMessage(), false);
        }
    }

    private static int entier(String s, String champ) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(champ + " : saisissez un nombre entier");
        }
    }

    private static double decimal(String s, String champ) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(champ + " : saisissez un nombre");
        }
    }
}
