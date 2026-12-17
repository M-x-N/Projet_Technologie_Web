# Schéma d'URL : comptes et échanges

Complète la section « Schéma » du [README](README.md) (annonces et recherches).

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
