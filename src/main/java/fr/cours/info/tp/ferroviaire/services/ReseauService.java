package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.AiguillageDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.CheminDeFerDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ExtremiteDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.JonctionDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.AiguillageRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.CheminDeFerRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.JonctionRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import fr.cours.info.tp.ferroviaire.cartographie.models.Voie;
import fr.cours.info.tp.ferroviaire.cartographie.services.CartographieService;
import fr.cours.info.tp.ferroviaire.cartographie.services.CartographieServiceImpl;
import fr.cours.info.tp.ferroviaire.exceptions.RegleMetierException;
import fr.cours.info.tp.ferroviaire.exceptions.RessourceIntrouvableException;
import fr.cours.info.tp.ferroviaire.models.CheminVue;
import fr.cours.info.tp.ferroviaire.models.VoieVue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;
import org.openapitools.model.Gare;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion du réseau. Chaque opération est d'abord validée par cartographie-lib,
 * qui porte les règles de la cartographie, puis enregistrée en base.
 */
@Service
@Transactional
public class ReseauService {
    private final GareRepository gares;
    private final JonctionRepository jonctions;
    private final CheminDeFerRepository chemins;
    private final AiguillageRepository aiguillages;
    private final TrajetRepository trajets;

    @Autowired
    public ReseauService(GareRepository gares, JonctionRepository jonctions, CheminDeFerRepository chemins,
            AiguillageRepository aiguillages, TrajetRepository trajets) {
        this.gares = gares;
        this.jonctions = jonctions;
        this.chemins = chemins;
        this.aiguillages = aiguillages;
        this.trajets = trajets;
    }

    /** Reconstruit la cartographie à partir de la base de données. */
    @Transactional(readOnly = true)
    public CartographieService chargerCartographie() {
        return charger(new HashMap<>());
    }

    @Transactional(readOnly = true)
    public List<Gare> listerGares() {
        return gares.findAllByOrderByNom().stream().map(ApiMapper::versGare).toList();
    }

    public void creerGare(String nom, int nombreQuais) {
        chargerCartographie().creerGare(nom, nombreQuais);
        GareDAO gare = new GareDAO();
        gare.setNom(nom);
        gare.setNombreQuais(nombreQuais);
        gares.save(gare);
    }

    public void modifierGare(String nom, String nouveauNom, int nombreQuais) {
        chargerCartographie().modifierGare(nom, nouveauNom, nombreQuais);
        GareDAO gare = trouverGare(nom);
        verifier(nombreQuais >= trajets.plusGrandQuaiUtilise(gare), "Un trajet utilise un quai à supprimer");
        gare.setNom(nouveauNom);
        gare.setNombreQuais(nombreQuais);
    }

    public void supprimerGare(String nom) {
        chargerCartographie().supprimerGare(nom);
        GareDAO gare = trouverGare(nom);
        verifier(!trajets.utilise(gare), "La gare est utilisée par un trajet : " + nom);
        gares.delete(gare);
    }

    @Transactional(readOnly = true)
    public List<CheminVue> listerChemins() {
        return chemins.findAllByOrderByCode().stream().map(chemin -> new CheminVue(
                chemin.getCode(),
                chemin.getDistanceKm(),
                chemin.getExtremites().stream().map(ReseauService::libelle).toList(),
                chemin.getVoies().stream()
                        .map(voie -> new VoieVue(voie.getNumero(), voie.getVitesseMaxKmh())).toList())).toList();
    }

    public void creerChemin(String code, double distanceKm) {
        chargerCartographie().creerCheminDeFer(code, distanceKm);
        CheminDeFerDAO chemin = new CheminDeFerDAO();
        chemin.setCode(code);
        chemin.setDistanceKm(distanceKm);
        chemins.save(chemin);
    }

    public void modifierChemin(String code, double distanceKm) {
        chargerCartographie().modifierCheminDeFer(code, distanceKm);
        CheminDeFerDAO chemin = trouverChemin(code);
        chemin.getVoies().forEach(this::verifierVoieInutilisee);
        chemin.setDistanceKm(distanceKm);
    }

    public void supprimerChemin(String code) {
        chargerCartographie().supprimerCheminDeFer(code);
        CheminDeFerDAO chemin = trouverChemin(code);
        chemin.getVoies().forEach(this::verifierVoieInutilisee);
        chemin.getVoies().forEach(voie -> aiguillages.deleteByOrigineOrDestination(voie, voie));
        List<ExtremiteDAO> extremites = List.copyOf(chemin.getExtremites());
        chemins.delete(chemin);
        for (ExtremiteDAO extremite : extremites) {
            if (extremite instanceof JonctionDAO jonction) {
                chemins.findAll().forEach(autre -> autre.getExtremites().remove(jonction));
                jonctions.delete(jonction);
            }
        }
    }

