package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des gares. */
@Repository
public interface GareRepository extends CrudRepository<GareDAO, Long> {
    Optional<GareDAO> findByNom(String nom);

    List<GareDAO> findAllByOrderByNom();
}
