package khobzetna.modele;

public class Menage extends Donateur {
    private int nbPersonnes;

    public Menage(String nom, String email, String motDePasse, String telephone, Zone zone, int nbPersonnes) {
        super(nom, email, motDePasse, telephone, zone);
        setNbPersonnes(nbPersonnes);
    }

    public int getNbPersonnes() { return nbPersonnes; }

    public void setNbPersonnes(int nbPersonnes) {
        if (nbPersonnes <= 0) throw new IllegalArgumentException("Le nombre de personnes doit être positif");
        this.nbPersonnes = nbPersonnes;
    }

    @Override
    public String getRole() { return "Ménage"; }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nNombre de personnes : " + nbPersonnes;
    }
}
