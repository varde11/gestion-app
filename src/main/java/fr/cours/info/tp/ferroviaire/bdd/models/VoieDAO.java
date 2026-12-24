package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Table des voies. */
@Entity(name = "voie")
public class VoieDAO {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(optional = false)
    private CheminDeFerDAO cheminDeFer;
    private int numero;
    private int vitesseMaxKmh;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CheminDeFerDAO getCheminDeFer() {
        return cheminDeFer;
    }

    public void setCheminDeFer(CheminDeFerDAO cheminDeFer) {
        this.cheminDeFer = cheminDeFer;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getVitesseMaxKmh() {
        return vitesseMaxKmh;
    }

    public void setVitesseMaxKmh(int vitesseMaxKmh) {
        this.vitesseMaxKmh = vitesseMaxKmh;
    }
}
