# Schéma d'URL

Toutes les ressources ont la même URL en HTML et en JSON : l'en-tête `Accept` choisit la représentation (`text/html` ou `application/hal+json`).
Un formulaire HTML n'envoyant que `GET` et `POST`, les actions sans verbe HTML sont des sous-ressources en `POST` (`/{id}/suppression`, `/{id}/retrait`…), suivies d'une redirection.

## Annonces, recherches et notifications

| Ressource                     | URL                                                                                     | Méthodes                                                                                              | Représentations                              | Accès                                          |
| ----------------------------- | --------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- | -------------------------------------------- | ---------------------------------------------- |
| Annonces (recherche)          | `/annonces?texte=…&motCle=…&ville=…&region=…&etat=…&modeRemise=…&page=n`                | `GET`                                                                                                 | `text/html`, `application/hal+json` (paginé) | public ; tous les critères facultatifs         |
| Annonce                       | `/annonces/{id}`                                                                        | `GET`                                                                                                 | `text/html`, `application/hal+json`          | public                                         |
| Publication                   | `/annonces` (`/annonces/nouvelle` pour le formulaire)                                   | `POST` (formulaire)                                                                                   | `text/html` (redirection vers le détail)     | connecté                                       |
| Modification                  | `/annonces/{id}` (`/annonces/{id}/edition` pour le formulaire)                          | `POST` (formulaire)                                                                                   | `text/html`                                  | auteur seul                                    |
| Suppression                   | `/annonces/{id}/suppression`                                                            | `POST`                                                                                                | `text/html`                                  | auteur seul ; refusée si lot ou conversation   |
| Mes annonces                  | `/annonces/miennes?page=n`                                                              | `GET`                                                                                                 | `text/html`                                  | connecté                                       |
| Recherches sauvegardées       | `/recherches`                                                                           | `GET` ; `POST` (formulaire : `nom` + critères ; JSON `{"nom":"…","criteres":{"motCle":"…"}}` → `201`) | `text/html`, `application/hal+json`          | connecté, les siennes                          |
| Recherche sauvegardée         | `/recherches/{id}`                                                                      | `GET`, `PATCH` (JSON `{"notificationsActives":false}`), `DELETE` (`204`)                              | `application/hal+json`                       | propriétaire seul                              |
| Notifications d'une recherche | `/recherches/{id}/notifications`                                                        | `POST` (bascule)                                                                                      | `text/html` (redirection)                    | propriétaire seul                              |
| Suppression d'une recherche   | `/recherches/{id}/suppression`                                                          | `POST`                                                                                                | `text/html` (redirection)                    | propriétaire seul                              |
| Notifications                 | `/notifications`                                                                        | `GET`                                                                                                 | `text/html`, `application/hal+json`          | connecté, les siennes, plus récentes d'abord   |
| Notification                  | `/notifications/{id}`                                                                   | `GET`, `PATCH` (JSON `{"lue":true}` ; `{"lue":false}` → `400`)                                        | `application/hal+json`                       | destinataire seul                              |
| Marquage comme lue            | `/notifications/{id}/lue`                                                               | `POST`                                                                                                | `text/html` (redirection)                    | destinataire seul                              |

Valeurs des critères : `etat` parmi `NEUF`, `TRES_BON_ETAT`, `BON_ETAT`, `USE`, `POUR_PIECES` ; `modeRemise` parmi `MAIN_PROPRE`, `ENVOI`.

Liens hypermédia (HAL) :

- **Annonce** : `self`, `annonces` ; liste paginée avec `first`, `prev`, `next`, `last` qui conservent les critères.
- **Recherche sauvegardée** : `self`, `recherches`, `annonces` (relance la recherche avec ses critères).
- **Notification** : `self`, `notifications`, `annonce`, `recherche`.

Codes d'erreur : `401` pour un client JSON non connecté (un navigateur est redirigé vers `/login`), `403` sur la ressource d'une autre personne, `404` pour un identifiant inconnu, `400` pour un corps invalide.