    public void ajouterVoie(String code, int numero, int vitesseMaxKmh) {
        chargerCartographie().ajouterVoie(code, numero, vitesseMaxKmh);
        CheminDeFerDAO chemin = trouverChemin(code);
        VoieDAO voie = new VoieDAO();
        voie.setCheminDeFer(chemin);
        voie.setNumero(numero);
        voie.setVitesseMaxKmh(vitesseMaxKmh);
        chemin.getVoies().add(voie);
    }

    public void supprimerVoie(String code, int numero) {
        chargerCartographie().supprimerVoie(code, numero);
        VoieDAO voie = trouverVoie(code, numero);
        verifierVoieInutilisee(voie);
        aiguillages.deleteByOrigineOrDestination(voie, voie);
        voie.getCheminDeFer().getVoies().remove(voie);
    }

    public void associerGare(String code, String nomGare) {
        chargerCartographie().associerGare(code, nomGare);
        trouverChemin(code).getExtremites().add(trouverGare(nomGare));
    }

    public void associerChemins(String code1, String code2) {
        chargerCartographie().associerChemins(code1, code2);
        JonctionDAO jonction = jonctions.save(new JonctionDAO());
        trouverChemin(code1).getExtremites().add(jonction);
        trouverChemin(code2).getExtremites().add(jonction);
    }

    @Transactional(readOnly = true)
    public List<String> listerAiguillages() {
        return StreamSupport.stream(aiguillages.findAll().spliterator(), false)
                .map(a -> ApiMapper.libelle(a.getOrigine()) + " → " + ApiMapper.libelle(a.getDestination()))
                .sorted().toList();
    }

    public void creerAiguillage(String code1, int numero1, String code2, int numero2) {
        VoieDAO origine = trouverVoie(code1, numero1);
        VoieDAO destination = trouverVoie(code2, numero2);
        Map<Long, Voie> voies = new HashMap<>();
        charger(voies).creerAiguillage(voies.get(origine.getId()), voies.get(destination.getId()));
        AiguillageDAO aiguillage = new AiguillageDAO();
        aiguillage.setOrigine(origine);
        aiguillage.setDestination(destination);
        aiguillages.save(aiguillage);
    }

    private CartographieService charger(Map<Long, Voie> voies) {
        CartographieService cartographie = new CartographieServiceImpl();
        gares.findAllByOrderByNom().forEach(gare -> cartographie.creerGare(gare.getNom(), gare.getNombreQuais()));
        Map<Long, String> premierCheminDesJonctions = new HashMap<>();
        for (CheminDeFerDAO chemin : chemins.findAllByOrderByCode()) {
            String code = chemin.getCode();
            cartographie.creerCheminDeFer(code, chemin.getDistanceKm());
            chemin.getVoies().forEach(voie -> voies.put(voie.getId(),
                    cartographie.ajouterVoie(code, voie.getNumero(), voie.getVitesseMaxKmh())));
            for (ExtremiteDAO extremite : chemin.getExtremites()) {
                if (extremite instanceof GareDAO gare) {
                    cartographie.associerGare(code, gare.getNom());
                } else {
                    String premier = premierCheminDesJonctions.putIfAbsent(extremite.getId(), code);
                    if (premier != null) {
                        cartographie.associerChemins(premier, code);
                    }
                }
            }
        }
        aiguillages.findAll().forEach(aiguillage -> cartographie.creerAiguillage(
                voies.get(aiguillage.getOrigine().getId()), voies.get(aiguillage.getDestination().getId())));
        return cartographie;
    }

    private GareDAO trouverGare(String nom) {
        return gares.findByNom(nom)
                .orElseThrow(() -> new RessourceIntrouvableException("Gare inconnue : " + nom));
    }

    private CheminDeFerDAO trouverChemin(String code) {
        return chemins.findByCode(code)
                .orElseThrow(() -> new RessourceIntrouvableException("Chemin de fer inconnu : " + code));
    }

    private VoieDAO trouverVoie(String code, int numero) {
        return trouverChemin(code).getVoies().stream().filter(voie -> voie.getNumero() == numero).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Voie inconnue : " + code + "/" + numero));
    }

    private void verifierVoieInutilisee(VoieDAO voie) {
        verifier(trajets.etapesParVoie(voie).isEmpty(),
                "La voie est utilisée par un trajet : " + ApiMapper.libelle(voie));
    }

    private static String libelle(ExtremiteDAO extremite) {
        return extremite instanceof GareDAO gare ? gare.getNom() : "Jonction " + extremite.getId();
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new RegleMetierException(message);
        }
    }
}
