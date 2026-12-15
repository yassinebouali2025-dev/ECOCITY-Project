package khobzetna.modele;

public class Association extends Receveur {
    private String numeroAgrement;
    private int nbBeneficiaires;

    public Association(String nom, String email, String motDePasse, String telephone, Zone zone,
                       String numeroAgrement, int nbBeneficiaires) {
        super(nom, email, motDePasse, telephone, zone);
        setNumeroAgrement(numeroAgrement);
        setNbBeneficiaires(nbBeneficiaires);
    }

    public String getNumeroAgrement() { return numeroAgrement; }

    public void setNumeroAgrement(String numeroAgrement) {
        if (numeroAgrement == null || numeroAgrement.isBlank()) {
            throw new IllegalArgumentException("Le numéro d'agrément est obligatoire");
        }
        this.numeroAgrement = numeroAgrement.trim();
    }

    public int getNbBeneficiaires() { return nbBeneficiaires; }

    public void setNbBeneficiaires(int nbBeneficiaires) {
        if (nbBeneficiaires <= 0) throw new IllegalArgumentException("Le nombre de bénéficiaires doit être positif");
        this.nbBeneficiaires = nbBeneficiaires;
    }

    @Override
    public Filiere getFiliere() { return Filiere.ASSOCIATION; }

    @Override
    public String getRole() { return "Association"; }

    @Override
    public String afficherProfil() {
        return super.afficherProfil() + "\nAgrément : " + numeroAgrement + "\nBénéficiaires : " + nbBeneficiaires;
    }
}
