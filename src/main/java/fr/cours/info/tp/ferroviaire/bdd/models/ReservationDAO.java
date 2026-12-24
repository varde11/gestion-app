package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.util.UUID;

/** Table des réservations. */
@Entity(name = "reservation")
public class ReservationDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String nomUsager;
    @ManyToOne(optional = false)
    private TrajetDAO trajet;
    @ManyToOne(optional = false)
    private PlaceDAO place;
    @ManyToOne(optional = false)
    private EtapeDAO montee;
    @ManyToOne(optional = false)
    private EtapeDAO descente;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNomUsager() {
        return nomUsager;
    }

    public void setNomUsager(String nomUsager) {
        this.nomUsager = nomUsager;
    }

    public TrajetDAO getTrajet() {
        return trajet;
    }

    public void setTrajet(TrajetDAO trajet) {
        this.trajet = trajet;
    }

    public PlaceDAO getPlace() {
        return place;
    }

    public void setPlace(PlaceDAO place) {
        this.place = place;
    }

    public EtapeDAO getMontee() {
        return montee;
    }

    public void setMontee(EtapeDAO montee) {
        this.montee = montee;
    }

    public EtapeDAO getDescente() {
        return descente;
    }

    public void setDescente(EtapeDAO descente) {
        this.descente = descente;
    }
}
