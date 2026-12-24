package fr.cours.info.tp.ferroviaire.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.cours.info.tp.ferroviaire.services.TrajetService;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** API REST et pages web, sur les données de démonstration. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApplicationWebTest {
    private static final String DEMAIN = LocalDate.now().plusDays(1).toString();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private TrajetService trajets;

    @Test
    void consulter_train() throws Exception {
        mvc.perform(get("/train/consulter").param("matricule", "TER-1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.matricule").value("TER-1"))
                .andExpect(jsonPath("$.wagons.length()").value(3));
        mvc.perform(get("/train/consulter").param("matricule", "X")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void lister_gares() throws Exception {
        mvc.perform(get("/gares")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void rechercher_puis_reserver_puis_annuler() throws Exception {
        String reponse = mvc.perform(get("/trajets").param("depart", "Rennes").param("arrivee", "Le Mans")
                        .param("date", DEMAIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].placesDisponibles").value(70))
                .andExpect(jsonPath("$[0].dureeMinutes").value(65))
                .andReturn().getResponse().getContentAsString();
        int trajet = JsonPath.read(reponse, "$[0].id");
        mvc.perform(get("/trajets/" + trajet)).andExpect(status().isOk());

        String reservation = reserver(trajet, "Camille", 201);
        String id = JsonPath.read(reservation, "$.id");
        mvc.perform(get("/reservations/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUsager").value("Camille"));
        mvc.perform(delete("/reservations/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/reservations/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void train_complet_donne_un_conflit() throws Exception {
        Long trajet = trajets.rechercher("Rennes", "Le Mans", LocalDate.now().plusDays(1)).getFirst().getId();
        for (int place = 0; place < 70; place++) {
            reserver(trajet, "Camille", 201);
        }
        String erreur = reserver(trajet, "Camille", 409);
        org.junit.jupiter.api.Assertions.assertEquals("PLUS_DE_PLACE", JsonPath.read(erreur, "$.code"));
    }

    @ParameterizedTest
    @CsvSource({
        "/train/consulter, 400", "/trajets?depart=Rennes&arrivee=Laval&date=demain, 400",
        "/trajets?depart=Rennes&arrivee=Laval, 400", "/trajets?depart=Rennes&arrivee=Rennes&date=2030-01-01, 400",
        "/trajets?depart=Rennes&arrivee=Paris&date=2030-01-01, 404", "/trajets/99999, 404",
        "/reservations/pas-un-uuid, 400", "/reservations/00000000-0000-0000-0000-000000000000, 404"})
    void erreurs_rest(String url, int statut) throws Exception {
        mvc.perform(get(url)).andExpect(status().is(statut)).andExpect(jsonPath("$.code").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void reservation_invalide() throws Exception {
        reserver(1, "", 400);
        mvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        reserver(99999, "Camille", 404);
    }

    @ParameterizedTest
    @CsvSource({"/ihm/reseau, LAV-REN", "/ihm/trains, TER-1", "/ihm/train?matricule=TER-1, Train TER-1 !",
        "/ihm/trajets, LAV-REN/2", "/ihm/trajets/saisie, Nouveau trajet", "/css/style.css, font-family"})
    void pages_affichees(String url, String attendu) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string(containsString(attendu)));
    }

    @Test
    void accueil() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/ihm/reseau"));
    }

    @Test
    void formulaires_du_reseau_et_des_trains() throws Exception {
        mvc.perform(post("/ihm/reseau/gares").param("nom", "Nantes").param("nombreQuais", "9"))
                .andExpect(redirectedUrl("/ihm/reseau")).andExpect(flash().attributeCount(0));
        mvc.perform(post("/ihm/reseau/gares").param("nom", "Nantes").param("nombreQuais", "9"))
                .andExpect(redirectedUrl("/ihm/reseau")).andExpect(flash().attributeExists("erreur"));
        mvc.perform(post("/ihm/trains").param("matricule", "TGV 1").param("type", "TGV")
                .param("vitesseMaxKmh", "320")).andExpect(redirectedUrl("/ihm/train?matricule=TGV+1"));
        mvc.perform(post("/ihm/trains").param("matricule", "T").param("type", "TGV").param("vitesseMaxKmh", "vite"))
                .andExpect(redirectedUrl("/ihm/trains")).andExpect(flash().attributeExists("erreur"));
        mvc.perform(get("/ihm/train").param("matricule", "X")).andExpect(redirectedUrl("/ihm/trains"));
    }

    @Test
    void formulaire_de_trajet() throws Exception {
        String depart = DEMAIN + "T12:00";
        mvc.perform(post("/ihm/trajets").param("dateDepart", depart).param("matricule", "TER-1")
                        .param("etapes[0].gare", "Le Mans").param("etapes[0].quai", "1")
                        .param("etapes[1].gare", "Laval").param("etapes[1].quai", "1")
                        .param("etapes[2].gare", "").param("etapes[2].quai", "1"))
                .andExpect(redirectedUrl("/ihm/trajets"));
        // En cas d'erreur, la saisie est réaffichée.
        mvc.perform(post("/ihm/trajets").param("dateDepart", depart).param("matricule", "TER-1")
                        .param("etapes[0].gare", "Le Mans").param("etapes[0].quai", "1")
                        .param("etapes[1].gare", "Laval").param("etapes[1].quai", "7"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("pas de quai 7")))
                .andExpect(content().string(containsString("value=\"" + depart)));
        Long id = trajets.lister().getFirst().trajet().getId();
        mvc.perform(get("/ihm/trajets/saisie").param("id", id.toString())).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"" + DEMAIN + "T08:00")));
        mvc.perform(post("/ihm/trajets/supprimer").param("id", id.toString()))
                .andExpect(redirectedUrl("/ihm/trajets"));
    }

    private String reserver(long trajet, String nom, int statut) throws Exception {
        String demande = """
                {"trajetId": %d, "gareDepart": "Rennes", "gareArrivee": "Le Mans",
                 "nomUsager": "%s", "positionSouhaitee": "FENETRE"}""".formatted(trajet, nom);
        return mvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content(demande))
                .andExpect(status().is(statut)).andReturn().getResponse().getContentAsString();
    }
}
