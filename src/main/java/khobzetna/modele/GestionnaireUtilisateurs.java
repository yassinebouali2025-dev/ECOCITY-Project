package khobzetna.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Contient les comptes : inscription et authentification. */
public class GestionnaireUtilisateurs {
    private final List<Utilisateur> utilisateurs = new ArrayList<>();

    public void inscrire(Utilisateur u) {
        if (u == null) throw new IllegalArgumentException("Utilisateur invalide");
        for (Utilisateur existant : utilisateurs) {
            if (existant.getEmail().equalsIgnoreCase(u.getEmail())) {
                throw new IllegalArgumentException("Un compte existe déjà avec cet email");
            }
        }
        utilisateurs.add(u);
    }

    /** Retourne l'utilisateur authentifié ; lève IllegalArgumentException sinon (RG10 incluse). */
    public Utilisateur authentifier(String email, String mdp) {
        if (email == null || mdp == null || email.isBlank() || mdp.isEmpty()) {
            throw new IllegalArgumentException("Saisissez votre email et votre mot de passe");
        }
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                if (!u.isActif()) throw new IllegalArgumentException("Ce compte est désactivé");
                if (u.seConnecter(email, mdp)) return u;
                break;
            }
        }
        throw new IllegalArgumentException("Email ou mot de passe incorrect");
    }

    public List<Utilisateur> listerUtilisateurs() { return Collections.unmodifiableList(utilisateurs); }
}
