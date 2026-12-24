package fr.cours.info.tp.ferroviaire.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

/** Trajet saisi par le gérant des trajets. */
public class DemandeTrajet {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateDepart;
    private String matricule;
    private List<DemandeEtape> etapes = new ArrayList<>();

    public DemandeTrajet() {
    }

    public DemandeTrajet(LocalDateTime dateDepart, String matricule, DemandeEtape... etapes) {
        this.dateDepart = dateDepart;
        this.matricule = matricule;
        this.etapes = new ArrayList<>(List.of(etapes));
    }

    public LocalDateTime getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDateTime dateDepart) {
        this.dateDepart = dateDepart;
    }

    /** Matricule du train ; vide si aucun train n'est encore associé. */
    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public List<DemandeEtape> getEtapes() {
        return etapes;
    }

    public void setEtapes(List<DemandeEtape> etapes) {
        this.etapes = etapes;
    }
}
