package fr.glia.technoweb.tp.echange;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByInteresseIdAndAnnonceId(Long interesseId, Long annonceId);

    Optional<Conversation> findByInteresseIdAndLotId(Long interesseId, Long lotId);
}
