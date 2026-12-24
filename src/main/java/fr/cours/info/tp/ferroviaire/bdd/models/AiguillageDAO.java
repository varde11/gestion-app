package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Table des aiguillages. */
@Entity(name = "aiguillage")
public class AiguillageDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(optional = false)
    private VoieDAO origine;
    @ManyToOne(optional = false)
    private VoieDAO destination;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public VoieDAO getOrigine() {
        return origine;
    }

    public void setOrigine(VoieDAO origine) {
        this.origine = origine;
    }

    public VoieDAO getDestination() {
        return destination;
    }

    public void setDestination(VoieDAO destination) {
        this.destination = destination;
    }
}
