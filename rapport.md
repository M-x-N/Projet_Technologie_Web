# Rapport

> Brouillon à coller dans le rapport PDF commun : partie « comptes et échanges » (Maximilien Goujon),
> puis partie « annonces, recherche et notifications » (Kilian Giraud).
> Les URL, méthodes et représentations par ressource sont dans `tp/schema.md` (à joindre en annexe).

## 1. Périmètre

Packages `compte` (utilisateurs, sécurité) et `echange` (favoris, lots, messagerie), plus la configuration de production (PostgreSQL, Flyway, sessions, reverse proxy, cache).
Les annonces et les recherches appartiennent à l'autre membre. Les 2 parties communiquent par les services (jamais par les entités) :

- un lot ou une conversation change le statut d'une annonce via `AnnonceService.changerStatut` ;
- la suppression d'une annonce est contrôlée par un événement (`SuppressionAnnonce`) que le package `echange` écoute (refus si l'annonce est dans un lot ou a des conversations, retrait des favoris sinon) ;
- les liens HAL « favori », « contacter », « ajouter à un lot » sont ajoutés aux annonces par un `RepresentationModelProcessor`, sans toucher au code des annonces.

## 2. Modèle de données

| Entité         | Contenu                                                                   | Contraintes                                                                                  |
| -------------- | ------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| `Utilisateur`  | pseudo, e-mail, mot de passe haché, préférence de notification par e-mail | pseudo et e-mail uniques                                                                     |
| `Favori`       | utilisateur, annonce, date d'ajout                                        | unique (utilisateur, annonce)                                                                |
| `Lot`          | titre, description, donneur, date de création, annonces                   | une annonce n'appartient qu'à un seul lot ; toutes les annonces ont le même donneur          |
| `Conversation` | intéressé, annonce **ou** lot, date de création                           | contrainte `CHECK` : exactement l'un des 2 ; unique (intéressé, annonce) et (intéressé, lot) |
| `Message`      | conversation, expéditeur, contenu (2000 car. max), date d'envoi, lu       | —                                                                                            |

Choix de conception :

- Statut d'un lot non stocké : **dérivé** de ses annonces (donné si toutes le sont, réservé dès qu'une l'est, sinon disponible), ce qui évite toute incohérence
- La relation lot -> annonces est portée par `Lot`, la relation conversation -> annonce/lot par `Conversation` (l'entité `Annonce` n'est pas modifiée)
- Verrouillage optimiste (`@Version`) sur toutes les entités, réutilisé pour l'ETag des conversations
- Ouverture de session en vue désactivée : les chargements sont explicites (`@EntityGraph`, jointures), ce qui évite le problème "N+1".

## 3. Comptes et sécurité

