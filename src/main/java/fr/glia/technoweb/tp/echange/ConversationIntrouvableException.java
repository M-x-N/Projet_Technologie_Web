package fr.glia.technoweb.tp.echange;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ConversationIntrouvableException extends RuntimeException {

    public ConversationIntrouvableException(Long id) {
        super("Conversation introuvable : " + id);
    }
}
