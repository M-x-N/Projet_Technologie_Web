package fr.glia.technoweb.tp.echange;

import java.util.List;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.AnnonceNonSupprimableException;
import fr.glia.technoweb.tp.annonce.SuppressionAnnonce;
import lombok.RequiredArgsConstructor;

// le package annonce ne connaît pas les échanges : c'est ici qu'on réagit à la suppression
@Component
@RequiredArgsConstructor
class SuppressionAnnonceListener {

    private final LotRepository lotRepository;
    private final ConversationRepository conversationRepository;
    private final FavoriRepository favoriRepository;

    @EventListener
    void avantSuppression(SuppressionAnnonce suppression) {
        Long id = suppression.annonceId();
        if (lotRepository.existsByAnnoncesIdIn(List.of(id))) {
            throw new AnnonceNonSupprimableException(
                    "Cette annonce fait partie d'un lot : retirez-la du lot avant de la supprimer.");
        }
        // supprimer l'annonce effacerait les messages échangés à son sujet
        if (conversationRepository.existsByAnnonceId(id)) {
            throw new AnnonceNonSupprimableException(
                    "Des conversations portent sur cette annonce : passez-la plutôt au statut « Donnée ».");
        }
        favoriRepository.deleteByAnnonceId(id);
    }
}
