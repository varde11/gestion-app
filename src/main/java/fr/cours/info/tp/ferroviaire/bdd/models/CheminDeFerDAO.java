package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

/** Table des chemins de fer. */
@Entity(name = "chemin_de_fer")
public class CheminDeFerDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(unique = true, nullable = false)
    private String code;
    private double distanceKm;
    @ManyToMany
    private List<ExtremiteDAO> extremites = new ArrayList<>();
    @OneToMany(mappedBy = "cheminDeFer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero")
    private List<VoieDAO> voies = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public List<ExtremiteDAO> getExtremites() {
        return extremites;
    }

    public List<VoieDAO> getVoies() {
        return voies;
    }
}
