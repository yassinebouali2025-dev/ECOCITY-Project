package khobzetna.modele;

public class Administrateur extends Utilisateur {

    public Administrateur(String nom, String email, String motDePasse, String telephone, Zone zone) {
        super(nom, email, motDePasse, telephone, zone);
    }

    /** Désactive un compte (RG10) ; un administrateur ne peut pas se désactiver lui-même. */
    public void desactiverCompte(Utilisateur u) {
        if (u == null) throw new IllegalArgumentException("Utilisateur invalide");
        if (u == this) throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte");
        u.setActif(false);
    }

    public void reactiverCompte(Utilisateur u) {
        if (u == null) throw new IllegalArgumentException("Utilisateur invalide");
        u.setActif(true);
    }

    /** CO2 total évité (kg) sur l'ensemble des lots collectés. */
    public double consulterImpactGlobal(GestionnaireLots g) {
        return g.calculerImpactTotal();
    }

    @Override
    public String getRole() { return "Administrateur"; }
}
