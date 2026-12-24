package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.EtapeDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.openapitools.model.Etape;
import org.openapitools.model.Gare;
import org.openapitools.model.Place;
import org.openapitools.model.Reservation;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.openapitools.model.Wagon;

/** Convertit les tables de la base en modèles de l'API. */
final class ApiMapper {
    private static final ZoneId FUSEAU = ZoneId.of("Europe/Paris");

    private ApiMapper() {
    }

    static Gare versGare(GareDAO gare) {
        return new Gare(gare.getId(), gare.getNom(), gare.getNombreQuais());
    }

    static Train versTrain(TrainDAO train) {
        return new Train(train.getMatricule(), train.getWagons().stream()
                .map(wagon -> new Wagon(wagon.getNumero(), wagon.getPlaces().stream()
                        .map(place -> new Place(place.getNumero(), place.getPosition())).toList()))
                .toList())
                .type(train.getType())
                .vitesseMaxKmh(train.getVitesseMaxKmh());
    }

    /** Décrit la portion d'un trajet comprise entre deux étapes. */
    static Trajet versTrajet(TrajetDAO trajet, EtapeDAO montee, EtapeDAO descente, int placesDisponibles) {
        Trajet resultat = new Trajet()
                .id(trajet.getId())
                .gareDepart(montee.getGare().getNom())
                .quaiDepart(montee.getQuai())
                .heureDepart(heure(montee.getHeureDepart()))
                .gareArrivee(descente.getGare().getNom())
                .quaiArrivee(descente.getQuai())
                .heureArrivee(heure(descente.getHeureArrivee()))
                .dureeMinutes(dureeMinutes(montee, descente))
                .placesDisponibles(placesDisponibles)
                .etapes(trajet.getEtapes().stream()
                        .filter(e -> e.getOrdre() >= montee.getOrdre() && e.getOrdre() <= descente.getOrdre())
                        .map(ApiMapper::versEtape).toList());
        if (trajet.getTrain() != null) {
            resultat.matriculeTrain(trajet.getTrain().getMatricule()).typeTrain(trajet.getTrain().getType());
        }
        return resultat;
    }

    static Reservation versReservation(ReservationDAO reservation) {
        EtapeDAO montee = reservation.getMontee();
        EtapeDAO descente = reservation.getDescente();
        return new Reservation()
                .id(reservation.getId())
                .trajetId(reservation.getTrajet().getId())
                .nomUsager(reservation.getNomUsager())
                .matriculeTrain(reservation.getTrajet().getTrain().getMatricule())
                .gareDepart(montee.getGare().getNom())
                .quaiDepart(montee.getQuai())
                .heureDepart(heure(montee.getHeureDepart()))
                .gareArrivee(descente.getGare().getNom())
                .heureArrivee(heure(descente.getHeureArrivee()))
                .numeroWagon(reservation.getPlace().getWagon().getNumero())
                .numeroPlace(reservation.getPlace().getNumero())
                .position(reservation.getPlace().getPosition());
    }

    static int dureeMinutes(EtapeDAO montee, EtapeDAO descente) {
        return (int) Duration.between(montee.getHeureDepart(), descente.getHeureArrivee()).toMinutes();
    }

    static String libelle(VoieDAO voie) {
        return voie.getCheminDeFer().getCode() + "/" + voie.getNumero();
    }

    private static Etape versEtape(EtapeDAO etape) {
        return new Etape(etape.getOrdre(), etape.getGare().getNom(), etape.getQuai())
                .heureArrivee(heure(etape.getHeureArrivee()))
                .heureDepart(heure(etape.getHeureDepart()));
    }

    private static OffsetDateTime heure(LocalDateTime heure) {
        return heure == null ? null : heure.atZone(FUSEAU).toOffsetDateTime();
    }
}
