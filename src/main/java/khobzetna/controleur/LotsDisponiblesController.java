package khobzetna.controleur;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import khobzetna.modele.Collecte;
import khobzetna.modele.LotPain;
import khobzetna.modele.Receveur;

/** Écran 3 : lots disponibles, réservation, planification, annulation et confirmation (BF7 à BF10, BF16). */
public class LotsDisponiblesController {
    @FXML private Label lblFiliere;
    @FXML private TableView<LotPain> tvLots;
    @FXML private TableColumn<LotPain, String> colId;
    @FXML private TableColumn<LotPain, String> colDonateur;
    @FXML private TableColumn<LotPain, String> colEtat;
    @FXML private TableColumn<LotPain, String> colPoids;
    @FXML private TableColumn<LotPain, String> colDetail;
    @FXML private TableColumn<LotPain, String> colDate;

    @FXML private TableView<Collecte> tvCollectes;
    @FXML private TableColumn<Collecte, String> colCId;
    @FXML private TableColumn<Collecte, String> colCLot;
    @FXML private TableColumn<Collecte, String> colCDonateur;
    @FXML private TableColumn<Collecte, String> colCStatut;
    @FXML private DatePicker dpDate;
    @FXML private TextField tfHeure;
    @FXML private Label lblMessage;
    @FXML private ListView<String> lvNotifications;

    private Receveur receveur;

    @FXML
    private void initialize() {
        receveur = (Receveur) AppContext.get().getCourant();
        lblFiliere.setText("Filière : " + receveur.getFiliere() + "   ·   Zone : " + receveur.getZone());

        Utilitaires.colonne(colId, l -> "#" + l.getIdLot());
        Utilitaires.colonne(colDonateur, l -> l.getDonateur().getNom());
        Utilitaires.colonne(colEtat, LotPain::getEtat);
        Utilitaires.colonne(colPoids, l -> String.format("%.2f kg", l.getPoidsKg()));
        Utilitaires.colonne(colDetail, LotPain::getDetail);
        Utilitaires.colonne(colDate, l -> l.getDateDeclaration().format(Utilitaires.FORMAT_DATE_HEURE));
        Utilitaires.ajusterColonnes(tvLots);

        Utilitaires.colonne(colCId, c -> "#" + c.getIdCollecte());
        Utilitaires.colonne(colCLot, c -> c.getLot().toString());
        Utilitaires.colonne(colCDonateur, c -> c.getLot().getDonateur().getNom());
        Utilitaires.colonne(colCStatut, Collecte::getStatutLibelle);
        Utilitaires.ajusterColonnes(tvCollectes);

        dpDate.setValue(LocalDate.now());
        rafraichir();
    }

    @FXML
    private void rafraichir() {
        AppContext.get().getGestionLots().verifierExpirations();
        tvLots.setItems(FXCollections.observableArrayList(
                AppContext.get().getGestionLots().lotsDisponiblesPour(receveur)));
        tvCollectes.setItems(FXCollections.observableArrayList(receveur.getCollectes()));
        lvNotifications.setItems(FXCollections.observableArrayList(receveur.getNotifications()));
    }

    @FXML
    private void reserver() {
        LotPain lot = tvLots.getSelectionModel().getSelectedItem();
        if (lot == null) {
            Utilitaires.afficherMessage(lblMessage, "Sélectionnez d'abord un lot dans la liste.", false);
            return;
        }
        try {
            Collecte c = receveur.reserverLot(lot);
            rafraichir();
            tvCollectes.getSelectionModel().select(c);
            Utilitaires.afficherMessage(lblMessage,
                    "Lot #" + lot.getIdLot() + " réservé. Choisissez maintenant la date et l'heure de collecte.", true);
        } catch (IllegalStateException | IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
            rafraichir();
        }
    }

    @FXML
    private void planifier() {
        Collecte c = collecteSelectionnee();
        if (c == null) return;
        try {
            LocalDate date = dpDate.getValue();
            if (date == null) throw new IllegalArgumentException("Choisissez une date");
            LocalDateTime quand = LocalDateTime.of(date, LocalTime.parse(tfHeure.getText().trim()));
            c.planifier(quand);
            Utilitaires.afficherMessage(lblMessage, "Collecte planifiée le "
                    + quand.format(Utilitaires.FORMAT_DATE_HEURE) + ".", true);
        } catch (DateTimeParseException e) {
            Utilitaires.afficherMessage(lblMessage, "Heure invalide : utilisez le format HH:mm (ex. 09:30)", false);
        } catch (IllegalStateException | IllegalArgumentException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
        rafraichirEnGardantSelection(c);
    }

    @FXML
    private void confirmer() {
        Collecte c = collecteSelectionnee();
        if (c == null) return;
        try {
            int points = c.confirmer();
            Utilitaires.afficherMessage(lblMessage, "Collecte confirmée : " + points + " éco-points attribués à "
                    + c.getLot().getDonateur().getNom() + ".", true);
        } catch (IllegalStateException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
        rafraichirEnGardantSelection(c);
    }

    @FXML
    private void annuler() {
        Collecte c = collecteSelectionnee();
        if (c == null) return;
        if (!Utilitaires.confirmer("Annuler cette collecte ? Le lot redeviendra disponible pour tous les receveurs.")) return;
        try {
            c.annuler();
            Utilitaires.afficherMessage(lblMessage, "Collecte annulée : le lot est de nouveau disponible.", true);
        } catch (IllegalStateException e) {
            Utilitaires.afficherMessage(lblMessage, e.getMessage(), false);
        }
        rafraichir();
    }

    private Collecte collecteSelectionnee() {
        Collecte c = tvCollectes.getSelectionModel().getSelectedItem();
        if (c == null) Utilitaires.afficherMessage(lblMessage, "Sélectionnez une collecte dans « Mes collectes ».", false);
        return c;
    }

    private void rafraichirEnGardantSelection(Collecte c) {
        rafraichir();
        tvCollectes.getSelectionModel().select(c);
    }
}
