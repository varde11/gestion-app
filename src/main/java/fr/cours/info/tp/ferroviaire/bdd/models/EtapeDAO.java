package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Table des étapes : passage d'un trajet dans une gare. */
@Entity(name = "etape")
public class EtapeDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(optional = false)
    private TrajetDAO trajet;
    private int ordre;
    @ManyToOne(optional = false)
    private GareDAO gare;
    private int quai;
    private int arretMinutes;
    private String cheminsImposes;
    private LocalDateTime heureArrivee;
    private LocalDateTime heureDepart;
    @ManyToMany
    @OrderColumn
    private List<VoieDAO> voies = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrajetDAO getTrajet() {
        return trajet;
    }

    public void setTrajet(TrajetDAO trajet) {
        this.trajet = trajet;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }

    public GareDAO getGare() {
        return gare;
    }

    public void setGare(GareDAO gare) {
        this.gare = gare;
    }

    public int getQuai() {
        return quai;
    }

    public void setQuai(int quai) {
        this.quai = quai;
    }

    public int getArretMinutes() {
        return arretMinutes;
    }

    public void setArretMinutes(int arretMinutes) {
        this.arretMinutes = arretMinutes;
    }

    public String getCheminsImposes() {
        return cheminsImposes;
    }

    public void setCheminsImposes(String cheminsImposes) {
        this.cheminsImposes = cheminsImposes;
    }

    public LocalDateTime getHeureArrivee() {
        return heureArrivee;
    }

    public void setHeureArrivee(LocalDateTime heureArrivee) {
        this.heureArrivee = heureArrivee;
    }

    public LocalDateTime getHeureDepart() {
        return heureDepart;
    }

    public void setHeureDepart(LocalDateTime heureDepart) {
        this.heureDepart = heureDepart;
    }

    public List<VoieDAO> getVoies() {
        return voies;
    }
}
