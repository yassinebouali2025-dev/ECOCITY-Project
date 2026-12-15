package khobzetna.controleur;

import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import khobzetna.modele.Administrateur;
import khobzetna.modele.Donateur;
import khobzetna.modele.Filiere;
import khobzetna.modele.GestionnaireLots;
import khobzetna.modele.StatutLot;

/** Écran 4 : tableau de bord d'impact (BF12). */
public class DashboardController {
    @FXML private Label lblKg;
    @FXML private Label lblCO2;
    @FXML private Label lblCollectes;
    @FXML private Label lblDisponibles;
    @FXML private Label lblExpires;
    @FXML private PieChart pieFilieres;
    @FXML private TableView<Donateur> tvClassement;
    @FXML private TableColumn<Donateur, String> colRang;
    @FXML private TableColumn<Donateur, String> colNom;
    @FXML private TableColumn<Donateur, String> colProfil;
    @FXML private TableColumn<Donateur, String> colPoints;
    @FXML private TableColumn<Donateur, String> colNbLots;

    @FXML
    private void initialize() {
        Utilitaires.colonne(colRang, d -> String.valueOf(tvClassement.getItems().indexOf(d) + 1));
        Utilitaires.colonne(colNom, Donateur::getNom);
        Utilitaires.colonne(colProfil, Donateur::getRole);
        Utilitaires.colonne(colPoints, d -> String.valueOf(d.getEcoPoints()));
        Utilitaires.colonne(colNbLots, d -> String.valueOf(d.getLots().size()));
        Utilitaires.ajusterColonnes(tvClassement);
        rafraichir();
    }

    @FXML
    private void rafraichir() {
        GestionnaireLots g = AppContext.get().getGestionLots();
        g.verifierExpirations();
        Administrateur admin = (Administrateur) AppContext.get().getCourant();

        lblKg.setText(String.format("%.1f kg", g.totalKgSauves()));
        lblCO2.setText(String.format("%.1f kg", admin.consulterImpactGlobal(g)));
        lblCollectes.setText(String.valueOf(g.compter(StatutLot.COLLECTE)));
        lblDisponibles.setText(String.valueOf(g.compter(StatutLot.DISPONIBLE)));
        lblExpires.setText(String.valueOf(g.compter(StatutLot.EXPIRE)));

        pieFilieres.getData().clear();
        for (Map.Entry<Filiere, Double> e : g.kgSauvesParFiliere().entrySet()) {
            if (e.getValue() > 0) {
                pieFilieres.getData().add(new PieChart.Data(
                        e.getKey().getLibelle() + " : " + String.format("%.1f kg", e.getValue()), e.getValue()));
            }
        }
        tvClassement.setItems(FXCollections.observableArrayList(g.classementDonateurs()));
    }
}
