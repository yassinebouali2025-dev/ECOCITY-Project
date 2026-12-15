package khobzetna.controleur;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import khobzetna.modele.Administrateur;
import khobzetna.modele.Utilisateur;

/** Gestion des utilisateurs par l'administrateur (BF11). */
public class UtilisateursController {
    @FXML private TableView<Utilisateur> tvUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colId;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, String> colZone;
    @FXML private TableColumn<Utilisateur, String> colActif;
    @FXML private Label lblMessage;

    private Administrateur admin;

    @FXML
    private void initialize() {
        admin = (Administrateur) AppContext.get().getCourant();
        Utilitaires.colonne(colId, u -> String.valueOf(u.getId()));
        Utilitaires.colonne(colNom, Utilisateur::getNom);
        Utilitaires.colonne(colEmail, Utilisateur::getEmail);
        Utilitaires.colonne(colRole, Utilisateur::getRole);
        Utilitaires.colonne(colZone, u -> u.getZone().toString());
        Utilitaires.colonne(colActif, u -> u.isActif() ? "Actif" : "Désactivé");
        Utilitaires.ajusterColonnes(tvUtilisateurs);
        rafraichir();
    }

    @FXML
    private void rafraichir() {
        tvUtilisateurs.setItems(FXCollections.observableArrayList(AppContext.get().getUtilisateurs().listerUtilisateurs()));
    }

    @FXML
    private void desactiver() {
        Utilisateur u = tvUtilisateurs.getSelectionModel().getSelectedItem();
        if (u == null) {
            Utilitaires.afficherMessage(lblMessage, "Sélectionnez un utilisateur.", false);
            return;
        }
        try {
            admin.desactiverCompte(u);
            Utilitaires.afficherMessage(lblMessage, "Le compte de " + u.getNom() + " est désactivé.", true);
        } catch (IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
        rafraichir();
    }

    @FXML
    private void reactiver() {
        Utilisateur u = tvUtilisateurs.getSelectionModel().getSelectedItem();
        if (u == null) {
            Utilitaires.afficherMessage(lblMessage, "Sélectionnez un utilisateur.", false);
            return;
        }
        admin.reactiverCompte(u);
        Utilitaires.afficherMessage(lblMessage, "Le compte de " + u.getNom() + " est réactivé.", true);
        rafraichir();
    }
}
