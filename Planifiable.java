package modele;

import java.time.LocalDateTime;

/**
 * Définit les opérations de planification d'une collecte.
 */
public interface Planifiable {

    /**
     * Planifie l'opération à la date et à l'heure indiquées.
     *
     * @param date date et heure prévues
     */
    void planifier(LocalDateTime date);

    /**
     * Annule la planification.
     */
    void annuler();
}
