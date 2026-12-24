package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrainService;
import org.openapitools.model.TypeTrain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages web du gérant des trains. */
@Controller
public class TrainViewController {
    private final TrainService service;

    @Autowired
    public TrainViewController(TrainService service) {
        this.service = service;
    }

    @GetMapping("/ihm/trains")
    public String lister(Model model) {
        model.addAttribute("trains", service.lister());
        model.addAttribute("types", TypeTrain.values());
        return "ihm_trains";
    }

    @GetMapping("/ihm/train")
    public String ihmConsulterTrain(
            @RequestParam(value = "matricule", required = true) String matricule, Model model) {
        model.addAttribute("train", service.rechercher(matricule));
        model.addAttribute("types", TypeTrain.values());
        return "ihm_train";
    }

    @PostMapping("/ihm/trains")
    public String creer(
            @RequestParam("matricule") String matricule,
            @RequestParam("type") TypeTrain type,
            @RequestParam("vitesseMaxKmh") int vitesseMaxKmh,
            RedirectAttributes attributs) {
        service.creer(matricule, type, vitesseMaxKmh);
        return retourAuTrain(matricule, attributs);
    }

    @PostMapping("/ihm/trains/modifier")
    public String modifier(
            @RequestParam("matricule") String matricule,
            @RequestParam("type") TypeTrain type,
            @RequestParam("vitesseMaxKmh") int vitesseMaxKmh,
            RedirectAttributes attributs) {
        service.modifier(matricule, type, vitesseMaxKmh);
        return retourAuTrain(matricule, attributs);
    }

    @PostMapping("/ihm/trains/supprimer")
    public String supprimer(@RequestParam("matricule") String matricule) {
        service.supprimer(matricule);
        return "redirect:/ihm/trains";
    }

    @PostMapping("/ihm/trains/wagons")
    public String ajouterWagon(
            @RequestParam("matricule") String matricule,
            @RequestParam("nombrePlaces") int nombrePlaces,
            RedirectAttributes attributs) {
        service.ajouterWagon(matricule, nombrePlaces);
        return retourAuTrain(matricule, attributs);
    }

    @PostMapping("/ihm/trains/wagons/supprimer")
    public String supprimerWagon(
            @RequestParam("matricule") String matricule,
            @RequestParam("numero") int numero,
            RedirectAttributes attributs) {
        service.supprimerWagon(matricule, numero);
        return retourAuTrain(matricule, attributs);
    }

    private static String retourAuTrain(String matricule, RedirectAttributes attributs) {
        attributs.addAttribute("matricule", matricule);
        return "redirect:/ihm/train";
    }
}
