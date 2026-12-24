package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import org.openapitools.model.PositionPlace;

/** Table des places assises. */
@Entity(name = "place")
public class PlaceDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(optional = false)
    private WagonDAO wagon;
    private int numero;
    @Enumerated(EnumType.STRING)
    private PositionPlace position;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WagonDAO getWagon() {
        return wagon;
    }

    public void setWagon(WagonDAO wagon) {
        this.wagon = wagon;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public PositionPlace getPosition() {
        return position;
    }

    public void setPosition(PositionPlace position) {
        this.position = position;
    }
}
