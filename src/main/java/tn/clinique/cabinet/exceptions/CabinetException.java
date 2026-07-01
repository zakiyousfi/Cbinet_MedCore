package tn.clinique.cabinet.exceptions;

public class CabinetException extends RuntimeException {
    public CabinetException(String message)                  { super(message); }
    public CabinetException(String message, Throwable cause) { super(message, cause); }
}
