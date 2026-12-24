package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrajetService;
import java.time.LocalDate;
import java.util.List;
import org.openapitools.api.TrajetsApi;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API REST de recherche et de consultation des trajets. */
@RestController
public class TrajetController {
    private final TrajetService service;

    @Autowired
    public TrajetController(TrajetService service) {
        this.service = service;
    }

    @GetMapping(TrajetsApi.PATH_RECHERCHER_TRAJETS)
    public List<Trajet> rechercherTrajets(
            @RequestParam("depart") String depart,
            @RequestParam("arrivee") String arrivee,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.rechercher(depart, arrivee, date);
    }

    @GetMapping(TrajetsApi.PATH_CONSULTER_TRAJET)
    public Trajet consulterTrajet(@PathVariable("id") Long id) {
        return service.consulter(id);
    }
}
