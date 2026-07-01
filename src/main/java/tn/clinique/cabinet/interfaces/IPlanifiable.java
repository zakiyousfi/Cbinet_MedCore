package tn.clinique.cabinet.interfaces;

import java.time.LocalDateTime;

/**
 * Interface pour les entités planifiables (rendez-vous, consultations).
 * Garantit que l'entité peut être confirmée, annulée et a une date/heure.
 */
public interface IPlanifiable {

    /**
     * @return la date et heure de l'événement planifié
     */
    LocalDateTime getDateHeure();

    /**
     * @return le statut de l'événement (EN_ATTENTE, CONFIRME, ANNULE, TERMINE)
     */
    String getStatut();

    /**
     * Confirme l'événement planifié.
     */
    void confirmer();

    /**
     * Annule l'événement planifié.
     */
    void annuler();
}
