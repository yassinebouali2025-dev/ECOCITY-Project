package khobzetna.controleur;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Chargement des vues FXML et changement d'écran. */
public final class Navigation {
    private static Stage stage;

    private Navigation() { }

    public static void init(Stage s) { stage = s; }

    public static Parent charger(String fichierFxml) {
        try {
            return FXMLLoader.load(Navigation.class.getResource("/khobzetna/vue/" + fichierFxml));
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de charger la vue " + fichierFxml, e);
        }
    }

    public static void afficherConnexion() {
        AppContext.get().setCourant(null);
        afficher("login.fxml", 520, 720);
    }

    public static void afficherPrincipal() {
        afficher("main.fxml", 1150, 720);
    }

    private static void afficher(String vue, double largeur, double hauteur) {
        Scene scene = new Scene(charger(vue), largeur, hauteur);
        scene.getStylesheets().add(Navigation.class.getResource("/khobzetna/vue/style.css").toExternalForm());
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }
}
