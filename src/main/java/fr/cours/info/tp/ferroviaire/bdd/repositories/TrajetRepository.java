package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.EtapeDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Accès à la table des trajets et de leurs étapes. */
@Repository
public interface TrajetRepository extends CrudRepository<TrajetDAO, Long> {
    List<TrajetDAO> findAllByOrderByDateDepart();

    List<TrajetDAO> findByTrain(TrainDAO train);

    boolean existsByTrain(TrainDAO train);

    /** Charge un trajet en bloquant les modifications simultanées, pour ne jamais vendre deux fois une place. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from trajet t where t.id = :id")
    Optional<TrajetDAO> findAvecVerrou(@Param("id") Long id);

    /** Trajets avec un train qui passent par la gare de départ, puis par la gare d'arrivée. */
    @Query("""
            select t from trajet t join t.etapes d join t.etapes a
            where d.gare.nom = :depart and a.gare.nom = :arrivee and d.ordre < a.ordre
            and d.heureDepart >= :debut and d.heureDepart < :fin and t.train is not null
            order by d.heureDepart""")
    List<TrajetDAO> rechercher(@Param("depart") String depart, @Param("arrivee") String arrivee,
            @Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("select e from etape e join e.voies v where v = :voie")
    List<EtapeDAO> etapesParVoie(@Param("voie") VoieDAO voie);

    @Query("select count(e) > 0 from etape e where e.gare = :gare")
    boolean utilise(@Param("gare") GareDAO gare);

    @Query("select coalesce(max(e.quai), 0) from etape e where e.gare = :gare")
    int plusGrandQuaiUtilise(@Param("gare") GareDAO gare);
}
