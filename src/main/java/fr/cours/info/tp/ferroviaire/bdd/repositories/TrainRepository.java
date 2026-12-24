package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des trains. */
@Repository
public interface TrainRepository extends CrudRepository<TrainDAO, Long> {
    /** Cherche un train par son matricule ; renvoie null s'il n'existe pas. */
    TrainDAO findByMatricule(String matricule);

    List<TrainDAO> findAllByOrderByMatricule();
}
