package khobzetna.modele;

public class Eleveur extends Receveur {
    private String typeBetail;
    private double capaciteKg;

    public Eleveur(String nom, String email, String motDePasse, String telephone, Zone zone,
                   String typeBetail, double capaciteKg) {
        super(nom, email, motDePasse, telephone, zone);
        setTypeBetail(typeBetail);
        setCapaciteKg(capaciteKg);
    }

    public String getTypeBetail() { return typeBetail; }

    public void setTypeBetail(String typeBetail) {
        if (typeBetail == null || typeBetail.isBlank()) throw new IllegalArgumentException("Le type de bétail est obligatoire");
        this.typeBetail = typeBetail.trim();
    }

    public double getCapaciteKg() { return capaciteKg; }

    public void setCapaciteKg(double capaciteKg) {
        if (capaciteKg <= 0) throw new IllegalArgumentException("La capacité doit être strictement positive");
        this.capaciteKg = capaciteKg;
    }

    @Override
    public Filiere getFiliere() { return Filiere.ELEVEUR; }

    @Override
    public String getRole() { return "Éleveur"; }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nBétail : " + typeBetail + "\nCapacité : " + capaciteKg + " kg";
    }
}
