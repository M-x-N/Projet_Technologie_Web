package fr.glia.technoweb.tp.echange;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriRepository extends JpaRepository<Favori, Long> {

    boolean existsByUtilisateurIdAndAnnonceId(Long utilisateurId, Long annonceId);

    Optional<Favori> findByUtilisateurIdAndAnnonceId(Long utilisateurId, Long annonceId);
}
