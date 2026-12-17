package fr.glia.technoweb.tp.recherche;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.AnnonceRepository;
import fr.glia.technoweb.tp.annonce.AnnonceService;
import fr.glia.technoweb.tp.annonce.PublicationAnnonce;
import lombok.RequiredArgsConstructor;

/**
 * Crée les notifications quand une annonce est publiée : chaque recherche active d'une
 * autre personne est relancée sur cette seule annonce. Exécuté dans la transaction de
 * publication, une erreur ici annule donc aussi la publication.
 */
@Component
@RequiredArgsConstructor
class DetectionNotifications {

    private final RechercheSauvegardeeRepository rechercheRepository;
    private final NotificationRepository notificationRepository;
    private final AnnonceService annonceService;
    private final AnnonceRepository annonceRepository;

    @EventListener
    void apresPublication(PublicationAnnonce publication) {
        Long id = publication.annonceId();
        // référence sans requête : seul l'id sert à la clé étrangère
        Annonce annonce = annonceRepository.getReferenceById(id);
        for (RechercheSauvegardee recherche
                : rechercheRepository.findByNotificationsActivesTrueAndProprietaireUsernameNot(publication.auteur())) {
            if (annonceService.correspond(id, recherche.criteresRecherche())) {
                notificationRepository.save(new Notification(recherche, annonce));
            }
        }
    }
}
