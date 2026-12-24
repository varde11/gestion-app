package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.CheminDeFerDAO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Accès à la table des chemins de fer. */
@Repository
public interface CheminDeFerRepository extends CrudRepository<CheminDeFerDAO, Long> {
    Optional<CheminDeFerDAO> findByCode(String code);

    List<CheminDeFerDAO> findAllByOrderByCode();
}
