package fr.glia.technoweb.tp.recherche;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.SuppressionAnnonce;
import lombok.RequiredArgsConstructor;

// le package annonce ne connaît pas les notifications : c'est ici qu'on les retire avec l'annonce
@Component
@RequiredArgsConstructor
class SuppressionAnnonceNotifications {

    private final NotificationRepository notificationRepository;

    @EventListener
    void avantSuppression(SuppressionAnnonce suppression) {
        notificationRepository.deleteByAnnonceId(suppression.annonceId());
    }
}
