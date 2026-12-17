package fr.glia.technoweb.tp.echange;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByInteresseIdAndAnnonceId(Long interesseId, Long annonceId);

    Optional<Conversation> findByInteresseIdAndLotId(Long interesseId, Long lotId);

    boolean existsByAnnonceId(Long annonceId);

    @Query("""
            select distinct c from Conversation c left join fetch c.messages m left join fetch m.expediteur
            where c in :conversations
            """)
    List<Conversation> chargerMessages(@Param("conversations") List<Conversation> conversations);

    @EntityGraph(attributePaths = { "interesse", "annonce", "annonce.auteur", "lot", "lot.donneur", "lot.annonces",
            "messages", "messages.expediteur" })
    Optional<Conversation> findDetailById(Long id);

    // jointures externes : une conversation porte sur une annonce ou sur un lot
    @EntityGraph(attributePaths = { "interesse", "annonce", "annonce.auteur", "lot", "lot.donneur", "lot.annonces",
            "messages", "messages.expediteur" })
    @Query("""
            select c from Conversation c join c.interesse i left join c.annonce a left join a.auteur aa left join c.lot l
            left join l.donneur ld
            where i.username = :username or aa.username = :username or ld.username = :username
            order by c.dateCreation desc, c.id desc
            """)
    List<Conversation> findDeParticipant(@Param("username") String username);

    // pas de collection chargée : la pagination reste en base
    @EntityGraph(attributePaths = { "interesse", "annonce", "annonce.auteur", "lot", "lot.donneur" })
    @Query(value = """
            select c from Conversation c join c.interesse i left join c.annonce a left join a.auteur aa
            left join c.lot l left join l.donneur ld
            where i.username = :username or aa.username = :username or ld.username = :username
            order by c.dateCreation desc, c.id desc
            """,
            countQuery = """
            select count(c) from Conversation c join c.interesse i left join c.annonce a left join a.auteur aa
            left join c.lot l left join l.donneur ld
            where i.username = :username or aa.username = :username or ld.username = :username
            """)
    Page<Conversation> findPageDeParticipant(@Param("username") String username, Pageable pageable);

    @Query("""
            select count(m) from Conversation c join c.messages m join m.expediteur e join c.interesse i
            left join c.annonce a left join a.auteur aa left join c.lot l left join l.donneur ld
            where m.lu = false and e.username <> :username
              and (i.username = :username or aa.username = :username or ld.username = :username)
            """)
    long compterNonLus(@Param("username") String username);
}
