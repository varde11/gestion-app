package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import java.util.ArrayList;
import org.openapitools.model.Train;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Règles métier du parc de trains. */
@Service
public class TrainService {
    private final TrainRepository repository;

    @Autowired
    public TrainService(TrainRepository repository) {
        this.repository = repository;
    }

    /** Crée un train sans wagon. */
    public Train creer(String matricule) {
        TrainDAO train = new TrainDAO();
        train.setMatricule(matricule);
        repository.save(train);
        return new Train(matricule, new ArrayList<>());
    }

    /** Cherche un train dans la base de données. */
    public Train rechercher(String matricule) {
        TrainDAO train = repository.findByMatricule(matricule);
        if (train == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun train avec le matricule " + matricule);
        }
        return new Train(train.getMatricule(), new ArrayList<>());
    }
}
