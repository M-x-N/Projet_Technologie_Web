package fr.glia.technoweb.tp.annonce;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class AnnonceIntrouvableException extends RuntimeException {

    public AnnonceIntrouvableException(Long id) {
        super("Annonce introuvable : " + id);
    }
}
