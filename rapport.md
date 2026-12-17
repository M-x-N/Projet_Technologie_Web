# Rapport

> Brouillon de la part « comptes et échanges » à coller dans le rapport PDF commun.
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
