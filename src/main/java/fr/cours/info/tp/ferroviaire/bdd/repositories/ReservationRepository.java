package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Accès à la table des réservations. */
@Repository
public interface ReservationRepository extends CrudRepository<ReservationDAO, UUID> {
    boolean existsByTrajet(TrajetDAO trajet);

    long countByTrajet(TrajetDAO trajet);

    boolean existsByPlaceWagon(WagonDAO wagon);

    /** Places déjà prises sur au moins une section entre la montée et la descente. */
    @Query("""
            select r.place.id from reservation r
            where r.trajet = :trajet and r.montee.ordre < :descente and r.descente.ordre > :montee""")
    Set<Long> placesOccupees(@Param("trajet") TrajetDAO trajet, @Param("montee") int montee,
            @Param("descente") int descente);
}
