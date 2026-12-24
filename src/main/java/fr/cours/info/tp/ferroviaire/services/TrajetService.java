package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.CheminDeFerDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.EtapeDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ExtremiteDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.PlaceDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.CheminDeFerRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import fr.cours.info.tp.ferroviaire.cartographie.models.CheminDeFer;
import fr.cours.info.tp.ferroviaire.cartographie.services.CartographieService;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import fr.cours.info.tp.ferroviaire.models.DemandeEtape;
import fr.cours.info.tp.ferroviaire.models.DemandeTrajet;
import fr.cours.info.tp.ferroviaire.models.TrajetVue;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Règles métier des trajets : itinéraire, choix des voies, horaires et places libres. */
@Service
@Transactional
public class TrajetService {
    private final TrajetRepository trajets;
    private final GareRepository gares;
    private final CheminDeFerRepository chemins;
    private final TrainRepository trains;
    private final ReservationRepository reservations;
    private final ReseauService reseauService;

    @Autowired
    public TrajetService(TrajetRepository trajets, GareRepository gares, CheminDeFerRepository chemins,
            TrainRepository trains, ReservationRepository reservations, ReseauService reseauService) {
        this.trajets = trajets;
        this.gares = gares;
        this.chemins = chemins;
        this.trains = trains;
        this.reservations = reservations;
        this.reseauService = reseauService;
    }

    /** Crée un trajet et calcule ses voies et ses horaires. */
    public Trajet creer(DemandeTrajet demande) {
        TrajetDAO trajet = new TrajetDAO();
        appliquer(demande, trajet);
        trajets.save(trajet);
        return decrireEnEntier(trajet);
    }

    /** Remplace la date, le train et les étapes d'un trajet encore sans réservation. */
    public Trajet modifier(Long id, DemandeTrajet demande) {
        TrajetDAO trajet = trouverModifiable(id);
        appliquer(demande, trajet);
        return decrireEnEntier(trajet);
    }

    public void supprimer(Long id) {
        trajets.delete(trouverModifiable(id));
    }

    @Transactional(readOnly = true)
    public List<TrajetVue> lister() {
        return trajets.findAllByOrderByDateDepart().stream().map(trajet -> new TrajetVue(
                decrireEnEntier(trajet),
                trajet.getEtapes().stream().flatMap(e -> e.getVoies().stream()).map(ApiMapper::libelle).toList(),
                reservations.countByTrajet(trajet))).toList();
    }

    /** Prépare la modification d'un trajet existant. */
    @Transactional(readOnly = true)
    public DemandeTrajet preparerModification(Long id) {
        TrajetDAO trajet = trouver(id);
        DemandeTrajet demande = new DemandeTrajet(trajet.getDateDepart(),
                trajet.getTrain() == null ? "" : trajet.getTrain().getMatricule());
        for (EtapeDAO etape : trajet.getEtapes()) {
            DemandeEtape copie =
                    new DemandeEtape(etape.getGare().getNom(), etape.getQuai(), etape.getArretMinutes());
            copie.setCheminsImposes(etape.getCheminsImposes());
            demande.getEtapes().add(copie);
        }
        return demande;
    }

    /** Consulte un trajet ouvert aux usagers, donc avec un train. */
    @Transactional(readOnly = true)
    public Trajet consulter(Long id) {
        TrajetDAO trajet = trouver(id);
        if (trajet.getTrain() == null) {
            throw new RessourceIntrouvableException("Trajet inconnu : " + id);
        }
        return decrireEnEntier(trajet);
    }

