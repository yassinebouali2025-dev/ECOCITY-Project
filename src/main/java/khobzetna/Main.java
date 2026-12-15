package khobzetna;

import javafx.application.Application;

/**
 * Lanceur de l'application. Cette classe n'hérite pas de Application : cela évite l'erreur
 * « JavaFX runtime components are missing » quand on lance depuis Eclipse / un IDE.
 */
public class Main {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
