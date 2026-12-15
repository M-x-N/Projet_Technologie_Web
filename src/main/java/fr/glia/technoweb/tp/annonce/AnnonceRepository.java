package fr.glia.technoweb.tp.annonce;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AnnonceRepository extends JpaRepository<Annonce, Long>, JpaSpecificationExecutor<Annonce> {

    // auteur et collections chargés tout de suite car open-in-view est désactivé
    @EntityGraph(attributePaths = { "auteur", "motsCles", "modesRemise" })
    Optional<Annonce> findDetailById(Long id);

    Page<Annonce> findByAuteurUsername(String username, Pageable pageable);
}
