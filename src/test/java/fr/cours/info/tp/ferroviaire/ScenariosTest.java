package fr.cours.info.tp.ferroviaire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.cours.info.tp.ferroviaire.exceptions.PlusDePlaceException;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import fr.cours.info.tp.ferroviaire.models.DemandeEtape;
import fr.cours.info.tp.ferroviaire.models.DemandeTrajet;
import fr.cours.info.tp.ferroviaire.services.ReseauService;
import fr.cours.info.tp.ferroviaire.services.ReservationService;
import fr.cours.info.tp.ferroviaire.services.TrainService;
import fr.cours.info.tp.ferroviaire.services.TrajetService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openapitools.model.DemandeReservation;
import org.openapitools.model.PositionPlace;
import org.openapitools.model.Reservation;
import org.openapitools.model.Trajet;
import org.openapitools.model.TypeTrain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Scénarios du sujet, joués sur les services et la base de données. */
@SpringBootTest(properties = "ferroviaire.demo=false")
@Transactional
class ScenariosTest {
    private static final LocalDate JOUR = LocalDate.now().plusDays(10);
    private static final LocalDateTime HUIT_HEURES = JOUR.atTime(8, 0);

    @Autowired
    private ReseauService reseau;
    @Autowired
    private TrainService trains;
    @Autowired
    private TrajetService trajets;
    @Autowired
    private ReservationService reservations;
    @Autowired
    private EntityManager em;

    /** Scénario 1 : gare B (Laval), un quai, reliée à deux chemins de fer d'une et deux voies. */
    @BeforeEach
    void construireReseau() {
        reseau.creerGare("Rennes", 6);
        reseau.creerGare("Laval", 1);
        reseau.creerChemin("LM-LAV", 90);
        reseau.ajouterVoie("LM-LAV", 1, 160);
        reseau.associerGare("LM-LAV", "Laval");
        reseau.associerGare("LM-LAV", "Le Mans");
        reseau.creerChemin("LAV-REN", 73);
        reseau.ajouterVoie("LAV-REN", 1, 160);
        reseau.ajouterVoie("LAV-REN", 2, 220);
        reseau.associerGare("LAV-REN", "Laval");
        reseau.associerGare("LAV-REN", "Rennes");
        creerTrain("TER-1", 160, 2);
        creerTrain("TER-2", 160, 2);
        synchroniser();
    }

    @Test
    void scenario1_reseau_enregistre() {
        assertEquals(List.of("Laval", "Le Mans", "Rennes"),
                reseau.listerGares().stream().map(g -> g.getNom()).toList());
        assertEquals(List.of(2, 1), reseau.listerChemins().stream().map(c -> c.voies().size()).toList());
    }

    @Test
    void scenario2_ter_avec_ses_wagons() {
        trains.creer("TER-9", TypeTrain.TER, 160);
        List.of(20, 20, 30).forEach(places -> trains.ajouterWagon("TER-9", places));
        synchroniser();
        assertEquals(List.of(20, 20, 30),
                trains.rechercher("TER-9").getWagons().stream().map(w -> w.getPlaces().size()).toList());
    }

    @Test
    void scenario3_horaires_calcules() {
        Trajet trajet = trajets.creer(aller("TER-1"));
        // 90 km puis 73 km à 160 km/h : 34 min, 3 min d'arrêt, 28 min.
        assertEquals(65, trajet.getDureeMinutes());
        assertEquals(HUIT_HEURES.plusMinutes(34), trajet.getEtapes().get(1).getHeureArrivee().toLocalDateTime());
        assertEquals(HUIT_HEURES.plusMinutes(37), trajet.getEtapes().get(1).getHeureDepart().toLocalDateTime());
        assertEquals(List.of("LM-LAV/1", "LAV-REN/2"), trajets.lister().getFirst().voies());
    }

