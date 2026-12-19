package fr.glia.technoweb.tp.recherche;

import java.security.Principal;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

// nombre de notifications non lues pour la barre de navigation, sur toutes les pages HTML
@ControllerAdvice
@RequiredArgsConstructor
class NotificationsAdvice {

    private final NotificationService notificationService;

    // null pour un visiteur anonyme ou une requête JSON (pas de barre de navigation à remplir)
    @ModelAttribute("nombreNotificationsNonLues")
    Long nombreNotificationsNonLues(Principal utilisateur, HttpServletRequest requete) {
        String accept = requete.getHeader(HttpHeaders.ACCEPT);
        boolean html = accept == null || accept.contains(MediaType.TEXT_HTML_VALUE);
        return utilisateur == null || !html ? null : notificationService.nombreNonLues(utilisateur.getName());
    }
}
