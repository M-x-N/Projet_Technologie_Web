package fr.glia.technoweb.tp.echange;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class FavoriIntrouvableException extends RuntimeException {

    public FavoriIntrouvableException(Long annonceId) {
        super("L'annonce " + annonceId + " n'est pas dans vos favoris");
    }
}
