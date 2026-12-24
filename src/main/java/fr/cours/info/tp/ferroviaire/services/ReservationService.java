package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.EtapeDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.PlaceDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import fr.cours.info.tp.ferroviaire.exceptions.PlusDePlaceException;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.openapitools.model.DemandeReservation;
import org.openapitools.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Règles métier des réservations. */
@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservations;
    private final TrajetRepository trajets;
    private final TrajetService trajetService;

    @Autowired
    public ReservationService(ReservationRepository reservations, TrajetRepository trajets,
            TrajetService trajetService) {
        this.reservations = reservations;
        this.trajets = trajets;
        this.trajetService = trajetService;
    }

    /** Réserve une place libre sur toute la portion, si possible à la position souhaitée. */
    public Reservation reserver(DemandeReservation demande) {
        TrajetDAO trajet = trajets.findAvecVerrou(demande.getTrajetId())
                .filter(t -> t.getTrain() != null)
                .orElseThrow(() -> new RessourceIntrouvableException("Trajet inconnu : " + demande.getTrajetId()));
        EtapeDAO montee = trajetService.etape(trajet, demande.getGareDepart());
        EtapeDAO descente = trajetService.etape(trajet, demande.getGareArrivee());
        verifier(montee.getOrdre() < descente.getOrdre(), "Le trajet ne va pas dans ce sens");
        verifier(montee.getHeureDepart().isAfter(LocalDateTime.now()), "Le train est déjà parti");
        verifier(!demande.getNomUsager().isBlank(), "Le nom de l'usager est obligatoire");

        List<PlaceDAO> libres = trajetService.placesLibres(trajet, montee, descente);
        PlaceDAO place = libres.stream()
                .filter(p -> p.getPosition() == demande.getPositionSouhaitee()).findFirst()
                .or(() -> libres.stream().findFirst())
                .orElseThrow(() -> new PlusDePlaceException("Plus aucune place libre sur cette portion"));

        ReservationDAO reservation = new ReservationDAO();
        reservation.setNomUsager(demande.getNomUsager().strip());
        reservation.setTrajet(trajet);
        reservation.setPlace(place);
        reservation.setMontee(montee);
        reservation.setDescente(descente);
        return ApiMapper.versReservation(reservations.save(reservation));
    }

    @Transactional(readOnly = true)
    public Reservation consulter(UUID id) {
        return ApiMapper.versReservation(trouver(id));
    }

    /** Annule une réservation, ce qui libère la place. */
    public void annuler(UUID id) {
        reservations.delete(trouver(id));
    }

    private ReservationDAO trouver(UUID id) {
        return reservations.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation inconnue : " + id));
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new RegleMetierException(message);
        }
    }
}
