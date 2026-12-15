package khobzetna.controleur;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import khobzetna.modele.Donateur;
import khobzetna.modele.Receveur;
import khobzetna.modele.Utilisateur;

/** Fenêtre principale : barre supérieure, menu selon le profil, zone de contenu. */
public class MainController {
    @FXML private Label lblUtilisateur;
    @FXML private VBox navBox;
    @FXML private StackPane contenu;

    private Button boutonActif;

    @FXML
    private void initialize() {
        Utilisateur u = AppContext.get().getCourant();
        lblUtilisateur.setText(u.getNom() + "  ·  " + u.getRole());

        String premiere;
        if (u instanceof Donateur) {
            premiere = "declaration.fxml";
            ajouterNav("Déclarer un lot", premiere);
        } else if (u instanceof Receveur) {
            premiere = "lots.fxml";
            ajouterNav("Lots disponibles", premiere);
        } else {
            premiere = "dashboard.fxml";
            ajouterNav("Tableau de bord", premiere);
            ajouterNav("Utilisateurs", "utilisateurs.fxml");
        }
        ajouterNav("Mon profil", "profil.fxml");

        afficherVue(premiere, (Button) navBox.getChildren().get(0));
    }

    private void ajouterNav(String libelle, String vue) {
        Button b = new Button(libelle);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("nav-btn");
        b.setOnAction(e -> afficherVue(vue, b));
        navBox.getChildren().add(b);
    }

    private void afficherVue(String vue, Button bouton) {
        if (boutonActif != null) boutonActif.getStyleClass().remove("actif");
        bouton.getStyleClass().add("actif");
        boutonActif = bouton;
        contenu.getChildren().setAll(Navigation.charger(vue));
    }

    @FXML
    private void deconnexion() {
        Navigation.afficherConnexion();
    }
}
