package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.ReservationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.openapitools.api.ReservationsApi;
import org.openapitools.model.DemandeReservation;
import org.openapitools.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API REST de réservation et d'annulation. */
@RestController
public class ReservationController {
    private final ReservationService service;

    @Autowired
    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping(ReservationsApi.PATH_RESERVER_TRAJET)
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserverTrajet(@Valid @RequestBody DemandeReservation demande) {
        return service.reserver(demande);
    }

    @GetMapping(ReservationsApi.PATH_CONSULTER_RESERVATION)
    public Reservation consulterReservation(@PathVariable("id") UUID id) {
        return service.consulter(id);
    }

    @DeleteMapping(ReservationsApi.PATH_ANNULER_RESERVATION)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annulerReservation(@PathVariable("id") UUID id) {
        service.annuler(id);
    }
}
