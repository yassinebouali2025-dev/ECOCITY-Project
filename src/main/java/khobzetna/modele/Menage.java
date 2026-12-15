package khobzetna.modele;

// PROVISOIRE : version minimale pour que khobzetna.modele (lots) compile seul.
// A remplacer par la vraie classe de l'équipe (Yassine/Nour) lors de l'intégration.
public class Menage extends Donateur {
    public Menage(String nom, Zone zone) { super(nom, zone); }
    @Override public String getRole() { return "Ménage"; }
}
