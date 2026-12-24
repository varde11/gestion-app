package fr.cours.info.tp.ferroviaire.services;

import java.util.ArrayList;
import org.openapitools.model.Train;
import org.springframework.stereotype.Service;

/** Règles métier du parc de trains. */
@Service
public class TrainService {
    /** Crée un train sans wagon. */
    public Train creer(String matricule) {
        return new Train(matricule, new ArrayList<>());
    }
}
