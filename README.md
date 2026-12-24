# gestion-app

Application des gestionnaires du réseau ferroviaire : cartographie, trains, trajets et réservations.

```bash
mvn spring-boot:run
```

- Pages web : <http://localhost:8080>
- API REST : [contrat OpenAPI](src/main/resources/openapi/openapi-spec-ferroviaire.json)
- Base H2 en mémoire : <http://localhost:8080/h2> (URL `jdbc:h2:mem:ferroviairedb`, utilisateur `sa`, sans mot de passe)

Prérequis : Java 21, Maven et [cartographie-lib](https://github.com/varde11/cartographie-lib) installée avec `mvn install`.

Présentation complète du projet : [tp-ferroviaire](https://github.com/varde11/tp-ferroviaire).
