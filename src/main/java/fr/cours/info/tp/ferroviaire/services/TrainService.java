package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.PlaceDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import java.util.List;
import org.openapitools.model.PositionPlace;
import org.openapitools.model.Train;
import org.openapitools.model.TypeTrain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Règles métier du parc de trains. */
@Service
@Transactional
public class TrainService {
    private static final int VITESSE_PAR_DEFAUT_KMH = 160;
    private static final int PLACES_PAR_RANGEE = 4;

    private final TrainRepository repository;
    private final TrajetRepository trajets;
    private final ReservationRepository reservations;

    @Autowired
    public TrainService(TrainRepository repository, TrajetRepository trajets, ReservationRepository reservations) {
        this.repository = repository;
        this.trajets = trajets;
        this.reservations = reservations;
    }

    /** Crée un TER sans wagon, à la vitesse par défaut. */
    public Train creer(String matricule) {
        return creer(matricule, TypeTrain.TER, VITESSE_PAR_DEFAUT_KMH);
    }

    /** Crée un train sans wagon. */
    public Train creer(String matricule, TypeTrain type, int vitesseMaxKmh) {
        verifier(matricule != null && !matricule.isBlank(), "Le matricule est obligatoire");
        verifier(repository.findByMatricule(matricule) == null, "Ce matricule est déjà pris : " + matricule);
        verifierVitesse(vitesseMaxKmh);
        TrainDAO train = new TrainDAO();
        train.setMatricule(matricule);
        train.setType(type);
        train.setVitesseMaxKmh(vitesseMaxKmh);
        repository.save(train);
        return ApiMapper.versTrain(train);
    }

    /** Cherche un train dans la base de données. */
    @Transactional(readOnly = true)
    public Train rechercher(String matricule) {
        return ApiMapper.versTrain(trouver(matricule));
    }

    @Transactional(readOnly = true)
    public List<Train> lister() {
        return repository.findAllByOrderByMatricule().stream().map(ApiMapper::versTrain).toList();
    }

    /** Change le type et la vitesse. La vitesse est figée dès qu'un trajet l'utilise pour ses horaires. */
    public Train modifier(String matricule, TypeTrain type, int vitesseMaxKmh) {
        TrainDAO train = trouver(matricule);
        verifierVitesse(vitesseMaxKmh);
        verifier(train.getVitesseMaxKmh() == vitesseMaxKmh || !trajets.existsByTrain(train),
                "Des trajets utilisent ce train : sa vitesse ne peut plus changer");
        train.setType(type);
        train.setVitesseMaxKmh(vitesseMaxKmh);
        return ApiMapper.versTrain(train);
    }

    public void supprimer(String matricule) {
        TrainDAO train = trouver(matricule);
        verifier(!trajets.existsByTrain(train), "Le train est utilisé par un trajet : " + matricule);
        repository.delete(train);
    }

    /** Ajoute un wagon dont chaque rangée compte deux places côté fenêtre et deux côté couloir. */
    public void ajouterWagon(String matricule, int nombrePlaces) {
        TrainDAO train = trouver(matricule);
        verifier(nombrePlaces >= 1 && nombrePlaces <= 200, "Un wagon a entre 1 et 200 places");
        WagonDAO wagon = new WagonDAO();
        wagon.setTrain(train);
        wagon.setNumero(train.getWagons().stream().mapToInt(WagonDAO::getNumero).max().orElse(0) + 1);
        for (int numero = 1; numero <= nombrePlaces; numero++) {
            PlaceDAO place = new PlaceDAO();
            place.setWagon(wagon);
            place.setNumero(numero);
            place.setPosition(numero % PLACES_PAR_RANGEE <= 1 ? PositionPlace.FENETRE : PositionPlace.COULOIR);
            wagon.getPlaces().add(place);
        }
        train.getWagons().add(wagon);
    }

    public void supprimerWagon(String matricule, int numero) {
        TrainDAO train = trouver(matricule);
        WagonDAO wagon = train.getWagons().stream().filter(w -> w.getNumero() == numero).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Wagon inconnu : " + numero));
        verifier(!reservations.existsByPlaceWagon(wagon), "Des places de ce wagon sont réservées");
        train.getWagons().remove(wagon);
    }

    private TrainDAO trouver(String matricule) {
        TrainDAO train = repository.findByMatricule(matricule);
        if (train == null) {
            throw new RessourceIntrouvableException("Aucun train avec le matricule " + matricule);
        }
        return train;
    }

    private static void verifierVitesse(int vitesseMaxKmh) {
        verifier(vitesseMaxKmh > 0, "La vitesse maximale doit être positive");
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new RegleMetierException(message);
        }
    }
}
