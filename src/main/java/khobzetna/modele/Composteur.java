package khobzetna.modele;

public class Composteur extends Receveur {
    private double capaciteKg;

    public Composteur(String nom, String email, String motDePasse, String telephone, Zone zone, double capaciteKg) {
        super(nom, email, motDePasse, telephone, zone);
        setCapaciteKg(capaciteKg);
    }

    public double getCapaciteKg() { return capaciteKg; }

    public void setCapaciteKg(double capaciteKg) {
        if (capaciteKg <= 0) throw new IllegalArgumentException("La capacité doit être strictement positive");
        this.capaciteKg = capaciteKg;
    }

    @Override
    public Filiere getFiliere() { return Filiere.COMPOSTEUR; }

    @Override
    public String getRole() { return "Composteur"; }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nCapacité : " + capaciteKg + " kg";
    }
}
