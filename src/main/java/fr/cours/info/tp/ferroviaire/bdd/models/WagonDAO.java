package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

/** Table des wagons. */
@Entity(name = "wagon")
public class WagonDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(optional = false)
    private TrainDAO train;
    private int numero;
    @OneToMany(mappedBy = "wagon", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero")
    private List<PlaceDAO> places = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrainDAO getTrain() {
        return train;
    }

    public void setTrain(TrainDAO train) {
        this.train = train;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public List<PlaceDAO> getPlaces() {
        return places;
    }
}
