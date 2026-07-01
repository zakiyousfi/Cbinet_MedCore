package tn.clinique.cabinet.enums;

public enum StatutRdv {
    EN_ATTENTE("En attente"),
    CONFIRME("Confirmé"),
    ANNULE("Annulé"),
    TERMINE("Terminé");

    private final String libelle;
    StatutRdv(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }

    @Override public String toString() { return libelle; }
}
