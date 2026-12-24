package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/** Table des gares. */
@Entity(name = "gare")
public class GareDAO extends ExtremiteDAO {
    @Column(unique = true, nullable = false)
    private String nom;
    private int nombreQuais;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNombreQuais() {
        return nombreQuais;
    }

    public void setNombreQuais(int nombreQuais) {
        this.nombreQuais = nombreQuais;
    }
}
