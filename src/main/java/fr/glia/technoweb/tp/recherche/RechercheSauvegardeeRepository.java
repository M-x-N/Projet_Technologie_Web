package fr.glia.technoweb.tp.recherche;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RechercheSauvegardeeRepository extends JpaRepository<RechercheSauvegardee, Long> {

    // plus récentes en premier, l'id départage les dates identiques
    List<RechercheSauvegardee> findByProprietaireUsernameOrderByDateCreationDescIdDesc(String username);

    // propriétaire chargé tout de suite pour le contrôle d'accès (open-in-view est désactivé)
    @EntityGraph(attributePaths = "proprietaire")
    Optional<RechercheSauvegardee> findDetailById(Long id);
}
