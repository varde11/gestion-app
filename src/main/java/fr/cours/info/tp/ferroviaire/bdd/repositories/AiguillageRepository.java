package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.AiguillageDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des aiguillages. */
@Repository
public interface AiguillageRepository extends CrudRepository<AiguillageDAO, Long> {
    /** Supprime les aiguillages qui partent d'une voie ou y mènent. */
    void deleteByOrigineOrDestination(VoieDAO origine, VoieDAO destination);
}