    /** Cherche les trajets qui relient deux gares à une date donnée. */
    @Transactional(readOnly = true)
    public List<Trajet> rechercher(String depart, String arrivee, LocalDate date) {
        trouverGare(depart);
        trouverGare(arrivee);
        verifier(!depart.equals(arrivee), "Les gares de départ et d'arrivée sont identiques");
        return trajets.rechercher(depart, arrivee, date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream()
                .map(trajet -> decrire(trajet, etape(trajet, depart), etape(trajet, arrivee))).toList();
    }

    /** Places libres sur toute la portion, dans l'ordre des wagons. */
    List<PlaceDAO> placesLibres(TrajetDAO trajet, EtapeDAO montee, EtapeDAO descente) {
        if (trajet.getTrain() == null) {
            return List.of();
        }
        Set<Long> occupees = trajet.getId() == null ? Set.of()
                : reservations.placesOccupees(trajet, montee.getOrdre(), descente.getOrdre());
        return trajet.getTrain().getWagons().stream().flatMap(wagon -> wagon.getPlaces().stream())
                .filter(place -> !occupees.contains(place.getId())).toList();
    }

    /** Étape d'un trajet dans une gare. */
    EtapeDAO etape(TrajetDAO trajet, String gare) {
        return trajet.getEtapes().stream().filter(e -> e.getGare().getNom().equals(gare)).findFirst()
                .orElseThrow(() -> new RegleMetierException("Le trajet ne passe pas par la gare " + gare));
    }

    private Trajet decrireEnEntier(TrajetDAO trajet) {
        return decrire(trajet, trajet.getEtapes().getFirst(), trajet.getEtapes().getLast());
    }

    private Trajet decrire(TrajetDAO trajet, EtapeDAO montee, EtapeDAO descente) {
        return ApiMapper.versTrajet(trajet, montee, descente, placesLibres(trajet, montee, descente).size());
    }

    private void appliquer(DemandeTrajet demande, TrajetDAO trajet) {
        verifier(demande.getDateDepart() != null, "La date de départ est obligatoire");
        TrainDAO train = trouverTrain(demande.getMatricule());
        List<EtapeDAO> etapes = planifier(demande, train, trajet);
        verifierTrainDisponible(train, demande.getDateDepart(), etapes.getLast().getHeureArrivee(), trajet);
        trajet.setDateDepart(demande.getDateDepart());
        trajet.setTrain(train);
        trajet.getEtapes().clear();
        trajet.getEtapes().addAll(etapes);
    }

    private List<EtapeDAO> planifier(DemandeTrajet demande, TrainDAO train, TrajetDAO trajet) {
        List<DemandeEtape> demandes = demande.getEtapes().stream()
                .filter(e -> e.getGare() != null && !e.getGare().isBlank()).toList();
        verifier(demandes.size() >= 2, "Un trajet relie au moins deux gares");
        verifier(demandes.stream().map(DemandeEtape::getGare).distinct().count() == demandes.size(),
                "Un trajet ne passe qu'une fois par chaque gare");

        CartographieService cartographie = reseauService.chargerCartographie();
        List<EtapeDAO> etapes = new ArrayList<>();
        for (DemandeEtape demandee : demandes) {
            EtapeDAO etape = creerEtape(demandee, trajet, etapes.size());
            if (etapes.isEmpty()) {
                etape.setHeureDepart(demande.getDateDepart());
            } else {
                EtapeDAO precedente = etapes.getLast();
                List<CheminDeFerDAO> parcours = trouverParcours(cartographie, precedente, etape);
                choisirVoies(parcours, precedente, etape, train, trajet);
                etape.setHeureDepart(etape.getHeureArrivee().plusMinutes(etape.getArretMinutes()));
            }
            etapes.add(etape);
        }
        etapes.getLast().setHeureDepart(null);
        return etapes;
    }

    private EtapeDAO creerEtape(DemandeEtape demandee, TrajetDAO trajet, int ordre) {
        GareDAO gare = trouverGare(demandee.getGare());
        verifier(demandee.getQuai() >= 1 && demandee.getQuai() <= gare.getNombreQuais(),
                "La gare " + gare.getNom() + " n'a pas de quai " + demandee.getQuai());
        verifier(demandee.getArretMinutes() >= 0, "La durée d'arrêt ne peut pas être négative");
        EtapeDAO etape = new EtapeDAO();
        etape.setTrajet(trajet);
        etape.setOrdre(ordre);
        etape.setGare(gare);
        etape.setQuai(demandee.getQuai());
        etape.setArretMinutes(demandee.getArretMinutes());
        etape.setCheminsImposes(demandee.getCheminsImposes());
        return etape;
    }

    /** Chemins imposés par le gérant ou, à défaut, itinéraire le plus court. */
    private List<CheminDeFerDAO> trouverParcours(CartographieService cartographie, EtapeDAO depart, EtapeDAO arrivee) {
        String imposes = arrivee.getCheminsImposes();
        List<String> codes;
        if (imposes == null || imposes.isBlank()) {
            codes = cartographie.rechercherItineraire(depart.getGare().getNom(), arrivee.getGare().getNom())
                    .orElseThrow(() -> new RegleMetierException("Aucun chemin de fer ne relie "
                            + depart.getGare().getNom() + " à " + arrivee.getGare().getNom()))
                    .chemins().stream().map(CheminDeFer::getId).toList();
        } else {
            codes = Arrays.stream(imposes.split(",")).map(String::strip).toList();
        }
        List<CheminDeFerDAO> parcours = codes.stream().map(code -> chemins.findByCode(code)
                .orElseThrow(() -> new RessourceIntrouvableException("Chemin de fer inconnu : " + code))).toList();
        Long position = depart.getGare().getId();
        for (CheminDeFerDAO chemin : parcours) {
            position = sortie(chemin, position);
        }
        verifier(arrivee.getGare().getId().equals(position),
                "Les chemins imposés ne mènent pas à " + arrivee.getGare().getNom());
        return parcours;
    }

    /**
     * Choisit pour chaque chemin la voie la plus rapide, en écartant celles où un autre train
     * circule en sens inverse au même moment, puis en déduit l'heure d'arrivée.
     */
    private void choisirVoies(List<CheminDeFerDAO> parcours, EtapeDAO depart, EtapeDAO arrivee, TrainDAO train,
            TrajetDAO trajet) {
        Set<Long> ecartees = new HashSet<>();
        while (true) {
            List<VoieDAO> voies = parcours.stream().map(chemin -> chemin.getVoies().stream()
                    .filter(voie -> !ecartees.contains(voie.getId()))
                    .max(Comparator.comparingInt(VoieDAO::getVitesseMaxKmh))
                    .orElseThrow(() -> new RegleMetierException(
                            "Aucune voie libre dans ce sens sur " + chemin.getCode() + " à cet horaire"))).toList();
            LocalDateTime debut = depart.getHeureDepart();
            LocalDateTime fin = debut.plusMinutes(dureeMinutes(voies, train));
            Map<Long, Long> entrees = entrees(depart.getGare(), voies);
            List<Long> enConflit = voies.stream()
                    .filter(voie -> estPriseEnSensInverse(voie, entrees.get(voie.getId()), debut, fin, trajet))
                    .map(VoieDAO::getId).toList();
            if (enConflit.isEmpty()) {
                arrivee.getVoies().addAll(voies);
                arrivee.setHeureArrivee(fin);
                return;
            }
            ecartees.addAll(enConflit);
        }
    }

    /** Durée arrondie à la minute supérieure, à la vitesse permise par la voie et par le train. */
    private static long dureeMinutes(List<VoieDAO> voies, TrainDAO train) {
        double heures = voies.stream().mapToDouble(voie -> {
            int vitesse = train == null ? voie.getVitesseMaxKmh()
                    : Math.min(voie.getVitesseMaxKmh(), train.getVitesseMaxKmh());
            return voie.getCheminDeFer().getDistanceKm() / vitesse;
        }).sum();
        return (long) Math.ceil(heures * 60);
    }

    private boolean estPriseEnSensInverse(VoieDAO voie, Long entree, LocalDateTime debut, LocalDateTime fin,
            TrajetDAO trajet) {
        return trajets.etapesParVoie(voie).stream()
                .filter(autre -> !autre.getTrajet().equals(trajet))
                .anyMatch(autre -> {
                    EtapeDAO precedente = autre.getTrajet().getEtapes().get(autre.getOrdre() - 1);
                    return precedente.getHeureDepart().isBefore(fin) && debut.isBefore(autre.getHeureArrivee())
                            && !entrees(precedente.getGare(), autre.getVoies()).get(voie.getId()).equals(entree);
                });
    }

    /** Pour chaque voie, l'extrémité par laquelle le train y entre : elle donne le sens de circulation. */
    private static Map<Long, Long> entrees(GareDAO depart, List<VoieDAO> voies) {
        Map<Long, Long> entrees = new HashMap<>();
        Long position = depart.getId();
        for (VoieDAO voie : voies) {
            entrees.put(voie.getId(), position);
            position = sortie(voie.getCheminDeFer(), position);
        }
        return entrees;
    }

    private static Long sortie(CheminDeFerDAO chemin, Long entree) {
        List<Long> extremites = chemin.getExtremites().stream().map(ExtremiteDAO::getId).toList();
        verifier(extremites.size() == 2 && extremites.contains(entree),
                "Le chemin de fer " + chemin.getCode() + " ne suit pas le précédent");
        return extremites.get(0).equals(entree) ? extremites.get(1) : extremites.get(0);
    }

    private void verifierTrainDisponible(TrainDAO train, LocalDateTime debut, LocalDateTime fin, TrajetDAO trajet) {
        if (train == null) {
            return;
        }
        boolean occupe = trajets.findByTrain(train).stream().filter(autre -> !autre.equals(trajet))
                .anyMatch(autre -> autre.getDateDepart().isBefore(fin)
                        && debut.isBefore(autre.getEtapes().getLast().getHeureArrivee()));
        verifier(!occupe, "Le train " + train.getMatricule() + " effectue déjà un trajet à cet horaire");
    }

    private TrajetDAO trouver(Long id) {
        return trajets.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Trajet inconnu : " + id));
    }

    private TrajetDAO trouverModifiable(Long id) {
        TrajetDAO trajet = trajets.findAvecVerrou(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Trajet inconnu : " + id));
        verifier(!reservations.existsByTrajet(trajet), "Des usagers ont réservé ce trajet : il ne peut plus changer");
        return trajet;
    }

    private GareDAO trouverGare(String nom) {
        return gares.findByNom(nom).orElseThrow(() -> new RessourceIntrouvableException("Gare inconnue : " + nom));
    }

    private TrainDAO trouverTrain(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            return null;
        }
        TrainDAO train = trains.findByMatricule(matricule);
        if (train == null) {
            throw new RessourceIntrouvableException("Aucun train avec le matricule " + matricule);
        }
        return train;
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new RegleMetierException(message);
        }
    }
}
