package tn.clinique.cabinet.exceptions;

public class ConflitHoraireException extends CabinetException {
    public ConflitHoraireException(String nomMedecin, String dateHeure) {
        super("Conflit horaire : Dr. " + nomMedecin + " déjà réservé le " + dateHeure);
    }
}
