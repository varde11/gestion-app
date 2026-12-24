package fr.cours.info.tp.ferroviaire.models;

import java.util.List;

/** Chemin de fer affiché dans les pages web. */
public record CheminVue(String code, double distanceKm, List<String> extremites, List<VoieVue> voies) {
}
