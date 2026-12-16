package fr.glia.technoweb.tp.recherche;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class RechercheIntrouvableException extends RuntimeException {

    public RechercheIntrouvableException(Long id) {
        super("Recherche sauvegardée introuvable : " + id);
    }
}
