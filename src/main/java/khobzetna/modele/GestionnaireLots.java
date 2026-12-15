package khobzetna.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Contient les lots et les receveurs ; orchestre notification, expiration et indicateurs d'impact. */
public class GestionnaireLots {
    private final List<LotPain> lots = new ArrayList<>();
    private final List<Receveur> receveurs = new ArrayList<>();

    public void ajouterReceveur(Receveur r) {
        if (r == null) throw new IllegalArgumentException("Receveur invalide");
        if (!receveurs.contains(r)) receveurs.add(r);
    }

    /** Enregistre le lot puis notifie les receveurs concernés ; retourne le nombre de receveurs notifiés. */
    public int ajouterLot(LotPain lot) {
        if (lot == null) throw new IllegalArgumentException("Lot invalide");
        lots.add(lot);
        return notifierReceveurs(lot);
    }

    /** RG8 : seuls les receveurs actifs de la filière du lot ET de la zone du donateur sont notifiés. */
    public int notifierReceveurs(LotPain lot) {
        Filiere destination = lot.determinerDestination();            // appel polymorphe
        int notifies = 0;
        for (Receveur r : receveurs) {
            if (r.isActif() && r.getFiliere() == destination
                    && r.getZone().estMemeZone(lot.getDonateur().getZone())) {
                Notifiable n = r;                                       // utilisation de l'interface
                n.recevoirNotification("Nouveau lot " + lot.getEtat().toLowerCase() + " de "
                        + lot.getPoidsKg() + " kg disponible (" + lot.getDonateur().getNom() + ")");
                notifies++;
            }
        }
        return notifies;
    }

    /** RG3 : lots DISPONIBLES, de la filière et de la zone du receveur. */
    public List<LotPain> lotsDisponiblesPour(Receveur r) {
        List<LotPain> resultat = new ArrayList<>();
        for (LotPain lot : lots) {
            if (lot.getStatut() == StatutLot.DISPONIBLE
                    && lot.determinerDestination() == r.getFiliere()
                    && r.getZone().estMemeZone(lot.getDonateur().getZone())) {
                resultat.add(lot);
            }
        }
        return resultat;
    }

    /** RG7 : marque comme EXPIRE les lots périmés ; retourne leur nombre. */
    public int verifierExpirations(LocalDateTime maintenant) {
        int n = 0;
        for (LotPain lot : lots) {
            if (lot.estPerime(maintenant)) {                            // polymorphisme
                lot.setStatut(StatutLot.EXPIRE);
                lot.getDonateur().recevoirNotification("Le lot #" + lot.getIdLot() + " a expiré (non réservé après 24 h).");
                n++;
            }
        }
        return n;
    }

    public int verifierExpirations() { return verifierExpirations(LocalDateTime.now()); }

    /** RG9 : CO2 évité (kg) par les lots collectés. */
    public double calculerImpactTotal() {
        double total = 0;
        for (LotPain lot : lots) {
            if (lot.getStatut() == StatutLot.COLLECTE) {
                Valorisable v = lot;                                    // utilisation de l'interface
                total += v.calculerImpactCO2();
            }
        }
        return total;
    }

    /** Kilogrammes sauvés (lots collectés) par filière. */
    public Map<Filiere, Double> kgSauvesParFiliere() {
        Map<Filiere, Double> map = new EnumMap<>(Filiere.class);
        for (Filiere f : Filiere.values()) map.put(f, 0.0);
        for (LotPain lot : lots) {
            if (lot.getStatut() == StatutLot.COLLECTE) {
                map.merge(lot.determinerDestination(), lot.getPoidsKg(), Double::sum);
            }
        }
        return map;
    }

    public double totalKgSauves() {
        return kgSauvesParFiliere().values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public long compter(StatutLot statut) {
        return lots.stream().filter(l -> l.getStatut() == statut).count();
    }

    /** Donateurs classés par éco-points décroissants. */
    public List<Donateur> classementDonateurs() {
        Set<Donateur> donateurs = new LinkedHashSet<>();
        for (LotPain lot : lots) donateurs.add(lot.getDonateur());
        List<Donateur> classement = new ArrayList<>(donateurs);
        classement.sort(Comparator.comparingInt(Donateur::getEcoPoints).reversed());
        return classement;
    }

    public List<LotPain> getLots() { return Collections.unmodifiableList(lots); }

    public List<Receveur> getReceveurs() { return Collections.unmodifiableList(receveurs); }
}
