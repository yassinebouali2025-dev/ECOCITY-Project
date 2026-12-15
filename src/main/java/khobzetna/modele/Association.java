package khobzetna.modele;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public class Association extends Receveur {
    public Association(String nom, Zone zone) { super(nom, zone); }
    @Override public Filiere getFiliere() { return Filiere.ASSOCIATION; }
    @Override public String getRole() { return "Association"; }
}
