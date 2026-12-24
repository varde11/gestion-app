package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;
import org.openapitools.model.TypeTrain;

/** Table des trains. */
@Entity(name = "train")
public class TrainDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(unique = true, nullable = false)
    private String matricule;
    @Enumerated(EnumType.STRING)
    private TypeTrain type;
    private int vitesseMaxKmh;
    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero")
    private List<WagonDAO> wagons = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public TypeTrain getType() {
        return type;
    }

    public void setType(TypeTrain type) {
        this.type = type;
    }

    public int getVitesseMaxKmh() {
        return vitesseMaxKmh;
    }

    public void setVitesseMaxKmh(int vitesseMaxKmh) {
        this.vitesseMaxKmh = vitesseMaxKmh;
    }

    public List<WagonDAO> getWagons() {
        return wagons;
    }
}
