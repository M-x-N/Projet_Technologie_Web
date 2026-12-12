package fr.glia.technoweb.tp.annonce;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    /**
     * Charge l'annonce avec ses collections en une requête : la vue est rendue
     * hors transaction (open-in-view désactivé), le chargement paresseux y échouerait.
     */
    @EntityGraph(attributePaths = { "motsCles", "modesRemise" })
    Optional<Annonce> findDetailById(Long id);
}
