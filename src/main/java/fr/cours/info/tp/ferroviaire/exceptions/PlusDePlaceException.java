package fr.cours.info.tp.ferroviaire.exceptions;

/** Signale qu'aucune place n'est libre sur toute la portion demandée. */
public class PlusDePlaceException extends RegleMetierException {
    public PlusDePlaceException(String message) {
        super(message);
    }
}
