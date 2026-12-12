package fr.glia.technoweb.tp.annonce;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    // collections chargées tout de suite car open-in-view est désactivé
    @EntityGraph(attributePaths = { "motsCles", "modesRemise" })
    Optional<Annonce> findDetailById(Long id);
}
