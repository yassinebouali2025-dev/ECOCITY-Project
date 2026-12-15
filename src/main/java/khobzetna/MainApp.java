package khobzetna;

import khobzetna.controleur.Navigation;

import javafx.application.Application;
import javafx.stage.Stage;

/** Point d'entrée de l'application KHOBZETNA. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("KHOBZETNA - Zéro gaspillage de pain");
        Navigation.init(stage);
        Navigation.afficherConnexion();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
