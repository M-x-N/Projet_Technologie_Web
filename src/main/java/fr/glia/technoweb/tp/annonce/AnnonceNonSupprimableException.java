package fr.glia.technoweb.tp.annonce;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AnnonceNonSupprimableException extends RuntimeException {

    public AnnonceNonSupprimableException(String message) {
        super(message);
    }
}
