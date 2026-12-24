package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des gares. */
@Repository
public interface GareRepository extends CrudRepository<GareDAO, Long> {
}
