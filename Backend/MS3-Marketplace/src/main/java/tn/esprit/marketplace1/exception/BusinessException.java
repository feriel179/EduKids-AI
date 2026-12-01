package tn.esprit.marketplace1.exception;

/** Violation d'une règle métier (ex : réserver une annonce déjà vendue). Renvoie 409. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
