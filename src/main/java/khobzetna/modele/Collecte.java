package khobzetna.modele;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Collecte d'un lot réservé par un receveur : se planifie, s'annule ou se confirme. */
public class Collecte implements Planifiable {
    private static int compteur = 0;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int idCollecte;
    private LocalDateTime dateCollecte;
    private boolean confirmee;
    private boolean annulee;
    private final LotPain lot;
    private final Receveur receveur;

    /** Créée uniquement par Receveur.reserverLot(). */
    Collecte(LotPain lot, Receveur receveur) {
        this.idCollecte = ++compteur;
        this.lot = lot;
        this.receveur = receveur;
    }

    @Override
    public void planifier(LocalDateTime date) {
        verifierModifiable();
        if (date == null) throw new IllegalArgumentException("La date de collecte est obligatoire");
        if (date.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new IllegalArgumentException("La date de collecte ne peut pas être dans le passé");
        }
        this.dateCollecte = date;
        lot.getDonateur().recevoirNotification("Collecte du lot #" + lot.getIdLot()
                + " prévue le " + date.format(FORMAT) + " par " + receveur.getNom());
    }

    /** RG5 : l'annulation remet le lot au statut DISPONIBLE. */
    @Override
    public void annuler() {
        verifierModifiable();
        this.annulee = true;
        lot.setStatut(StatutLot.DISPONIBLE);
        lot.getDonateur().recevoirNotification("La collecte du lot #" + lot.getIdLot()
                + " a été annulée : le lot est de nouveau disponible.");
    }

    /** RG6 : le lot passe à COLLECTE et le donateur reçoit ses éco-points. Retourne les points attribués. */
    public int confirmer() {
        verifierModifiable();
        if (dateCollecte == null) throw new IllegalStateException("Planifiez d'abord la collecte");
        this.confirmee = true;
        lot.setStatut(StatutLot.COLLECTE);
        int points = lot.calculerEcoPoints();
        lot.getDonateur().ajouterPoints(points);
        lot.getDonateur().recevoirNotification("Votre lot #" + lot.getIdLot() + " a été collecté : +"
                + points + " éco-points !");
        return points;
    }

    private void verifierModifiable() {
        if (annulee) throw new IllegalStateException("Cette collecte est déjà annulée");
        if (confirmee) throw new IllegalStateException("Cette collecte est déjà confirmée");
    }

    public boolean isPlanifiee() { return dateCollecte != null && !annulee && !confirmee; }

    public String getStatutLibelle() {
        if (annulee) return "Annulée";
        if (confirmee) return "Confirmée";
        if (dateCollecte != null) return "Planifiée le " + dateCollecte.format(FORMAT);
        return "Réservée (à planifier)";
    }

    public int getIdCollecte() { return idCollecte; }

    public LocalDateTime getDateCollecte() { return dateCollecte; }

    public boolean isConfirmee() { return confirmee; }

    public boolean isAnnulee() { return annulee; }

    public LotPain getLot() { return lot; }

    public Receveur getReceveur() { return receveur; }
}
