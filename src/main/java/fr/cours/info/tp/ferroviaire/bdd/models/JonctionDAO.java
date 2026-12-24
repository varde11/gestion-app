package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;

/** Table des jonctions : raccord entre deux chemins de fer, sans gare. */
@Entity(name = "jonction")
public class JonctionDAO extends ExtremiteDAO {
}
