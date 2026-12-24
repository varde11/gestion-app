package fr.cours.info.tp.ferroviaire.models;

import java.util.List;
import org.openapitools.model.Trajet;

/** Trajet affiché au gérant des trajets, avec les voies empruntées et le nombre de réservations. */
public record TrajetVue(Trajet trajet, List<String> voies, long reservations) {
}
