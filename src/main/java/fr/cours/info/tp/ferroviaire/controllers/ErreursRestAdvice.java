package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.exceptions.PlusDePlaceException;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import org.openapitools.model.Erreur;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduit les erreurs en réponses JSON pour l'API REST. */
@RestControllerAdvice(annotations = RestController.class)
public class ErreursRestAdvice {
    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Erreur introuvable(RessourceIntrouvableException erreur) {
        return new Erreur("RESSOURCE_INTROUVABLE", erreur.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public Erreur plusDePlace(PlusDePlaceException erreur) {
        return new Erreur("PLUS_DE_PLACE", erreur.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Erreur regleMetier(RegleMetierException erreur) {
        return new Erreur("REQUETE_INVALIDE", erreur.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class,
        MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Erreur requeteInvalide() {
        return new Erreur("REQUETE_INVALIDE", "Un paramètre est absent ou invalide");
    }
}
