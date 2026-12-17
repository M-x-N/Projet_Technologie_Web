package fr.glia.technoweb.tp.recherche;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

// chaque méthode n'agit que pour l'utilisateur connecté (paramètre username)
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @PreAuthorize("authentication.name == #username")
    public List<Notification> lister(String username) {
        return notificationRepository.findByDestinataireUsernameOrderByDateCreationDescIdDesc(username);
    }

    @PreAuthorize("authentication.name == #username")
    public long nombreNonLues(String username) {
        return notificationRepository.countByDestinataireUsernameAndLueFalse(username);
    }

    // la notification, seulement si l'utilisateur en est le destinataire (sinon 403)
    @PreAuthorize("authentication.name == #username")
    public Notification trouverPourDestinataire(String username, Long id) {
        Notification notification = notificationRepository.findDetailById(id)
                .orElseThrow(() -> new NotificationIntrouvableException(id));
        if (!notification.getDestinataire().getUsername().equals(username)) {
            throw new AccessDeniedException("Seul le destinataire peut gérer la notification " + id);
        }
        return notification;
    }

    @Transactional
    @PreAuthorize("authentication.name == #username")
    public Notification marquerLue(String username, Long id) {
        Notification notification = trouverPourDestinataire(username, id);
        // modification suivie par JPA : enregistrée à la fin de la transaction
        notification.marquerLue();
        return notification;
    }
}
