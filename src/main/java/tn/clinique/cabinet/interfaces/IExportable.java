package tn.clinique.cabinet.interfaces;

/**
 * Interface pour les entités exportables en format texte.
 * Garantit que l'entité peut générer une représentation exportable.
 */
public interface IExportable {

    /**
     * Exporte l'entité en format texte.
     * @return la représentation textuelle de l'entité
     */
    String exporter();

    /**
     * @return l'en-tête pour l'export (utilisé dans les rapports)
     */
    String getEntete();
}
