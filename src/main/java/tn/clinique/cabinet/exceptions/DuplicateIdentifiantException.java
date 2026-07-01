package tn.clinique.cabinet.exceptions;

public class DuplicateIdentifiantException extends CabinetException {
    public DuplicateIdentifiantException(String champ, String valeur) {
        super("Doublon — " + champ + " déjà enregistré : " + valeur);
    }
}
