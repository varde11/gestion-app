package fr.cours.info.tp.ferroviaire.exceptions;

/** Signale une demande contraire aux règles métier. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
