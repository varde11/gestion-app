package fr.cours.info.tp.ferroviaire.config;

import fr.cours.info.tp.ferroviaire.models.DemandeEtape;
import fr.cours.info.tp.ferroviaire.models.DemandeTrajet;
import fr.cours.info.tp.ferroviaire.services.ReseauService;
import fr.cours.info.tp.ferroviaire.services.TrainService;
import fr.cours.info.tp.ferroviaire.services.TrajetService;
import java.time.LocalDate;
import org.openapitools.model.TypeTrain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Joue les scénarios 1 à 3 du sujet au démarrage, pour disposer de données à explorer. */
@Component
@ConditionalOnProperty(name = "ferroviaire.demo", havingValue = "true")
public class DonneesDemonstration implements ApplicationRunner {
    private static final int NOMBRE_JOURS = 7;

    private final ReseauService reseau;
    private final TrainService trains;
    private final TrajetService trajets;

    @Autowired
    public DonneesDemonstration(ReseauService reseau, TrainService trains, TrajetService trajets) {
        this.reseau = reseau;
        this.trains = trains;
        this.trajets = trajets;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Gares A et C, de part et d'autre de la gare du scénario 1 (Le Mans vient de data.sql).
        reseau.creerGare("Rennes", 6);

        // Scénario 1 : la gare B, avec un quai, reliée à deux chemins de fer d'une et deux voies.
        reseau.creerGare("Laval", 1);
        reseau.creerChemin("LM-LAV", 90);
        reseau.ajouterVoie("LM-LAV", 1, 160);
        reseau.associerGare("LM-LAV", "Laval");
        reseau.associerGare("LM-LAV", "Le Mans");
        reseau.creerChemin("LAV-REN", 73);
        reseau.ajouterVoie("LAV-REN", 1, 160);
        reseau.ajouterVoie("LAV-REN", 2, 220);
        reseau.associerGare("LAV-REN", "Laval");
        reseau.associerGare("LAV-REN", "Rennes");

        // Scénario 2 : un TER avec deux wagons de 20 places et un de 30.
        trains.creer("TER-1", TypeTrain.TER, 160);
        trains.ajouterWagon("TER-1", 20);
        trains.ajouterWagon("TER-1", 20);
        trains.ajouterWagon("TER-1", 30);

        // Scénario 3 : un trajet de A à C par B, et son retour, chaque jour à partir de demain.
        for (int jour = 1; jour <= NOMBRE_JOURS; jour++) {
            LocalDate date = LocalDate.now().plusDays(jour);
            trajets.creer(new DemandeTrajet(date.atTime(8, 0), "TER-1", new DemandeEtape("Le Mans", 1, 0),
                    new DemandeEtape("Laval", 1, 3), new DemandeEtape("Rennes", 2, 0)));
            trajets.creer(new DemandeTrajet(date.atTime(18, 0), "TER-1", new DemandeEtape("Rennes", 2, 0),
                    new DemandeEtape("Laval", 1, 3), new DemandeEtape("Le Mans", 1, 0)));
        }
    }
}
