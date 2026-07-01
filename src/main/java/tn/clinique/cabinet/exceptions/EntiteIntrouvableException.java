package tn.clinique.cabinet.exceptions;

public class EntiteIntrouvableException extends CabinetException {
    public EntiteIntrouvableException(String type, Object id) {
        super(type + " introuvable : " + id);
    }
}
