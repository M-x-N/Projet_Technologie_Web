package fr.glia.technoweb.tp.echange;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.glia.technoweb.tp.annonce.Annonce;

public interface LotRepository extends JpaRepository<Lot, Long> {

    @EntityGraph(attributePaths = { "donneur", "annonces" })
    Optional<Lot> findDetailById(Long id);

    @EntityGraph(attributePaths = "donneur")
    List<Lot> findAllByOrderByDateCreationDescIdDesc();

    @EntityGraph(attributePaths = "donneur")
    Page<Lot> findAllBy(Pageable pageable);

    boolean existsByAnnoncesIdInAndIdNot(Iterable<Long> annonceIds, Long id);

    boolean existsByAnnoncesIdIn(Iterable<Long> annonceIds);

    // annonces du donneur qui ne sont dans aucun lot, hors celui en cours d'édition (0 à la création)
    @Query("""
            select a from Annonce a
            where a.auteur.username = :username
              and not exists (select 1 from Lot l join l.annonces la where la = a and l.id <> :lotId)
            order by a.titre, a.id
            """)
    List<Annonce> annoncesProposables(@Param("username") String username, @Param("lotId") Long lotId);
}
