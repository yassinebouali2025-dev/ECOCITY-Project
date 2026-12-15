package khobzetna.modele;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public abstract class Receveur extends Utilisateur {
    protected Receveur(String nom, Zone zone) { super(nom, zone); }
    public abstract Filiere getFiliere();
}
