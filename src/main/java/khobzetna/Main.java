package khobzetna;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import khobzetna.controleur.DeclarationController;
import khobzetna.modele.Association;
import khobzetna.modele.Composteur;
import khobzetna.modele.Eleveur;
import khobzetna.modele.GestionnaireLots;
import khobzetna.modele.Menage;
import khobzetna.modele.Zone;

/**
 * PROVISOIRE : lanceur de démonstration de l'écran "Déclarer un lot".
 * Il crée un ménage et quelques receveurs de test.
 * Lors de l'intégration, Yassine le remplacera par le vrai Main (connexion).
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Zone tunis = new Zone("Tunis", "Tunis");
        GestionnaireLots gestionnaire = new GestionnaireLots();
        gestionnaire.ajouterReceveur(new Association("Association Espoir", tunis));
        gestionnaire.ajouterReceveur(new Eleveur("Ferme Ben Salah", tunis));
        gestionnaire.ajouterReceveur(new Composteur("Compost Vert", new Zone("Sfax", "Sfax")));
        Menage menage = new Menage("Famille Trabelsi", tunis);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/khobzetna/vue/DeclarationLot.fxml"));
        Parent racine = loader.load();
        DeclarationController controleur = loader.getController();
        controleur.initDonnees(menage, gestionnaire);

        stage.setTitle("KHOBZETNA - Déclarer un lot");
        stage.setScene(new Scene(racine));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
