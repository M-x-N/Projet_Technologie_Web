# TP Technologie Web - Plateforme de dons

Application autonome permettant à des personnes de donner des objets sous forme d'annonces.

## Membres du groupe

- Maximilien Goujon
- Kilian Giraud

## Sommaire

- [TP Technologie Web - Plateforme de dons](#tp-technologie-web---plateforme-de-dons)
  - [Membres du groupe](#membres-du-groupe)
  - [Sommaire](#sommaire)
  - [Fonctionnalités](#fonctionnalités)
  - [Stack technique](#stack-technique)
  - [Prérequis](#prérequis)
  - [Démarrage rapide](#démarrage-rapide)
  - [Configuration](#configuration)
  - [Architecture](#architecture)
  - [Schéma](#schéma)
  - [Tests](#tests)
  - [Livrables](#livrables)

## Fonctionnalités

**Annonces** : proposer des objets de différentes natures à donner, sous forme d'annonces comportant : titre, description, état de l'objet, date de publication, zone géographique, remise en main propre ou envoi, et liste de mots-clés.

**Recherche et filtres** : rechercher parmi les annonces et les filtrer selon différents critères (zone, mots-clés, état, mode de remise…) avec pagination.

**Recherches sauvegardées et notifications** : une personne enregistrée peut sauvegarder une recherche et être notifiée à l'apparition de nouvelles annonces correspondantes (cet aspect peut être désactivé).

**Favoris** : mettre une annonce en favoris.

**Lots** : regrouper des objets d'une même personne pour une transaction groupée.

**Messagerie interne** : échanger avec les autres personnes pour mettre au point le don.

**Interface web** : application web simple (HTML rendu côté serveur avec Thymeleaf).

**Production** : PostgreSQL, migrations Flyway, sessions en base, reverse proxy, ETag / `Cache-Control`, pagination.

**Multi-clients** : mêmes ressources accessibles en HTML et en JSON/HAL (négociation de contenu, hypermédia) pour faciliter l'intégration de clients spécifiques.

## Stack technique

Technologies

- Java 21
- Spring Boot 4.1.1
- Spring Web MVC + Thymeleaf
- Spring Data JPA
- Spring Security (+ extras Thymeleaf)
- Spring Session JDBC
- Spring HATEOAS
- Hypermédia pour les clients spécifiques
- Spring Mail
- Bean Validation
- H2
- PostgreSQL + Flyway (migrations)
- Lombok
- Spring Boot Actuator
- Maven (wrapper `mvnw`)

## Prérequis

- **JDK 21 ou plus**

## Démarrage rapide

Lancer l'application :

```bash
./mvnw spring-boot:run
```

Application accessible sur <http://localhost:8080>.

Avec le profil prod (variables `DB_URL`, `DB_USER`, `DB_PASSWORD` définies) :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Si [just](https://just.systems) installé,

- le `justfile` ajoute les commandes raccourcis :
  - `just dev`
  - `just prod`
  - `just test`
  - `just build`.

Compiler et exécuter le jar :

```bash
./mvnw clean package
java -jar target/tp-0.0.1-SNAPSHOT.jar
```

Lancer les tests :

```bash
./mvnw test
```

## Configuration

Configuration commune dans `src/main/resources/application.properties`, complétée par des profils Spring :

| Profil         | Fichier                       | Usage                                                                                                                 |
| -------------- | ----------------------------- | --------------------------------------------------------------------------------------------------------------------- |
| `dev` (défaut) | `application-dev.properties`  | Développement local : base H2 en mémoire, console H2 (`/h2-console`), schéma recréé à chaque démarrage                |
| `prod`         | `application-prod.properties` | Déploiement : PostgreSQL, schéma créé par Flyway puis validé par Hibernate, sessions en base, derrière un reverse proxy |

Le profil prod se règle par variables d'environnement :

| Variable                                               | Rôle                                                        | Obligatoire |
| ------------------------------------------------------ | ----------------------------------------------------------- | ----------- |
| `DB_URL`                                               | URL JDBC, par exemple `jdbc:postgresql://localhost:5432/tp` | oui         |
| `DB_USER`                                              | Utilisateur de la base                                      | oui         |
| `DB_PASSWORD`                                          | Mot de passe de la base                                     | oui         |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USER`, `MAIL_PASSWORD` | Serveur SMTP pour les notifications                         | non         |

Migrations : `src/main/resources/db/migration/V*__*.sql`, appliquées au démarrage en prod. Une entité modifiée exige une nouvelle migration (`MigrationsFlywayTest` vérifie le schéma).

Reverse proxy : en prod, `server.forward-headers-strategy=framework` fait lire à l'application les en-têtes `X-Forwarded-*` ; le HTTPS est géré en amont.

## Architecture

Principe : **appli autonome** (serveur web embarqué, base embarquée en développement) mais découplée pour la production (base PostgreSQL, sessions partagées, répartition de charge).

Organisation :

| Couche                | Rôle                                                                                                    |
| --------------------- | ------------------------------------------------------------------------------------------------------- |
| Domaine (entités JPA) | Utilisateur, Annonce, Mots-clés, Lot, Favori, Recherche sauvegardée, Conversation/Message, Notification |
| `repository`          | Accès aux données (Spring Data JPA)                                                                     |
| `service`             | Logique métier (recherche, notifications, transactions…)                                                |
| `web`                 | Contrôleurs MVC et vues Thymeleaf (HTML rendu côté serveur)                                             |
| `api`                 | Représentations JSON/HAL et négociation de contenu                                                      |

## Schéma

| Ressource               | URL                                   | Méthodes                                  | Représentations                     |
| ----------------------- | ------------------------------------- | ----------------------------------------- | ----------------------------------- |
| Annonces (recherche)    | `/annonces?motCle=…&ville=…&etat=…`   | `GET`, `POST` (formulaire)                | `text/html`, `application/hal+json` |
| Annonce                 | `/annonces/{id}`                      | `GET`, `POST` (formulaire)                | `text/html`, `application/hal+json` |
| Recherches sauvegardées | `/recherches`, `/recherches/{id}`     | `GET`, `POST`, `PATCH`, `DELETE`          | `text/html`, `application/hal+json` |
| Notifications           | `/notifications`, `/notifications/{id}` | `GET`, `PATCH`                          | `text/html`, `application/hal+json` |
| Lots                    | `/lots`, `/lots/{id}`                 | `GET`, `POST`, `PUT`                      | `text/html`, `application/hal+json` |
| Favoris                 | `/favoris`, `/favoris/{annonceId}`    | `GET`, `PUT`, `DELETE`                    | `text/html`, `application/hal+json` |
| Conversations           | `/conversations`, `/conversations/{id}` | `GET`, `POST`, `PUT`                    | `text/html`, `application/hal+json` |

Le détail de chaque ressource (URL exactes, méthodes, corps JSON, liens HAL, accès) est dans [schema.md](schema.md).

Les clients choisissent la représentation via l'en-tête `Accept` (négociation de contenu) ; les ressources exposent leurs liens (hypermédia) pour guider les clients.

## Tests

```bash
./mvnw test                          # tous les tests
./mvnw test -Dtest=ApplicationTests  # une classe de tests
```

## Livrables

- Code source (application, tests unitaires et fonctionnels) et historique de version (`.git`)
- Script de compilation/exécution : wrapper Maven (`./mvnw`), voir [Démarrage rapide](#démarrage-rapide)
- Rapport PDF : architecture, modèle de données, démarche suivie, représentations/URL/méthodes par ressource, noms des membres
- Archive ZIP unique à déposer sur l'ENT
