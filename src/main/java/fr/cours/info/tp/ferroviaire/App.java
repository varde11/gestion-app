package fr.cours.info.tp.ferroviaire;

import fr.cours.info.tp.ferroviaire.cartographie.models.Gare;
import fr.cours.info.tp.ferroviaire.cartographie.services.CartographieService;
import fr.cours.info.tp.ferroviaire.cartographie.services.CartographieServiceImpl;

/** Scénario 1 : ajout d'une gare avec un quai, associée à deux chemins de fer d'une et deux voies. */
public class App {
    public static void main(String[] args) {
        CartographieService cartographie = new CartographieServiceImpl();

        Gare gare = cartographie.creerGare("Laval", 1);
        cartographie.creerCheminDeFer("LM-LAV", 90);
        cartographie.ajouterVoie("LM-LAV", 1, 160);
        cartographie.associerGare("LM-LAV", gare.getNom());
        cartographie.creerCheminDeFer("LAV-REN", 73);
        cartographie.ajouterVoie("LAV-REN", 1, 160);
        cartographie.ajouterVoie("LAV-REN", 2, 220);
        cartographie.associerGare("LAV-REN", gare.getNom());

        System.out.println("Gare " + gare.getNom() + ", quais : " + gare.getNombreQuais());
        cartographie.listerCheminsDeFer().forEach(chemin -> System.out.println(
                "Chemin " + chemin.getId() + ", voies : " + chemin.getVoies().size()));
    }
}
