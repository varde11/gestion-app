package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.ReseauService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Pages web du cartographe. */
@Controller
public class ReseauViewController {
    private final ReseauService service;

    @Autowired
    public ReseauViewController(ReseauService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String accueil() {
        return "redirect:/ihm/reseau";
    }

    @GetMapping("/ihm/reseau")
    public String afficher(Model model) {
        model.addAttribute("gares", service.listerGares());
        model.addAttribute("chemins", service.listerChemins());
        model.addAttribute("aiguillages", service.listerAiguillages());
        return "ihm_reseau";
    }

    @PostMapping("/ihm/reseau/gares")
    public String creerGare(@RequestParam("nom") String nom, @RequestParam("nombreQuais") int nombreQuais) {
        service.creerGare(nom, nombreQuais);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/gares/modifier")
    public String modifierGare(
            @RequestParam("nom") String nom,
            @RequestParam("nouveauNom") String nouveauNom,
            @RequestParam("nombreQuais") int nombreQuais) {
        service.modifierGare(nom, nouveauNom, nombreQuais);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/gares/supprimer")
    public String supprimerGare(@RequestParam("nom") String nom) {
        service.supprimerGare(nom);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/chemins")
    public String creerChemin(@RequestParam("code") String code, @RequestParam("distanceKm") double distanceKm) {
        service.creerChemin(code, distanceKm);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/chemins/modifier")
    public String modifierChemin(@RequestParam("code") String code, @RequestParam("distanceKm") double distanceKm) {
        service.modifierChemin(code, distanceKm);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/chemins/supprimer")
    public String supprimerChemin(@RequestParam("code") String code) {
        service.supprimerChemin(code);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/voies")
    public String ajouterVoie(
            @RequestParam("code") String code,
            @RequestParam("numero") int numero,
            @RequestParam("vitesseMaxKmh") int vitesseMaxKmh) {
        service.ajouterVoie(code, numero, vitesseMaxKmh);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/voies/supprimer")
    public String supprimerVoie(@RequestParam("code") String code, @RequestParam("numero") int numero) {
        service.supprimerVoie(code, numero);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/chemins/gare")
    public String associerGare(@RequestParam("code") String code, @RequestParam("nom") String nom) {
        service.associerGare(code, nom);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/chemins/raccorder")
    public String associerChemins(@RequestParam("code1") String code1, @RequestParam("code2") String code2) {
        service.associerChemins(code1, code2);
        return "redirect:/ihm/reseau";
    }

    @PostMapping("/ihm/reseau/aiguillages")
    public String creerAiguillage(
            @RequestParam("code1") String code1,
            @RequestParam("numero1") int numero1,
            @RequestParam("code2") String code2,
            @RequestParam("numero2") int numero2) {
        service.creerAiguillage(code1, numero1, code2, numero2);
        return "redirect:/ihm/reseau";
    }
}
