package fr.glia.technoweb.tp.recherche;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import fr.glia.technoweb.tp.annonce.PublicationAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import lombok.extern.slf4j.Slf4j;

/**
 * Envoie un courriel pour chaque notification créée à la publication d'une annonce, si le
 * destinataire l'accepte. Exécuté après la validation de la publication : un échec d'envoi
 * est journalisé et ne remet en cause ni l'annonce ni les notifications.
 * Sans serveur SMTP configuré (spring.mail.host vide), le courriel est seulement journalisé.
 */
@Slf4j
@Component
class EnvoiCourriels {

    private final NotificationRepository notificationRepository;
    private final ObjectProvider<JavaMailSender> expediteur;
    private final boolean serveurConfigure;

    EnvoiCourriels(NotificationRepository notificationRepository, ObjectProvider<JavaMailSender> expediteur,
            @Value("${spring.mail.host:}") String serveur) {
        this.notificationRepository = notificationRepository;
        this.expediteur = expediteur;
        this.serveurConfigure = !serveur.isBlank();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void apresPublication(PublicationAnnonce publication) {
        for (Notification notification : notificationRepository.findByAnnonceId(publication.annonceId())) {
            Utilisateur destinataire = notification.getDestinataire();
            if (destinataire.isNotificationsEmail()) {
                envoyer(destinataire.getEmail(), sujet(notification), corps(notification));
            }
        }
    }

    private void envoyer(String adresse, String sujet, String corps) {
        JavaMailSender mail = expediteur.getIfAvailable();
        if (!serveurConfigure || mail == null) {
            log.info("Courriel pour {} : {}", adresse, sujet);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(adresse);
            message.setSubject(sujet);
            message.setText(corps);
            mail.send(message);
        } catch (RuntimeException e) {
            log.warn("Échec de l'envoi du courriel à {} : {}", adresse, e.getMessage());
        }
    }

    private static String sujet(Notification notification) {
        return "Nouvelle annonce pour « " + notification.getRecherche().getNom() + " » : "
                + notification.getAnnonce().getTitre();
    }

    private static String corps(Notification notification) {
        return "Une nouvelle annonce correspond à votre recherche « " + notification.getRecherche().getNom()
                + " » : " + notification.getAnnonce().getTitre() + ".\n"
                + "Retrouvez-la dans vos notifications sur la plateforme de dons.\n"
                + "Vous pouvez désactiver les notifications de cette recherche depuis la page « Mes recherches ».";
    }
}
