package khobzetna.modele;

public class Boulangerie extends Donateur {
    private String matriculeFiscal;

    public Boulangerie(String nom, String email, String motDePasse, String telephone, Zone zone,
                       String matriculeFiscal) {
        super(nom, email, motDePasse, telephone, zone);
        setMatriculeFiscal(matriculeFiscal);
    }

    public String getMatriculeFiscal() { return matriculeFiscal; }

    public void setMatriculeFiscal(String matriculeFiscal) {
        if (matriculeFiscal == null || matriculeFiscal.isBlank()) {
            throw new IllegalArgumentException("Le matricule fiscal est obligatoire");
        }
        this.matriculeFiscal = matriculeFiscal.trim();
    }

    @Override
    public String getRole() { return "Boulangerie"; }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nMatricule fiscal : " + matriculeFiscal;
    }
}
