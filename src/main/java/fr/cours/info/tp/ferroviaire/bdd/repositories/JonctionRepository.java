package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.JonctionDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des jonctions. */
@Repository
public interface JonctionRepository extends CrudRepository<JonctionDAO, Long> {
}
