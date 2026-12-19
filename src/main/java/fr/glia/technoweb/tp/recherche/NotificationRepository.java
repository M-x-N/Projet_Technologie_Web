package fr.glia.technoweb.tp.recherche;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // annonce et recherche chargées tout de suite car open-in-view est désactivé ; plus récentes d'abord
    @EntityGraph(attributePaths = { "annonce", "recherche" })
    List<Notification> findByDestinataireUsernameOrderByDateCreationDescIdDesc(String username);

    // destinataire pour le contrôle d'accès, annonce et recherche pour la représentation HAL
    @EntityGraph(attributePaths = { "destinataire", "annonce", "recherche" })
    Optional<Notification> findDetailById(Long id);

    // tout est chargé pour écrire le courriel après la fin de la transaction de publication
    @EntityGraph(attributePaths = { "destinataire", "annonce", "recherche" })
    List<Notification> findByAnnonceId(Long annonceId);

    long countByDestinataireUsernameAndLueFalse(String username);

    long deleteByAnnonceId(Long annonceId);

    long deleteByRechercheId(Long rechercheId);
}
