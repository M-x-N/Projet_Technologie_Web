package fr.glia.technoweb.tp.echange;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FavoriRepository extends JpaRepository<Favori, Long> {

    boolean existsByUtilisateurIdAndAnnonceId(Long utilisateurId, Long annonceId);

    Optional<Favori> findByUtilisateurIdAndAnnonceId(Long utilisateurId, Long annonceId);

    boolean existsByUtilisateurUsernameAndAnnonceId(String username, Long annonceId);

    // annonce chargée tout de suite car open-in-view est désactivé
    @EntityGraph(attributePaths = "annonce")
    List<Favori> findByUtilisateurUsernameOrderByDateAjoutDescIdDesc(String username);

    @Query("select f.annonce.id from Favori f where f.utilisateur.username = :username")
    Set<Long> idsAnnoncesDeUtilisateur(String username);

    long deleteByUtilisateurUsernameAndAnnonceId(String username, Long annonceId);
}
