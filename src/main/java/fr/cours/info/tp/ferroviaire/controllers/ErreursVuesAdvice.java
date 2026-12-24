package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.cartographie.exceptions.CartographieException;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Affiche les erreurs en haut de la page web concernée. */
@ControllerAdvice(assignableTypes = {ReseauViewController.class, TrainViewController.class, TrajetViewController.class})
public class ErreursVuesAdvice {
    @ExceptionHandler({RegleMetierException.class, RessourceIntrouvableException.class, CartographieException.class})
    public String erreurMetier(RuntimeException erreur, HttpServletRequest requete, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", erreur.getMessage());
        return "redirect:" + section(requete);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public String saisieInvalide(HttpServletRequest requete, RedirectAttributes attributs) {
        attributs.addFlashAttribute("erreur", "Une valeur est absente ou invalide");
        return "redirect:" + section(requete);
    }

    private static String section(HttpServletRequest requete) {
        String uri = requete.getRequestURI();
        if (uri.contains("/ihm/trajet")) {
            return "/ihm/trajets";
        }
        return uri.contains("/ihm/train") ? "/ihm/trains" : "/ihm/reseau";
    }
}