- Inscription par formulaire avec validation (pseudo, e-mail valide, mot de passe de 8 à 72 caractères, confirmation), insensible à la casse.
- MDP haché par BCrypt (`DelegatingPasswordEncoder`, le préfixe `{id}` permet de changer d'algo plus tard).
- Connexion par formulaire Spring Security ; lecture publique, toute écriture exige une connexion.
- **Sécurité par méthode** : `@PreAuthorize("authentication.name == #username")` sur les services, en plus le service vérifie la propriété (donneur d'un lot, participant d'une conversation).
- **CSRF** actif pour les formulaires comme pour les écritures JSON.
- Clients de l'API : un client qui demande du JSON sans être connecté reçoit `401` ; un navigateur est redirigé vers `/login`.
- **Sessions en base** (Spring Session JDBC) : aucune donnée de session locale au nœud, ce qui permet la répartition de charge.

## 4. Échanges

- **Favoris** :
  - ajout/retrait idempotents
  - liste paginée de l'utilisateur
  - état "en favori" affiché dans les listes d'annonces par `@ControllerAdvice` (sans modifier les contrôleurs des annonces).
- **Lots** :
  - création et modification par le donneur seul
  - uniquement avec ses propres annonces non déjà dans un lot
  - changement de statut qui se répercute sur toutes les annonces.
- **Messagerie** :
  - conversation ouverte depuis une annonce ou un lot (réutilisée si elle existe, pas sur son propre don)
  - consultation par les 2 participants seuls, ouvrir une conversation marque comme lus les messages de l'autre
  - le donneur peut marquer le don réservé ou conclu depuis la conversation.

## 5. API hypermédia

Même URL pour le HTML et le JSON : le `@Controller` répond à `text/html`, le `@RestController` à `application/hal+json`, l'en-tête `Accept` départage. Les 2 utilisent **les mêmes services** : les règles métier et les autorisations ne sont pas dupliquées.
Liens HAL (`self`, `lots`, `donneur`, `item`, `annonce`, `interesse`…) et pagination HAL (`_links`, `page`). Le détail est dans `schema.md`.

## 6. Passage à l'échelle et production

- **Profil `prod`** : PostgreSQL configuré par variables d'environnement (`DB_URL`, `DB_USER`, `DB_PASSWORD`), reverse proxy (`server.forward-headers-strategy=framework`), sessions en base.
- **Flyway** : en prod, le schéma est créé par des migrations versionnées (`V1` schéma, `V2` index, `V3` recherches sauvegardées) et Hibernate le valide juste (`ddl-auto=validate`). Sans ça la prod ne pouvait pas démarrer sur une base vide.
  - Vérifié sur PostgreSQL 17 : un test (`MigrationsFlywayTest`) applique les migrations et valide le schéma contre les entités, donc une entité modifiée sans migration fait échouer les tests.
- **Réponses conditionnelles** : `ETag` (filtre `ShallowEtagHeaderFilter`) et `If-None-Match` -> `304`. `Cache-Control` : `max-age=60, public` pour les lots (publics), `no-cache, private` pour les ressources personnelles, `Vary: Accept` car l'URL a 2 représentations. Seules les réponses `200` aux `GET` JSON sont concernées (les pages HTML et les erreurs ne sont jamais mises en cache partagé).
- **Pagination** systématique des listes (20 par page), en HTML + HAL.
- **Index** ajoutés pour les requêtes fréquentes (PostgreSQL n'indexe pas les clés étrangères) : conversations par annonce ou lot, messages par conversation et date, favoris par annonce, lots par donneur et par date, liens lot-annonce. Chaque index a été retenu après un `EXPLAIN ANALYZE`.

## 7. Démarche de test

- **TDD** : test d'abord, constaté en échec, puis le minimum de code, puis refacto.
- **Tests unitaires** (JUnit, Mockito) : `InscriptionService`, `UtilisateurDetailsService`, entité `Conversation`, dérivation du statut d'un lot.
- **Tests de services** (Spring Boot Test) : règles métier et autorisations (`LotService`, `FavoriService`, `ConversationService`).
- **Tests fonctionnels** (MockMvc) : contrôleurs web et HAL, sécurité (401, 403, CSRF), pagination, réponses avec des conditions.
- **Tests de persistance** (`@DataJpaTest`) : repositories, contraintes d'unicité.
- **Parcours complet** (`ParcoursDonTest`) : scénario complet de test.
- 295 tests passent : exécutée sur un clone vierge du dépôt. `./mvnw clean test`.
- Commits : une intention, -300 lignes, une branche par membre et merge request.

## 8. Limites assumées

- Pas de rôle administrateur, un seul rôle `ROLE_USER`.
- Pas d'authentification HTTP Basic ni de jetons : les clients JSON utilisent la session (cookie) et le jeton CSRF.
- Pas de suppression de lot ni de conversation.
- Tests sur H2 ; PostgreSQL validé à la main.

---

# Partie annonces, recherche et notifications

## 1. Périmètre

Packages `annonce` (annonces, mots-clés, recherche et filtres) et `recherche` (recherches sauvegardées, notifications, courriels).
Le package `annonce` ne dépend jamais des deux autres : il publie des événements Spring que les autres packages écoutent.

- `SuppressionAnnonce` : écouté par `echange` (l'annonce ne peut pas être supprimée si elle est dans un lot ou dans une conversation) et par `recherche` (les notifications associées sont supprimées) ;
- `PublicationAnnonce` : écouté par `recherche` pour détecter les recherches sauvegardées qui correspondent à la nouvelle annonce ;
- `AnnonceService.changerStatut` et `AnnonceService.correspond` sont les seuls points d'entrée utilisés par les autres packages.

## 2. Modèle de données

| Entité                 | Contenu                                                                                                       | Contraintes                                                                        |
| ---------------------- | ------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------- |
| `Annonce`              | auteur, titre, description, état de l'objet, statut, date de publication, zone, modes de remise, mots-clés    | au moins un mode de remise ; mots-clés en minuscules, sans doublon                 |
| `ZoneGeo` (intégrée)   | ville, région, pays                                                                                           | les trois obligatoires                                                             |
| `RechercheSauvegardee` | propriétaire, nom (100 car. max), critères intégrés, notifications actives, date de création                  | critères tous facultatifs (un critère absent ne filtre pas)                        |
| `Notification`         | destinataire, annonce, recherche, date de création, lue                                                       | destinataire = propriétaire de la recherche ; supprimée avec l'annonce ou la recherche |

Énumérations : état (`NEUF`, `TRES_BON_ETAT`, `BON_ETAT`, `USE`, `POUR_PIECES`), mode de remise (`MAIN_PROPRE`, `ENVOI`), statut (`DISPONIBLE`, `RESERVEE`, `DONNEE`).

Choix de conception :

- Zone et critères en `@Embeddable` : ce sont des valeurs sans identité, stockées dans la table de leur entité.
- Mots-clés et modes de remise en `@ElementCollection` (tables `annonce_mot_cle`, `annonce_mode_remise`) : un mot-clé n'a pas d'existence propre.
- Les critères sauvegardés reprennent exactement ceux du formulaire de recherche (`CriteresRecherche`) : utiliser la fonction "Relancer" d'une recherche réutilisera le même code et la même URL.
- Le diagramme UML (`Architecture.svg`) a été établi avant l'implémentation, et par la suite adapté au code.

## 3. Annonces

- Publication par formulaire validé (titre (maximum 100 caractères), description (maximum 2000 caractères), zone, état, au moins un mode de remise (cases à cocher)) ; les mots-clés sont saisis séparés par des virgules puis normalisés (`« Vélo, ENFANT ,, vélo »` → `vélo, enfant`), néanmoins il reste une limite sur les accents (`Vélo != Velo`).
- Liste paginée (20 par page, plus récentes d'abord), détail, « Mes annonces » (toutes ses annonces, quel que soit le statut).
- Modification et suppression par l'auteur seul : `@PreAuthorize` sur le service, puis vérification de l'auteur (`403` sinon).
- Suppression définitive, refusée si l'annonce est engagée dans un lot ou une conversation (pour ne pas casser un échange en cours).
- Le statut change depuis les lots et la messagerie (le don se conclut avec quelqu'un), via `AnnonceService.changerStatut`.

## 4. Recherche, recherches sauvegardées et notifications

- **Recherche** : critères facultatifs et combinables (texte dans le titre ou la description, mot-clé, ville, région, état, mode de remise), traduits en `Specification` JPA, sans tenir compte de la casse. Les critères sont dans l'URL (`/annonces?motCle=enfant&ville=Lyon`) : une recherche se partage et les liens de pagination les conservent.
- **Sauvegarde** : depuis la liste des annonces, une personne connectée nomme la recherche en cours ; la page « Mes recherches » permet de la relancer, de couper ses notifications ou de la supprimer.
- **Détection à la publication** : à chaque nouvelle annonce, chaque recherche active d'une autre personne est relancée sur cette seule annonce (même `Specification`, restreinte à son identifiant). Si elle correspond, une notification est créée, dans la même transaction que la publication.
  - Choisi plutôt qu'une tâche planifiée : la notification est immédiate et aucune annonce n'est oubliée entre deux passages.
  - Coût : une requête par recherche active à chaque publication, acceptable à l'échelle du TP (voir limites).
- **Notifications** : page dédiée (plus récentes d'abord, non lues mises en avant), marquage comme lue, compteur « Notifications (n) » dans la barre de navigation (`@ControllerAdvice`, calculé seulement pour les pages HTML).
- **Courriel** : envoyé **après la validation** de la publication (`@TransactionalEventListener(AFTER_COMMIT)`), jamais pour une annonce finalement annulée, et seulement si la préférence `notificationsEmail` du destinataire est active. Sans serveur SMTP configuré (développement), le courriel est écrit dans le journal ; un échec d'envoi est journalisé et ne bloque pas la publication.
- La fonctionnalité peut donc être désactivée à deux niveaux : par recherche (notifications) et par compte (courriels).

## 5. API hypermédia

Même principe que pour les échanges : même URL, `Accept` départage, mêmes services.

- **Annonces** : lecture seule en HAL (liste paginée avec les critères dans les liens `next`/`prev`, détail) ; les liens d'action (`favori`, `contacter`, `ajouter-a-un-lot`) sont ajoutés par le package `echange`.
- **Recherches sauvegardées** : `GET`, `POST` (`201` + `Location`), `PATCH` des notifications (valeur imposée plutôt que basculée : rejouer la requête ne change rien), `DELETE` (`204`). Le lien `annonces` relance la recherche : un client n'a pas à reconstruire l'URL.
- **Notifications** : `GET`, `PATCH {"lue": true}` (une notification ne redevient pas non lue : `400`) ; liens `annonce` et `recherche` pour naviguer sans connaître les identifiants.
- Pas de `POST` ni de `DELETE` sur les notifications : elles sont créées et supprimées par l'application.

## 6. Passage à l'échelle

- **Réponses conditionnelles** sur toutes les lectures HAL (`ETag`, `If-None-Match` → `304`), avec le mécanisme commun.
- **Cache-Control** : une annonce est `public, max-age=60` pour un visiteur anonyme, mais `private` dès qu'une personne est connectée, car sa représentation contient alors des liens qui lui sont propres (`favori`, `contacter`…) : un proxy partagé ne doit pas les servir à quelqu'un d'autre. Recherches et notifications sont toujours `no-cache, private`.
- **Migrations** `V3` (recherches sauvegardées) et `V4` (notifications), avec index sur les clés étrangères et sur `(destinataire, date)` pour la liste des notifications.
- **Courriel** configurable par variables d'environnement (`MAIL_HOST`…), désactivé si l'hôte est vide.

## 7. Démarche de test

- **TDD** : tests écrits et constatés en échec avant le code, un commit par intention.
- **Tests unitaires** : normalisation des mots-clés et des critères (`MotsClesTest`, `CriteresRechercheTest`).
- **Tests de persistance** (`@DataJpaTest`) : `AnnonceRepositoryTest`.
- **Tests de services** : publication, modification, statut, suppression, recherche combinée, recherches sauvegardées, détection des notifications (correspondance, non-correspondance, recherche désactivée, propre annonce, nettoyage).
- **Tests fonctionnels** (MockMvc) : pages HTML et API HAL des trois ressources, sécurité (`401`, `403`), `ETag`/`304` et `Cache-Control` (dont le cas anonyme / connecté).
- **Courriel** : sortie du journal capturée (`OutputCaptureExtension`), préférence désactivée, serveur SMTP injoignable sans effet sur la publication.
- 107 tests sur ces deux packages (329 au total), plus un parcours complet manuel dans le navigateur et en `curl`.

## 8. Limites assumées

- Recherche sensible aux accents (`velo` ne trouve pas « Vélo ») ; piste : colonne normalisée ou extension `unaccent` de PostgreSQL.
- Recherche texte par `LIKE '%…%'`, qui ne profite pas d'un index ; un index plein texte serait nécessaire à grande échelle.
- Détection synchrone : une requête par recherche active à chaque publication, et la publication attend l'envoi des courriels ; pistes : traitement asynchrone (`@Async`, file de messages) et pré-filtrage des recherches par mot-clé ou ville.
- Pas de changement de statut direct sur une annonce (seulement via un lot ou une conversation).
- Un seul critère par type (un mot-clé, une ville…) ; pas de recherche par rayon géographique.
- La préférence `notificationsEmail` existe dans le compte mais n'a pas encore d'écran pour la modifier.
