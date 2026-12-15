package khobzetna.modele;

import java.time.LocalDateTime;

/** Contrat : une opération qui peut être planifiée puis annulée. */
public interface Planifiable {
    void planifier(LocalDateTime date);

    void annuler();
}
