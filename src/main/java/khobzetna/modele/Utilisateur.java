package khobzetna.modele;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;

/** Classe racine (abstraite) de la hiérarchie des utilisateurs. */
public abstract class Utilisateur implements Notifiable {
    private static int compteur = 0;

    private final int id;
    private String nom;
    private String email;
    private String motDePasse; // stocké sous forme de hash SHA-256
    private String telephone;
    private boolean actif = true;
    private Zone zone;
    private final List<String> notifications = new ArrayList<>();

    protected Utilisateur(String nom, String email, String motDePasse, String telephone, Zone zone) {
        setNom(nom);
        setEmail(email);
        changerMotDePasse(motDePasse);
        setTelephone(telephone);
        setZone(zone);
        this.id = ++compteur;
    }

    // ---------- Comportements ----------

    /** Retourne vrai si le compte est actif et que les identifiants correspondent (RG10). */
    public boolean seConnecter(String email, String mdp) {
        return actif
                && email != null && mdp != null
                && this.email.equalsIgnoreCase(email.trim())
                && this.motDePasse.equals(hasher(mdp));
    }

    /** Libellé du profil (Boulangerie, Ménage, Association...) : redéfini dans chaque sous-classe. */
    public abstract String getRole();

    public String afficherProfil() {
        return "Profil : " + getRole()
                + "\nNom : " + nom
                + "\nEmail : " + email
                + "\nTéléphone : " + telephone
                + "\nZone : " + zone
                + "\nCompte : " + (actif ? "actif" : "désactivé");
    }

    @Override
    public void recevoirNotification(String message) {
        notifications.add(0, "[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "] " + message);
    }

    // ---------- Encapsulation : accès contrôlé aux attributs ----------

    public int getId() { return id; }

    public String getNom() { return nom; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        this.nom = nom.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Adresse email invalide");
        }
        this.email = email.trim();
    }

    /** Le mot de passe n'est jamais exposé : on stocke seulement son empreinte. */
    public void changerMotDePasse(String mdp) {
        if (mdp == null || mdp.length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères");
        }
        this.motDePasse = hasher(mdp);
    }

    public String getTelephone() { return telephone; }

    public void setTelephone(String telephone) {
        if (telephone == null || !telephone.trim().matches("[0-9 +]{8,15}")) {
            throw new IllegalArgumentException("Téléphone invalide (8 à 15 chiffres)");
        }
        this.telephone = telephone.trim();
    }

    public boolean isActif() { return actif; }

    public void setActif(boolean actif) { this.actif = actif; }

    public Zone getZone() { return zone; }

    public void setZone(Zone zone) {
        if (zone == null) throw new IllegalArgumentException("La zone est obligatoire");
        this.zone = zone;
    }

    public List<String> getNotifications() { return Collections.unmodifiableList(notifications); }

    private static String hasher(String mdp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(mdp.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