    @Test
    void scenario4_deux_usagers_dans_le_meme_train() {
        Long id = trajets.creer(retour(HUIT_HEURES, "TER-1")).getId();
        synchroniser();
        assertEquals(1, trajets.rechercher("Rennes", "Laval", JOUR).size());
        assertEquals(1, trajets.rechercher("Rennes", "Le Mans", JOUR).size());
        assertTrue(trajets.rechercher("Le Mans", "Rennes", JOUR).isEmpty());
        assertTrue(trajets.rechercher("Rennes", "Laval", JOUR.plusDays(1)).isEmpty());

        Reservation courte = reserver(id, "Rennes", "Laval", PositionPlace.FENETRE);
        Reservation longue = reserver(id, "Rennes", "Le Mans", PositionPlace.COULOIR);
        assertEquals(PositionPlace.FENETRE, courte.getPosition());
        assertEquals(PositionPlace.COULOIR, longue.getPosition());
        assertThrows(PlusDePlaceException.class, () -> reserver(id, "Rennes", "Laval", PositionPlace.FENETRE));
        // La place du premier usager se libère à Laval.
        assertEquals(courte.getNumeroPlace(),
                reserver(id, "Laval", "Le Mans", PositionPlace.FENETRE).getNumeroPlace());
        assertThrows(PlusDePlaceException.class, () -> reserver(id, "Laval", "Le Mans", PositionPlace.FENETRE));

        reservations.annuler(courte.getId());
        synchroniser();
        assertThrows(RessourceIntrouvableException.class, () -> reservations.consulter(courte.getId()));
        assertEquals(1, trajets.rechercher("Rennes", "Laval", JOUR).getFirst().getPlacesDisponibles());
    }

    @Test
    void reservation_position_indisponible_donne_une_autre_place() {
        Long id = trajets.creer(aller("TER-1")).getId();
        reserver(id, "Le Mans", "Rennes", PositionPlace.FENETRE);
        assertEquals(PositionPlace.COULOIR, reserver(id, "Le Mans", "Rennes", PositionPlace.FENETRE).getPosition());
    }

    @Test
    void reservation_incoherente_refusee() {
        Long id = trajets.creer(aller("TER-1")).getId();
        assertThrows(RegleMetierException.class, () -> reserver(id, "Rennes", "Laval", PositionPlace.FENETRE));
        Long passe = trajets.creer(retour(LocalDateTime.now().minusDays(1), "TER-2")).getId();
        assertThrows(RegleMetierException.class, () -> reserver(passe, "Rennes", "Laval", PositionPlace.FENETRE));
    }

    @Test
    void trajet_reserve_ne_change_plus() {
        Long id = trajets.creer(aller("TER-1")).getId();
        Reservation reservation = reserver(id, "Le Mans", "Laval", PositionPlace.FENETRE);
        assertThrows(RegleMetierException.class, () -> trajets.modifier(id, aller("TER-2")));
        assertThrows(RegleMetierException.class, () -> trajets.supprimer(id));
        reservations.annuler(reservation.getId());
        trajets.supprimer(id);
        synchroniser();
        assertTrue(trajets.lister().isEmpty());
    }

    @Test
    void trajet_modifie() {
        Long id = trajets.creer(aller("TER-1")).getId();
        synchroniser();
        DemandeTrajet demande = trajets.preparerModification(id);
        demande.setDateDepart(HUIT_HEURES.plusHours(1));
        demande.setMatricule("TER-2");
        demande.getEtapes().removeLast();
        trajets.modifier(id, demande);
        synchroniser();
        Trajet modifie = trajets.consulter(id);
        assertEquals("TER-2", modifie.getMatriculeTrain());
        assertEquals("Laval", modifie.getGareArrivee());
        assertEquals(HUIT_HEURES.plusMinutes(94), modifie.getHeureArrivee().toLocalDateTime());
    }

    @Test
    void sens_inverse_sur_voie_unique_refuse() {
        trajets.creer(aller("TER-1"));
        DemandeTrajet croisement = new DemandeTrajet(HUIT_HEURES, "TER-2",
                new DemandeEtape("Laval", 1, 0), new DemandeEtape("Le Mans", 2, 0));
        assertThrows(RegleMetierException.class, () -> trajets.creer(croisement));
        // Une fois la voie libérée, à 8 h 34, le retour passe.
        croisement.setDateDepart(HUIT_HEURES.plusMinutes(34));
        assertEquals(34, trajets.creer(croisement).getDureeMinutes());
    }

    @Test
    void sens_inverse_sur_double_voie_utilise_la_seconde() {
        trajets.creer(aller("TER-1"));
        trajets.creer(new DemandeTrajet(HUIT_HEURES.plusMinutes(40), "TER-2",
                new DemandeEtape("Rennes", 1, 0), new DemandeEtape("Laval", 1, 0)));
        assertEquals(List.of("LAV-REN/1"), trajets.lister().getLast().voies());
    }

    @Test
    void train_deja_occupe_refuse() {
        trajets.creer(aller("TER-1"));
        assertThrows(RegleMetierException.class, () -> trajets.creer(aller("TER-1")));
        assertEquals("TER-2", trajets.creer(aller("TER-2")).getMatriculeTrain());
    }

