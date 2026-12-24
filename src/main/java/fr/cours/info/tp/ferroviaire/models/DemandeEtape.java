package fr.cours.info.tp.ferroviaire.models;

/** Étape saisie par le gérant des trajets. */
public class DemandeEtape {
    private String gare;
    private int quai = 1;
    private int arretMinutes;
    private String cheminsImposes;

    public DemandeEtape() {
    }

    public DemandeEtape(String gare, int quai, int arretMinutes) {
        this.gare = gare;
        this.quai = quai;
        this.arretMinutes = arretMinutes;
    }

    public String getGare() {
        return gare;
    }

    public void setGare(String gare) {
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

    /** Codes des chemins de fer à emprunter pour arriver, séparés par des virgules ; vide pour le plus court. */
    public String getCheminsImposes() {
        return cheminsImposes;
    }

    public void setCheminsImposes(String cheminsImposes) {
        this.cheminsImposes = cheminsImposes;
    }
}
