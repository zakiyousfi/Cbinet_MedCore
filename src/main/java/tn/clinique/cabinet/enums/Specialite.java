package tn.clinique.cabinet.enums;

public enum Specialite {
    GENERALISTE("Médecine Générale"),
    CARDIOLOGUE("Cardiologie"),
    DERMATOLOGUE("Dermatologie"),
    PEDIATRE("Pédiatrie"),
    NEUROLOGUE("Neurologie"),
    OPHTALMOLOGUE("Ophtalmologie"),
    CHIRURGIEN("Chirurgie"),
    RADIOLOGUE("Radiologie"),
    GASTROLOGUE("Gastroentérologie"),
    ORTHOPEDISTE("Orthopédie"),
    PSYCHIATRE("Psychiatrie"),
    GYNECOLOGUE("Gynécologie"),
    UROLOGUE("Urologie");

    private final String libelle;
    Specialite(String libelle) { this.libelle = libelle; }
    public String getLibelle()  { return libelle; }

    @Override public String toString() { return libelle; }
}