## Comptes et échanges

| Ressource                       | URL                                                                  | Méthodes                                                                                                                | Représentations                                           | Accès                                                       |
| ------------------------------- | -------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------- | ----------------------------------------------------------- |
| Inscription                     | `/inscription`                                                       | `GET`, `POST` (formulaire)                                                                                              | `text/html`                                               | public                                                      |
| Connexion                       | `/login`, `/logout`                                                  | `GET`, `POST` (formulaire)                                                                                              | `text/html`                                               | public                                                      |
| Profil                          | `/utilisateurs/{username}`                                           | `GET`                                                                                                                   | `application/hal+json`                                    | connecté ; liens `favoris` et `conversations` pour soi-même |
| Lots                            | `/lots?page=n`                                                       | `GET`                                                                                                                   | `text/html`, `application/hal+json` (paginé)              | public                                                      |
| Lot                             | `/lots/{id}`                                                         | `GET`                                                                                                                   | `text/html`, `application/hal+json`                       | public                                                      |
| Création d'un lot               | `/lots` (`/lots/nouveau` pour le formulaire)                         | `POST`                                                                                                                  | `text/html` (formulaire), `application/hal+json` (JSON)   | connecté                                                    |
| Modification d'un lot           | `/lots/{id}` (`/lots/{id}/edition` pour le formulaire)               | `POST` (HTML), `PUT` (JSON)                                                                                             | idem                                                      | donneur seul                                                |
| Statut d'un lot                 | `/lots/{id}/statut`                                                  | `POST` (HTML, paramètre `statut`), `PUT` (JSON `{"statut":"RESERVEE"}`)                                                 | idem                                                      | donneur seul                                                |
| Favoris                         | `/favoris?page=n`                                                    | `GET`                                                                                                                   | `text/html`, `application/hal+json` (paginé)              | connecté, les siens                                         |
| Favori                          | `/favoris/{annonceId}`                                               | `GET`, `PUT` (ajouter), `DELETE` (retirer) ; en HTML `POST /favoris/{annonceId}` et `POST /favoris/{annonceId}/retrait` | `application/hal+json` ; `text/html` (redirection)        | connecté                                                    |
| Conversations                   | `/conversations?page=n`                                              | `GET`                                                                                                                   | `text/html`, `application/hal+json` (paginé)              | connecté, les siennes                                       |
| Conversation                    | `/conversations/{id}`                                                | `GET` (marque les messages reçus comme lus)                                                                             | `text/html`, `application/hal+json`                       | participants seuls                                          |
| Ouvrir sur une annonce / un lot | `/conversations/annonces/{annonceId}`, `/conversations/lots/{lotId}` | `POST` (`contenu`, JSON `{"contenu":"…"}`)                                                                              | `text/html` (redirection), `application/hal+json` (`201`) | connecté, pas son propre don                                |
| Messages                        | `/conversations/{id}/messages`                                       | `POST`                                                                                                                  | idem                                                      | participants seuls                                          |
| Statut du don                   | `/conversations/{id}/statut`                                         | `POST` (HTML), `PUT` (JSON)                                                                                             | idem                                                      | donneur seul                                                |

Statuts possibles :

- `DISPONIBLE`,
- `RESERVEE`
- `DONNEE`

Liens hypermédia (HAL) :

- **Lot** : `self`, `lots`, `donneur`, et un lien `item` par annonce sur le détail.
- **Favori** : `self`, `favoris`, `annonce`.
- **Conversation** : `self`, `conversations`, `interesse`, `donneur`, et `annonce` ou `lot`.
- **Annonce** (ajoutés pour utilisateur connecté) : `favori` ; `ajouter-a-un-lot` pour son auteur, `contacter` pour les autres.

Réponses conditionnelles :
les `GET` HAL portent un `ETag`

- (`If-None-Match` donne `304`)
- `Cache-Control`
  - `max-age=60, public` pour les lots
  - `no-cache, private` pour les ressources personnelles.
