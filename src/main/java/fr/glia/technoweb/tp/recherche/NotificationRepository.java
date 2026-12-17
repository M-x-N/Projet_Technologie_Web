package fr.glia.technoweb.tp.recherche;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // annonce et recherche chargées tout de suite car open-in-view est désactivé ; plus récentes d'abord
    @EntityGraph(attributePaths = { "annonce", "recherche" })
    List<Notification> findByDestinataireUsernameOrderByDateCreationDescIdDesc(String username);

    // destinataire chargé tout de suite pour le contrôle d'accès
    @EntityGraph(attributePaths = "destinataire")
    Optional<Notification> findDetailById(Long id);

    long countByDestinataireUsernameAndLueFalse(String username);

    long deleteByAnnonceId(Long annonceId);

    long deleteByRechercheId(Long rechercheId);
}