    @Test
    void trajet_sans_train_cache_aux_usagers() {
        Long id = trajets.creer(aller("")).getId();
        assertThrows(RessourceIntrouvableException.class, () -> trajets.consulter(id));
        assertTrue(trajets.rechercher("Le Mans", "Rennes", JOUR).isEmpty());
    }

    @Test
    void trajet_invalide_refuse() {
        refuser(new DemandeTrajet(HUIT_HEURES, "TER-1", new DemandeEtape("Laval", 1, 0)));
        refuser(new DemandeTrajet(HUIT_HEURES, "TER-1", new DemandeEtape("Laval", 2, 0),
                new DemandeEtape("Rennes", 1, 0)));
        refuser(new DemandeTrajet(null, "TER-1", new DemandeEtape("Laval", 1, 0), new DemandeEtape("Rennes", 1, 0)));
        DemandeTrajet detour = new DemandeTrajet(HUIT_HEURES, "TER-1", new DemandeEtape("Laval", 1, 0),
                new DemandeEtape("Rennes", 1, 0));
        detour.getEtapes().getLast().setCheminsImposes("LM-LAV");
        refuser(detour);
        reseau.creerGare("Brest", 2);
        refuser(new DemandeTrajet(HUIT_HEURES, "TER-1", new DemandeEtape("Laval", 1, 0),
                new DemandeEtape("Brest", 1, 0)));
    }

    @Test
    void elements_utilises_par_un_trajet_proteges() {
        trajets.creer(aller("TER-1"));
        assertThrows(RegleMetierException.class, () -> trains.supprimer("TER-1"));
        assertThrows(RegleMetierException.class, () -> trains.modifier("TER-1", TypeTrain.TER, 200));
        assertThrows(RegleMetierException.class, () -> reseau.supprimerVoie("LM-LAV", 1));
        assertThrows(RegleMetierException.class, () -> reseau.modifierChemin("LM-LAV", 10));
        assertThrows(RegleMetierException.class, () -> reseau.modifierGare("Rennes", "Rennes", 1));
    }

    @Test
    void reseau_modifie_puis_supprime() {
        reseau.creerChemin("LGV", 50);
        reseau.ajouterVoie("LGV", 1, 300);
        reseau.creerChemin("LGV-2", 40);
        reseau.ajouterVoie("LGV-2", 1, 300);
        reseau.associerChemins("LGV", "LGV-2");
        reseau.creerAiguillage("LGV", 1, "LGV-2", 1);
        reseau.modifierGare("Laval", "Laval Ville", 3);
        reseau.modifierChemin("LGV", 55);
        synchroniser();
        assertEquals(List.of("LGV/1 → LGV-2/1"), reseau.listerAiguillages());

        reseau.supprimerChemin("LGV");
        synchroniser();
        assertTrue(reseau.listerAiguillages().isEmpty());
        assertEquals(List.of(), reseau.listerChemins().stream()
                .filter(c -> c.code().equals("LGV-2")).findFirst().orElseThrow().extremites());
        assertTrue(reseau.listerGares().stream().anyMatch(g -> g.getNom().equals("Laval Ville")));
    }

    private void refuser(DemandeTrajet demande) {
        assertThrows(RegleMetierException.class, () -> trajets.creer(demande));
    }

    private DemandeTrajet aller(String matricule) {
        return new DemandeTrajet(HUIT_HEURES, matricule, new DemandeEtape("Le Mans", 1, 0),
                new DemandeEtape("Laval", 1, 3), new DemandeEtape("Rennes", 2, 0));
    }

    private DemandeTrajet retour(LocalDateTime depart, String matricule) {
        return new DemandeTrajet(depart, matricule, new DemandeEtape("Rennes", 2, 0),
                new DemandeEtape("Laval", 1, 3), new DemandeEtape("Le Mans", 1, 0));
    }

    private Reservation reserver(Long trajet, String depart, String arrivee, PositionPlace position) {
        return reservations.reserver(new DemandeReservation(trajet, depart, arrivee, "Camille")
                .positionSouhaitee(position));
    }

    private void creerTrain(String matricule, int vitesse, int places) {
        trains.creer(matricule, TypeTrain.TER, vitesse);
        trains.ajouterWagon(matricule, places);
    }

    /** Écrit en base et vide le cache JPA, pour relire de vraies données. */
    private void synchroniser() {
        em.flush();
        em.clear();
    }
}
