package fr.glia.technoweb.tp.echange;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class ConversationInvalideException extends RuntimeException {

    public ConversationInvalideException(String message) {
        super(message);
    }
}
