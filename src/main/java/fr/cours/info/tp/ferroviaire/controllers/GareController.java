package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.ReseauService;
import java.util.List;
import org.openapitools.api.GaresApi;
import org.openapitools.model.Gare;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST de consultation des gares. */
@RestController
public class GareController {
    private final ReseauService service;

    @Autowired
    public GareController(ReseauService service) {
        this.service = service;
    }

    @GetMapping(GaresApi.PATH_LISTER_GARES)
    public List<Gare> listerGares() {
        return service.listerGares();
    }
}
