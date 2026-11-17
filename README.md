# TP Technologie Web - Plateforme de dons

Application autonome permettant à des personnes de donner des objets sous forme d'annonces.

## Membres du groupe

- Maximilien Goujon
- Kilian Giraud

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Stack technique](#stack-technique)
- [Prérequis](#prérequis)
- [Démarrage rapide](#démarrage-rapide)
- [Configuration](#configuration)
- [Architecture](#architecture)
- [Schéma](#schéma)
- [Tests](#tests)
- [Équipe](#équipe)
- [Livrables](#livrables)

## Fonctionnalités

**Annonces** : proposer des objets de différentes natures à donner, sous forme d'annonces comportant : titre, description, état de l'objet, date de publication, zone géographique, remise en main propre ou envoi, et liste de mots-clés.

**Recherche et filtres** : rechercher parmi les annonces et les filtrer selon différents critères (zone, mots-clés, état, mode de remise…) avec pagination.

**Recherches sauvegardées et notifications** : une personne enregistrée peut sauvegarder une recherche et être notifiée à l'apparition de nouvelles annonces correspondantes (cet aspect peut être désactivé).

**Favoris** : mettre une annonce en favoris.

**Lots** : regrouper des objets d'une même personne pour une transaction groupée.

**Messagerie interne** : échanger avec les autres personnes pour mettre au point le don.

**Interface web** : application web simple (HTML rendu côté serveur avec Thymeleaf).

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
- PostgreSQL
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

L'application accessible sur <http://localhost:8080>.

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

TODO : dans `src/main/resources/application.properties`, complétée par des profils Spring :

- `dev`, H2 et console H2, Développement local
- `prod`,PostgreSQL, Déploiement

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

| Ressource               | URL                                              | Méthodes                       | Représentations                     |
| ----------------------- | ------------------------------------------------ | ------------------------------ | ----------------------------------- |
| Annonces                | `/annonces`                                      | `GET`, `POST`                  | `text/html`, `application/hal+json` |
| Annonce                 | `/annonces/{id}`                                 | `GET`, `PUT`, `DELETE`         | `text/html`, `application/hal+json` |
| Recherche d'annonces    | `/annonces?motsCles=…&zone=…&etat=…`             | `GET`                          | `text/html`, `application/hal+json` |
| Lots                    | `/lots`, `/lots/{id}`                            | `GET`, `POST`, `PUT`, `DELETE` | `text/html`, `application/hal+json` |
| Favoris                 | `/favoris`                                       | `GET`, `POST`, `DELETE`        | `text/html`, `application/hal+json` |
| Recherches sauvegardées | `/recherches-sauvegardees`                       | `GET`, `POST`, `DELETE`        | `text/html`, `application/hal+json` |
| Conversations           | `/conversations`, `/conversations/{id}/messages` | `GET`, `POST`                  | `text/html`, `application/hal+json` |
| Compte                  | `/compte` (inscription, connexion)               | `GET`, `POST`                  | `text/html`                         |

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
