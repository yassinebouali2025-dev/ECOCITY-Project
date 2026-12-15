package khobzetna.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Cerveau de la gestion des lots : il contient les lots et les receveurs.
 * Il manipule uniquement des LotPain (type abstrait) : c'est le polymorphisme.
 */
public class GestionnaireLots {

    private final List<LotPain> lots = new ArrayList<>();
    private final List<Receveur> receveurs = new ArrayList<>();
    private int prochainId = 1;

    public void ajouterReceveur(Receveur r) {
        if (r == null) {
            throw new IllegalArgumentException("Le receveur est obligatoire.");
        }
        if (!receveurs.contains(r)) {
            receveurs.add(r);
        }
    }

    /**
     * Enregistre le lot (statut DISPONIBLE, identifiant attribué ici),
     * puis notifie les receveurs concernés.
     * @return le nombre de receveurs notifiés (0 = lot en attente d'un receveur)
     */
    public int ajouterLot(LotPain lot) {
        if (lot == null) {
            throw new IllegalArgumentException("Le lot est obligatoire.");
        }
        if (lots.contains(lot)) {
            throw new IllegalArgumentException("Ce lot est déjà enregistré.");
        }
        lot.setIdLot(prochainId++);
        lots.add(lot);
        return notifierReceveurs(lot);
    }

    /**
     * RG8 : seuls les receveurs de la filière du lot ET de la zone du donateur
     * sont notifiés. L'appel passe par l'interface Notifiable.
     */
    public int notifierReceveurs(LotPain lot) {
        Filiere filiere = lot.determinerDestination();          // appel polymorphe
        int nombre = 0;
        for (Receveur r : receveurs) {
            if (correspond(r, lot)) {
                Notifiable destinataire = r;
                destinataire.recevoirNotification("Nouveau lot de " + lot.getPoidsKg()
                        + " kg disponible pour la filière " + filiere + ".");
                nombre++;
            }
        }
        return nombre;
    }

    /** RG3 : lots DISPONIBLES de la filière et de la zone du receveur. */
    public List<LotPain> lotsDisponiblesPour(Receveur r) {
        List<LotPain> resultat = new ArrayList<>();
        for (LotPain lot : lots) {
            if (lot.getStatut() == StatutLot.DISPONIBLE && correspond(r, lot)) {
                resultat.add(lot);
            }
        }
        return resultat;
    }

    /** RG7 : passe à EXPIRE les lots concernés (utilise l'heure actuelle). */
    public void verifierExpirations() {
        verifierExpirations(LocalDateTime.now());
    }

    /** Même chose avec une heure donnée (pratique pour les tests). */
    public void verifierExpirations(LocalDateTime maintenant) {
        for (LotPain lot : lots) {
            if (lot.doitExpirer(maintenant)) {
                lot.setStatut(StatutLot.EXPIRE);
            }
        }
    }

    /** CO2 total évité (RG9) : somme sur les lots déjà COLLECTES. */
    public double calculerImpactTotal() {
        double total = 0;
        for (LotPain lot : lots) {
            if (lot.getStatut() == StatutLot.COLLECTE) {
                total += lot.calculerImpactCO2();               // appel polymorphe
            }
        }
        return total;
    }

    /** Donateurs ayant déclaré au moins un lot, du plus d'éco-points au moins. */
    public List<Donateur> classementDonateurs() {
        Set<Donateur> distincts = new LinkedHashSet<>();
        for (LotPain lot : lots) {
            distincts.add(lot.getDonateur());
        }
        List<Donateur> classement = new ArrayList<>(distincts);
        classement.sort(Comparator.comparingInt(Donateur::getEcoPoints).reversed());
        return classement;
    }

    public List<LotPain> getLots() {
        return Collections.unmodifiableList(lots);
    }

    /** Même filière ET même zone (règle commune à RG3 et RG8). */
    private boolean correspond(Receveur r, LotPain lot) {
        return r.getFiliere() == lot.determinerDestination()
                && r.getZone().estMemeZone(lot.getDonateur().getZone());
    }
}
