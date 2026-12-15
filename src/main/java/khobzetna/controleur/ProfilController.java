package khobzetna.controleur;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import khobzetna.modele.Utilisateur;
import khobzetna.modele.Zone;

/** Consulter et modifier son profil (BF3). */
public class ProfilController {
    @FXML private TextArea taProfil;
    @FXML private TextField tfNom;
    @FXML private TextField tfTelephone;
    @FXML private ComboBox<Zone> cbZone;
    @FXML private PasswordField pfNouveauMdp;
    @FXML private Label lblMessage;

    private Utilisateur utilisateur;

    @FXML
    private void initialize() {
        utilisateur = AppContext.get().getCourant();
        cbZone.getItems().addAll(AppContext.get().getZones());
        remplir();
    }

    private void remplir() {
        taProfil.setText(utilisateur.afficherProfil());          // appel polymorphe
        tfNom.setText(utilisateur.getNom());
        tfTelephone.setText(utilisateur.getTelephone());
        for (Zone z : cbZone.getItems()) {
            if (z.estMemeZone(utilisateur.getZone())) cbZone.getSelectionModel().select(z);
        }
        pfNouveauMdp.clear();
    }

    @FXML
    private void enregistrer() {
        try {
            utilisateur.setNom(tfNom.getText());
            utilisateur.setTelephone(tfTelephone.getText());
            utilisateur.setZone(cbZone.getValue());
            if (!pfNouveauMdp.getText().isEmpty()) utilisateur.changerMotDePasse(pfNouveauMdp.getText());
            remplir();
            Utilitaires.afficherMessage(lblMessage, "Profil mis à jour.", true);
        } catch (IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
    }
}
