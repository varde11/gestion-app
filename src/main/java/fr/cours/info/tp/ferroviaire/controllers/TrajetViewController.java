package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.cartographie.exceptions.CartographieException;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import fr.cours.info.tp.ferroviaire.models.DemandeEtape;
import fr.cours.info.tp.ferroviaire.models.DemandeTrajet;
import fr.cours.info.tp.ferroviaire.services.ReseauService;
import fr.cours.info.tp.ferroviaire.services.TrainService;
import fr.cours.info.tp.ferroviaire.services.TrajetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Pages web du gérant des trajets. */
@Controller
public class TrajetViewController {
    /** Nombre de lignes d'étapes proposées dans le formulaire. */
    private static final int NOMBRE_ETAPES_SAISIE = 6;

    private final TrajetService service;
    private final ReseauService reseauService;
    private final TrainService trainService;

    @Autowired
    public TrajetViewController(TrajetService service, ReseauService reseauService, TrainService trainService) {
        this.service = service;
        this.reseauService = reseauService;
        this.trainService = trainService;
    }

    @GetMapping("/ihm/trajets")
    public String lister(Model model) {
        model.addAttribute("trajets", service.lister());
        return "ihm_trajets";
    }

    @GetMapping("/ihm/trajets/saisie")
    public String saisir(@RequestParam(value = "id", required = false) Long id, Model model) {
        DemandeTrajet demande = id == null ? new DemandeTrajet() : service.preparerModification(id);
        return afficherFormulaire(id, demande, model);
    }

    @PostMapping("/ihm/trajets")
    public String enregistrer(
            @RequestParam(value = "id", required = false) Long id,
            @ModelAttribute("demande") DemandeTrajet demande, BindingResult saisie, Model model) {
        if (saisie.hasErrors()) {
            model.addAttribute("erreur", "Une valeur est absente ou invalide");
            return afficherFormulaire(id, demande, model);
        }
        try {
            if (id == null) {
                service.creer(demande);
            } else {
                service.modifier(id, demande);
            }
        } catch (RegleMetierException | RessourceIntrouvableException | CartographieException erreur) {
            model.addAttribute("erreur", erreur.getMessage());
            return afficherFormulaire(id, demande, model);
        }
        return "redirect:/ihm/trajets";
    }

    @PostMapping("/ihm/trajets/supprimer")
    public String supprimer(@RequestParam("id") Long id) {
        service.supprimer(id);
        return "redirect:/ihm/trajets";
    }

    private String afficherFormulaire(Long id, DemandeTrajet demande, Model model) {
        while (demande.getEtapes().size() < NOMBRE_ETAPES_SAISIE) {
            demande.getEtapes().add(new DemandeEtape());
        }
        model.addAttribute("id", id);
        model.addAttribute("demande", demande);
        model.addAttribute("gares", reseauService.listerGares());
        model.addAttribute("trains", trainService.lister());
        return "ihm_trajet_saisie";
    }
}
