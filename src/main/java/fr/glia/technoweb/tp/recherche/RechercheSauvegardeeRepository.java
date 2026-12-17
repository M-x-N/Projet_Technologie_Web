package fr.glia.technoweb.tp.recherche;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RechercheSauvegardeeRepository extends JpaRepository<RechercheSauvegardee, Long> {

    // plus récentes en premier, l'id départage les dates identiques
    List<RechercheSauvegardee> findByProprietaireUsernameOrderByDateCreationDescIdDesc(String username);

    // recherches à examiner quand une annonce est publiée : actives, et pas celles de l'auteur
    @EntityGraph(attributePaths = "proprietaire")
    List<RechercheSauvegardee> findByNotificationsActivesTrueAndProprietaireUsernameNot(String auteur);

    // propriétaire chargé tout de suite pour le contrôle d'accès (open-in-view est désactivé)
    @EntityGraph(attributePaths = "proprietaire")
    Optional<RechercheSauvegardee> findDetailById(Long id);
}
