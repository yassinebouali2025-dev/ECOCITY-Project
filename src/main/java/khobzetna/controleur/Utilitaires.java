package khobzetna.controleur;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Petites méthodes communes aux contrôleurs JavaFX. */
public final class Utilitaires {
    public static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Utilitaires() { }

    /** Lie une colonne de TableView à un texte calculé à partir de l'objet de la ligne. */
    public static <S> void colonne(TableColumn<S, String> colonne, Function<S, String> valeur) {
        colonne.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
    }

    public static void ajusterColonnes(TableView<?> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    public static void afficherMessage(Label label, String texte, boolean succes) {
        label.setText(texte);
        label.getStyleClass().removeAll("erreur", "succes");
        label.getStyleClass().add(succes ? "succes" : "erreur");
    }

    public static void erreur(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setTitle("Erreur");
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void info(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        a.setTitle("Information");
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirmer(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
