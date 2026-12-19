package fr.glia.technoweb.tp.recherche;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotificationIntrouvableException extends RuntimeException {

    public NotificationIntrouvableException(Long id) {
        super("Notification introuvable : " + id);
    }
}
