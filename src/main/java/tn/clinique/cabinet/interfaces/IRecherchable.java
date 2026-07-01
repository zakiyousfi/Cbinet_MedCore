package tn.clinique.cabinet.interfaces;

import java.util.List;

/**
 * Interface pour les services offrant des capacités de recherche et filtrage.
 * Garantit que les entités peuvent être recherchées par mots-clés et triées.
 */
public interface IRecherchable<T> {

    /**
     * Recherche une entité par mot-clé (nom, prénom, pathologie, etc.).
     * @param motCle le mot-clé de recherche
     * @return la liste des entités correspondantes
     */
    List<T> rechercher(String motCle);

    /**
     * Récupère toutes les entités triées.
     * @return la liste triée de toutes les entités
     */
    List<T> getTousTries();

    /**
     * Compte le nombre total d'entités.
     * @return le nombre d'entités
     */
    long getNombre();
}
