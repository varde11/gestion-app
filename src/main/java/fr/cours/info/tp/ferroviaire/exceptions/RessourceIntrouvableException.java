package fr.cours.info.tp.ferroviaire.exceptions;

/** Signale un élément qui n'existe pas. */
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
